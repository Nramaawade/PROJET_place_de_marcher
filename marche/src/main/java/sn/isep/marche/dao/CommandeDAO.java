package sn.isep.marche.dao;

import sn.isep.marche.modele.Commande;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    public long enregistrer(Connection connexion, Commande commande)
            throws SQLException {

        String sql = """
                INSERT INTO commande
                (utilisateur_id, statut, adresse_livraison)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = connexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, commande.getUtilisateurId());
            ps.setString(2, commande.getStatut().name());
            ps.setString(3, commande.getAdresseLivraison());

            int lignes = ps.executeUpdate();

            if (lignes == 0) {
                throw new SQLException("La création de la commande a échoué.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    commande.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Impossible de récupérer l'identifiant de la commande.");
    }

    public long enregistrerSousCommande(
            Connection connexion,
            long commandeId,
            long boutiqueId
    ) throws SQLException {

        String sql = """
                INSERT INTO sous_commande
                (commande_id, boutique_id, statut)
                VALUES (?, ?, 'EN_ATTENTE')
                """;

        try (PreparedStatement ps = connexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, commandeId);
            ps.setLong(2, boutiqueId);

            int lignes = ps.executeUpdate();

            if (lignes == 0) {
                throw new SQLException("La création de la sous-commande a échoué.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Impossible de récupérer l'identifiant de la sous-commande.");
    }

    public void enregistrerLigne(
            Connection connexion,
            long sousCommandeId,
            long offreId,
            int quantite,
            BigDecimal prixUnitaire,
            BigDecimal tauxCommission
    ) throws SQLException {

        String sql = """
                INSERT INTO ligne_commande
                (sous_commande_id, offre_id, quantite, prix_unitaire, taux_commission)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, sousCommandeId);
            ps.setLong(2, offreId);
            ps.setInt(3, quantite);
            ps.setBigDecimal(4, prixUnitaire);
            ps.setBigDecimal(5, tauxCommission);

            int lignes = ps.executeUpdate();

            if (lignes == 0) {
                throw new SQLException("L'enregistrement de la ligne de commande a échoué.");
            }
        }
    }

    public List<Commande> listerParUtilisateur(
            Connection connexion,
            long utilisateurId
    ) throws SQLException {

        String sql = """
                SELECT c.*
                FROM commande c
                WHERE c.utilisateur_id = ?
                ORDER BY c.date_creation DESC
                """;

        List<Commande> commandes = new ArrayList<>();

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, utilisateurId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Commande commande = new Commande();

                    commande.setId(rs.getLong("id"));
                    commande.setUtilisateurId(rs.getLong("utilisateur_id"));
                    commande.setStatut(
                            sn.isep.marche.modele.StatutCommande.valueOf(
                                    rs.getString("statut")
                            )
                    );
                    commande.setAdresseLivraison(
                            rs.getString("adresse_livraison")
                    );

                    java.sql.Timestamp date = rs.getTimestamp("date_creation");

                    if (date != null) {
                        commande.setDateCreation(date.toLocalDateTime());
                    }

                    commandes.add(commande);
                }
            }
        }

        return commandes;
    }

    public BigDecimal calculerMontant(
            Connection connexion,
            long commandeId
    ) throws SQLException {

        String sql = "SELECT COALESCE(SUM(lc.quantite * lc.prix_unitaire), 0) "
                + "FROM ligne_commande lc "
                + "JOIN sous_commande sc ON lc.sous_commande_id = sc.id "
                + "WHERE sc.commande_id = ?";

        try (PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, commandeId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }
}
