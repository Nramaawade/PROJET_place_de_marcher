package sn.isep.marche.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import sn.isep.marche.dao.CategorieDao;
import sn.isep.marche.dao.CategorieDaoJdbc;
import sn.isep.marche.dao.CommissionDao;
import sn.isep.marche.dao.CommissionDaoJdbc;
import sn.isep.marche.dao.OffreDao;
import sn.isep.marche.dao.OffreDaoJdbc;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.LigneVente;
import sn.isep.marche.modele.ReleveVendeur;
import sn.isep.marche.modele.Role;
import sn.isep.marche.util.ConnexionBD;

/** Commissions de la plateforme : EF-22 (calcul), EF-23 (relevé), RG-08 (taux), RG-09 (montants). */
public class CommissionService {
    /** Taux par défaut de la plateforme : 10 %, stocké comme une fraction. */
    public static final BigDecimal TAUX_PAR_DEFAUT = new BigDecimal("0.1000");

    private final CommissionDao commissionDao = new CommissionDaoJdbc();
    private final CategorieDao categorieDao = new CategorieDaoJdbc();
    private final OffreDao offreDao = new OffreDaoJdbc();

    // ---------- Règles pures, testables sans base de données ----------

    /** RG-08 : taux du vendeur s'il existe, sinon celui de la catégorie, sinon le taux par défaut. */
    public static BigDecimal tauxApplicable(BigDecimal tauxVendeur, BigDecimal tauxCategorie) {
        if (tauxVendeur != null) {
            return tauxVendeur;
        }
        if (tauxCategorie != null) {
            return tauxCategorie;
        }
        return TAUX_PAR_DEFAUT;
    }

    /**
     * Taux de la catégorie. Si elle n'en a pas, on remonte à la catégorie parente la plus proche
     * qui en a un (choix de conception : « Sacs à dos » hérite du taux de « Sacs » ou de « Mode »).
     * Renvoie null si aucune catégorie de la chaîne n'a de taux.
     */
    public static BigDecimal tauxDeLaCategorie(List<Categorie> toutes, long categorieId) {
        Map<Long, Categorie> parId = toutes.stream().collect(Collectors.toMap(Categorie::id, Function.identity()));
        Set<Long> vues = new HashSet<>();
        Categorie courante = parId.get(categorieId);
        while (courante != null && vues.add(courante.id())) {
            if (courante.tauxCommission() != null) {
                return courante.tauxCommission();
            }
            courante = courante.parentId() == null ? null : parId.get(courante.parentId());
        }
        return null;
    }

    public static void validerPeriode(LocalDate debut, LocalDate fin) throws MetierException {
        if (debut == null || fin == null) {
            throw new MetierException("Choisissez une date de début et une date de fin.");
        }
        if (debut.isAfter(fin)) {
            throw new MetierException("La date de début ne peut pas être après la date de fin.");
        }
    }

    /** Additionne les lignes d'une période (RG-09). */
    public static ReleveVendeur agreger(LocalDate debut, LocalDate fin, List<LigneVente> lignes) {
        BigDecimal ca = BigDecimal.ZERO.setScale(2);
        BigDecimal commissions = BigDecimal.ZERO.setScale(2);
        for (LigneVente l : lignes) {
            ca = ca.add(l.sousTotal());
            commissions = commissions.add(l.commission());
        }
        return new ReleveVendeur(debut, fin, ca, commissions, ca.subtract(commissions), lignes.size());
    }

    // ---------- Opérations ----------

    /**
     * Taux à figer dans la ligne de commande (EF-22, RG-05). À appeler par la création de commande,
     * avec la connexion de sa transaction, pour chaque offre du panier.
     */
    public BigDecimal tauxPourOffre(Connection c, long offreId) throws MetierException, SQLException {
        CommissionDao.InfoTaux info = commissionDao.infoTaux(c, offreId)
                .orElseThrow(() -> new MetierException("L'offre n'existe pas."));
        BigDecimal tauxCategorie = tauxDeLaCategorie(categorieDao.listerToutes(c), info.categorieId());
        return tauxApplicable(info.tauxVendeur(), tauxCategorie);
    }

    /** Administrateur : fixe le taux propre d'un vendeur, ou le retire avec null. */
    public void definirTauxVendeur(long boutiqueId, BigDecimal taux) throws MetierException, SQLException {
        Session.exiger(Role.ADMIN);
        CatalogueService.validerTaux(taux);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                commissionDao.definirTauxBoutique(c, boutiqueId, taux);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Administrateur : fixe le taux d'une catégorie, ou le retire avec null. */
    public void definirTauxCategorie(long categorieId, BigDecimal taux) throws MetierException, SQLException {
        Session.exiger(Role.ADMIN);
        CatalogueService.validerTaux(taux);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                commissionDao.definirTauxCategorie(c, categorieId, taux);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Relevé d'une boutique : réservé à son vendeur (RG-15) et à l'administrateur. */
    public ReleveVendeur releve(long boutiqueId, LocalDate debut, LocalDate fin)
            throws MetierException, SQLException {
        validerPeriode(debut, fin);
        try (Connection c = ConnexionBD.ouvrir()) {
            if (!Session.aLeRole(Role.ADMIN)) {
                Session.exiger(Role.VENDEUR);
                OffreDao.InfoBoutique b = offreDao.infoBoutique(c, boutiqueId)
                        .orElseThrow(() -> new MetierException("La boutique n'existe pas."));
                if (b.utilisateurId() != Session.utilisateurId()) {
                    throw new MetierException("Cette boutique ne vous appartient pas.");
                }
            }
            return agreger(debut, fin, commissionDao.lignesPayees(c, boutiqueId,
                    debut.atStartOfDay(), fin.plusDays(1).atStartOfDay()));
        }
    }

    /** Administrateur : commissions perçues sur toute la plateforme (tableau de bord, EF-31). */
    public ReleveVendeur commissionsPercues(LocalDate debut, LocalDate fin) throws MetierException, SQLException {
        Session.exiger(Role.ADMIN);
        validerPeriode(debut, fin);
        try (Connection c = ConnexionBD.ouvrir()) {
            return agreger(debut, fin, commissionDao.lignesPayees(c, null,
                    debut.atStartOfDay(), fin.plusDays(1).atStartOfDay()));
        }
    }
}
