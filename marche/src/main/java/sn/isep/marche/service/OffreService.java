package sn.isep.marche.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import sn.isep.marche.dao.OffreDao;
import sn.isep.marche.dao.OffreDaoJdbc;
import sn.isep.marche.dao.ProduitDao;
import sn.isep.marche.dao.ProduitDaoJdbc;
import sn.isep.marche.modele.Offre;
import sn.isep.marche.util.ConnexionBD;

/** Offres des vendeurs : EF-07 et EF-08, règles RG-01, RG-02 et RG-15 (un vendeur ne touche que ses offres). */
public class OffreService {
    private final OffreDao offreDao = new OffreDaoJdbc();
    private final ProduitDao produitDao = new ProduitDaoJdbc();

    // ---------- Règles pures, testables sans base de données ----------

    public static void validerOffre(BigDecimal prix, int stockPhysique, int seuilAlerte) throws MetierException {
        if (prix == null || prix.signum() <= 0) {
            throw new MetierException("Le prix doit être supérieur à 0.");
        }
        if (prix.scale() > 2) {
            throw new MetierException("Le prix ne peut pas avoir plus de 2 décimales.");
        }
        if (stockPhysique < 0) {
            throw new MetierException("Le stock ne peut pas être négatif.");
        }
        if (seuilAlerte < 0) {
            throw new MetierException("Le seuil d'alerte ne peut pas être négatif.");
        }
    }

    /** RG-01 : seule une boutique au statut VALIDEE peut publier des offres. */
    public static void verifierBoutiqueValidee(String statut) throws MetierException {
        if (!"VALIDEE".equals(statut)) {
            throw new MetierException("Seule une boutique validée peut publier des offres.");
        }
    }

    // ---------- Opérations ----------

    public long publier(long utilisateurId, Offre o) throws MetierException, SQLException {
        validerOffre(o.prix(), o.stockPhysique(), o.seuilAlerte());
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                verifierProprietaire(c, utilisateurId, o.boutiqueId(), true);
                if (produitDao.trouverParId(c, o.produitId()).isEmpty()) {
                    throw new MetierException("Le produit n'existe pas.");
                }
                long id = offreDao.creer(c, o);
                c.commit();
                return id;
            } catch (SQLIntegrityConstraintViolationException e) {
                c.rollback();
                // La base garantit RG-02 avec UNIQUE (boutique, produit, état)
                throw new MetierException("Vous avez déjà une offre pour ce produit dans cet état.");
            } catch (MetierException | SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void activer(long utilisateurId, long offreId) throws MetierException, SQLException {
        changerActive(utilisateurId, offreId, true);
    }

    public void desactiver(long utilisateurId, long offreId) throws MetierException, SQLException {
        changerActive(utilisateurId, offreId, false);
    }

    public List<Offre> mesOffres(long utilisateurId, long boutiqueId, int page, int taillePage)
            throws MetierException, SQLException {
        int taille = CatalogueService.limiter(taillePage);
        try (Connection c = ConnexionBD.ouvrir()) {
            verifierProprietaire(c, utilisateurId, boutiqueId, false);
            return offreDao.listerParBoutique(c, boutiqueId, taille, Math.max(0, page) * taille);
        }
    }

    /**
     * À appeler quand une boutique est suspendue (RG-01). Passez la connexion de la transaction
     * de suspension pour que le statut et les offres changent ensemble.
     */
    public int desactiverOffresDeLaBoutique(Connection c, long boutiqueId) throws SQLException {
        return offreDao.desactiverToutes(c, boutiqueId);
    }

    private void changerActive(long utilisateurId, long offreId, boolean active)
            throws MetierException, SQLException {
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                Offre o = offreDao.trouverParId(c, offreId)
                        .orElseThrow(() -> new MetierException("L'offre n'existe pas."));
                verifierProprietaire(c, utilisateurId, o.boutiqueId(), active);
                offreDao.changerActive(c, offreId, active);
                c.commit();
            } catch (MetierException | SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** RG-15 : le vendeur n'accède qu'à ses offres. Si publication, RG-01 est aussi contrôlée. */
    private void verifierProprietaire(Connection c, long utilisateurId, long boutiqueId, boolean publication)
            throws MetierException, SQLException {
        OffreDao.InfoBoutique b = offreDao.infoBoutique(c, boutiqueId)
                .orElseThrow(() -> new MetierException("La boutique n'existe pas."));
        if (b.utilisateurId() != utilisateurId) {
            throw new MetierException("Cette boutique ne vous appartient pas.");
        }
        if (publication) {
            verifierBoutiqueValidee(b.statut());
        }
    }
}
