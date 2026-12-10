package sn.isep.marche.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import sn.isep.marche.dao.CommandeDAO;
import sn.isep.marche.dao.StockDAO;
import sn.isep.marche.modele.Commande;
import sn.isep.marche.modele.StatutCommande;
import sn.isep.marche.util.ConnexionBD;

public class CommandeService {

    private final CommandeDAO commandeDAO;
    private final StockDAO stockDAO;
    private final CommissionService commissionService;

    public CommandeService() {
        this.commandeDAO = new CommandeDAO();
        this.stockDAO = new StockDAO();
        this.commissionService = new CommissionService();
    }

    /**
     * Crée une commande à partir du panier de l'utilisateur.
     * Toutes les opérations sont réalisées dans une seule transaction.
     */
    public long creerCommande(long utilisateurId, String adresseLivraison)
            throws SQLException, MetierException {

        verifierParametres(utilisateurId, adresseLivraison);

        try (Connection connexion = ConnexionBD.ouvrir()) {

            connexion.setAutoCommit(false);

            try {
                // 1. Récupérer les articles du panier
                List<ArticlePanier> articles =
                        recupererArticlesPanier(connexion, utilisateurId);

                if (articles.isEmpty()) {
                    throw new MetierException("Votre panier est vide.");
                }

                // 2. Créer la commande principale
                Commande commande = new Commande(
                        utilisateurId,
                        adresseLivraison.trim()
                );

                commande.setStatut(StatutCommande.EN_ATTENTE);

                long commandeId =
                        commandeDAO.enregistrer(connexion, commande);

                // 3. Regrouper les articles par boutique
                Map<Long, List<ArticlePanier>> articlesParBoutique =
                        new LinkedHashMap<>();

                for (ArticlePanier article : articles) {
                    articlesParBoutique
                            .computeIfAbsent(
                                    article.boutiqueId(),
                                    id -> new ArrayList<>()
                            )
                            .add(article);
                }

                // 4. Créer une sous-commande pour chaque boutique
                for (Map.Entry<Long, List<ArticlePanier>> entree
                        : articlesParBoutique.entrySet()) {

                    long boutiqueId = entree.getKey();

                    long sousCommandeId =
                            commandeDAO.enregistrerSousCommande(
                                    connexion,
                                    commandeId,
                                    boutiqueId
                            );

                    // 5. Enregistrer les lignes et réserver le stock
                    for (ArticlePanier article : entree.getValue()) {

                        BigDecimal tauxCommission =
                                commissionService.tauxPourOffre(
                                        connexion,
                                        article.offreId()
                                );

                        if (tauxCommission == null
                                || tauxCommission.compareTo(BigDecimal.ZERO) < 0
                                || tauxCommission.compareTo(BigDecimal.ONE) > 0) {
                            throw new MetierException(
                                    "Le taux de commission est invalide."
                            );
                        }

                        commandeDAO.enregistrerLigne(
                                connexion,
                                sousCommandeId,
                                article.offreId(),
                                article.quantite(),
                                article.prixUnitaire(),
                                tauxCommission
                        );

                        stockDAO.reserverStock(
                                connexion,
                                article.offreId(),
                                article.quantite()
                        );
                    }
                }

                // 6. Vider le panier dans la même transaction
                viderPanier(connexion, utilisateurId);

                // 7. Valider toutes les opérations
                connexion.commit();

                return commandeId;

            } catch (SQLException | MetierException | RuntimeException e) {

                connexion.rollback();
                throw e;
            }
        }
    }

    /**
     * Récupère l'historique des commandes d'un utilisateur.
     */
    public List<Commande> listerCommandes(long utilisateurId)
            throws SQLException {

        if (utilisateurId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant utilisateur invalide."
            );
        }

        try (Connection connexion = ConnexionBD.ouvrir()) {
            return commandeDAO.listerParUtilisateur(
                    connexion,
                    utilisateurId
            );
        }
    }

    /**
     * Récupère les articles du panier et vérifie les offres.
     */
    private List<ArticlePanier> recupererArticlesPanier(
            Connection connexion,
            long utilisateurId
    ) throws SQLException, MetierException {

        List<ArticlePanier> articles = new ArrayList<>();

        String sql = """
            SELECT
                lp.offre_id,
                lp.quantite,
                o.boutique_id,
                o.prix,
                o.stock_physique,
                o.stock_reserve,
                o.active,
                b.statut AS statut_boutique
            FROM panier p
            INNER JOIN ligne_panier lp ON lp.panier_id = p.id
            INNER JOIN offre o ON o.id = lp.offre_id
            INNER JOIN boutique b ON b.id = o.boutique_id
            WHERE p.utilisateur_id = ?
            ORDER BY o.id
            FOR UPDATE
            """;

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, utilisateurId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    long offreId = rs.getLong("offre_id");
                    long boutiqueId = rs.getLong("boutique_id");
                    int quantite = rs.getInt("quantite");

                    BigDecimal prix = rs.getBigDecimal("prix");

                    int stockPhysique =
                            rs.getInt("stock_physique");

                    int stockReserve =
                            rs.getInt("stock_reserve");

                    boolean active = rs.getBoolean("active");

                    String statutBoutique =
                            rs.getString("statut_boutique");

                    // Vérifier la quantité
                    if (quantite <= 0) {
                        throw new MetierException(
                                "Une quantité du panier est invalide."
                        );
                    }

                    // Vérifier le prix
                    if (prix == null
                            || prix.compareTo(BigDecimal.ZERO) < 0) {
                        throw new MetierException(
                                "Le prix d'une offre est invalide."
                        );
                    }

                    // Vérifier que l'offre est active
                    if (!active) {
                        throw new MetierException(
                                "Une offre de votre panier n'est plus active."
                        );
                    }

                    // Vérifier que la boutique est validée
                    if (!"VALIDEE".equals(statutBoutique)) {
                        throw new MetierException(
                                "Une boutique de votre panier n'est pas validée."
                        );
                    }

                    // Vérifier le stock disponible
                    int stockDisponible =
                            stockPhysique - stockReserve;

                    if (stockDisponible < quantite) {
                        throw new MetierException(
                                "Stock insuffisant pour l'offre "
                                        + offreId
                                        + ". Stock disponible : "
                                        + stockDisponible
                        );
                    }

                    articles.add(
                            new ArticlePanier(
                                    offreId,
                                    boutiqueId,
                                    quantite,
                                    prix
                            )
                    );
                }
            }
        }

        return articles;
    }

    /**
     * Vide le panier sans ouvrir une deuxième connexion.
     */
    private void viderPanier(
            Connection connexion,
            long utilisateurId
    ) throws SQLException {

        String sql = """
            DELETE lp
            FROM ligne_panier lp
            INNER JOIN panier p ON lp.panier_id = p.id
            WHERE p.utilisateur_id = ?
            """;

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, utilisateurId);
            ps.executeUpdate();
        }
    }

    /**
     * Vérifie les paramètres de création de commande.
     */
    private void verifierParametres(
            long utilisateurId,
            String adresseLivraison
    ) {

        if (utilisateurId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant utilisateur invalide."
            );
        }

        if (adresseLivraison == null
                || adresseLivraison.isBlank()
                || adresseLivraison.trim().length() > 300) {
            throw new IllegalArgumentException(
                    "L'adresse de livraison est invalide."
            );
        }
    }

    /**
     * Représente un article récupéré dans le panier.
     */
    private record ArticlePanier(
            long offreId,
            long boutiqueId,
            int quantite,
            BigDecimal prixUnitaire
    ) {
    }

    /**
 * Calcule le montant total d'une commande.
 */
public BigDecimal calculerMontant(long commandeId) throws SQLException {

    if (commandeId <= 0) {
        throw new IllegalArgumentException(
                "Identifiant de commande invalide."
        );
    }

    try (Connection connexion = ConnexionBD.ouvrir()) {
        return commandeDAO.calculerMontant(connexion, commandeId);
    }
}
}