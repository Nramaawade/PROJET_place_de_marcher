package sn.isep.marche.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import sn.isep.marche.dao.CategorieDao;
import sn.isep.marche.dao.CategorieDaoJdbc;
import sn.isep.marche.dao.ProduitDao;
import sn.isep.marche.dao.ProduitDaoJdbc;
import sn.isep.marche.modele.Attribut;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.Produit;
import sn.isep.marche.modele.Role;
import sn.isep.marche.util.ConnexionBD;

/** Règles du catalogue : EF-05 (arbre de catégories) et EF-06 (fiches produit). */
public class CatalogueService {
    public static final int TAILLE_PAGE_MAX = 50;

    private final CategorieDao categorieDao = new CategorieDaoJdbc();
    private final ProduitDao produitDao = new ProduitDaoJdbc();

    // ---------- Règles pures, testables sans base de données ----------

    public static final int NOM_PRODUIT_MAX = 150;
    public static final int MARQUE_MAX = 100;
    public static final int NOM_ATTRIBUT_MAX = 50;
    public static final int VALEUR_ATTRIBUT_MAX = 100;
    public static final int ATTRIBUTS_MAX = 30;

    /** EF-06 : les limites correspondent aux colonnes de la base (sinon MySQL refuserait l'insertion). */
    public static void validerProduit(Produit p) throws MetierException {
        validerNom(p.nom(), "Le nom du produit");
        if (p.nom().trim().length() > NOM_PRODUIT_MAX) {
            throw new MetierException("Le nom du produit est limité à " + NOM_PRODUIT_MAX + " caractères.");
        }
        if (p.marque() != null && p.marque().trim().length() > MARQUE_MAX) {
            throw new MetierException("La marque est limitée à " + MARQUE_MAX + " caractères.");
        }
        validerAttributs(p.attributs());
    }

    /** Pas d'attribut vide, pas de doublon (même nom et même valeur : clé primaire de la table). */
    public static void validerAttributs(List<Attribut> attributs) throws MetierException {
        if (attributs == null) {
            return;
        }
        if (attributs.size() > ATTRIBUTS_MAX) {
            throw new MetierException("Un produit ne peut pas avoir plus de " + ATTRIBUTS_MAX + " attributs.");
        }
        java.util.Set<String> vus = new java.util.HashSet<>();
        for (Attribut a : attributs) {
            if (a.nom() == null || a.nom().isBlank() || a.valeur() == null || a.valeur().isBlank()) {
                throw new MetierException("Chaque attribut doit avoir un nom et une valeur.");
            }
            if (a.nom().trim().length() > NOM_ATTRIBUT_MAX || a.valeur().trim().length() > VALEUR_ATTRIBUT_MAX) {
                throw new MetierException("Attribut « " + a.nom() + " » trop long (nom " + NOM_ATTRIBUT_MAX
                        + ", valeur " + VALEUR_ATTRIBUT_MAX + " caractères maximum).");
            }
            if (!vus.add(a.nom().trim().toLowerCase() + "=" + a.valeur().trim().toLowerCase())) {
                throw new MetierException("L'attribut « " + a.nom().trim() + " : " + a.valeur().trim()
                        + " » est en double.");
            }
        }
    }

    public static void validerNom(String nom, String champ) throws MetierException {
        if (nom == null || nom.isBlank()) {
            throw new MetierException(champ + " est obligatoire.");
        }
        if (nom.trim().length() > 100) {
            throw new MetierException(champ + " ne doit pas dépasser 100 caractères.");
        }
    }

    /** Le taux est une fraction : 0.10 pour 10 %. Il peut être absent (null). */
    public static void validerTaux(BigDecimal taux) throws MetierException {
        if (taux != null && (taux.signum() < 0 || taux.compareTo(BigDecimal.ONE) > 0)) {
            throw new MetierException("Le taux de commission doit être compris entre 0 et 1 (ex. 0,10 pour 10 %).");
        }
    }

    /**
     * Vrai si donner nouveauParentId comme parent à la catégorie categorieId crée une boucle :
     * la catégorie serait sa propre parente, directement ou par ses sous-catégories.
     */
    public static boolean creeUnCycle(List<Categorie> toutes, long categorieId, Long nouveauParentId) {
        Map<Long, Categorie> parId = toutes.stream().collect(Collectors.toMap(Categorie::id, Function.identity()));
        Long courant = nouveauParentId;
        int garde = toutes.size() + 1;
        while (courant != null && garde-- > 0) {
            if (courant == categorieId) {
                return true;
            }
            Categorie c = parId.get(courant);
            courant = (c == null) ? null : c.parentId();
        }
        return false;
    }

    public static int limiter(int taillePage) {
        return Math.max(1, Math.min(taillePage, TAILLE_PAGE_MAX));
    }

    // ---------- Opérations (avec transaction JDBC explicite) ----------

    public long creerCategorie(String nom, Long parentId, BigDecimal taux) throws MetierException, SQLException {
        Session.exiger(Role.ADMIN);
        validerNom(nom, "Le nom de la catégorie");
        validerTaux(taux);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                if (parentId != null && categorieDao.trouverParId(c, parentId).isEmpty()) {
                    throw new MetierException("La catégorie parente n'existe pas.");
                }
                long id = categorieDao.creer(c, new Categorie(0, parentId, nom.trim(), taux));
                c.commit();
                return id;
            } catch (MetierException | SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void deplacerCategorie(long id, Long nouveauParentId) throws MetierException, SQLException {
        Session.exiger(Role.ADMIN);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                Optional<Categorie> cat = categorieDao.trouverParId(c, id);
                if (cat.isEmpty()) {
                    throw new MetierException("La catégorie n'existe pas.");
                }
                if (nouveauParentId != null && categorieDao.trouverParId(c, nouveauParentId).isEmpty()) {
                    throw new MetierException("La catégorie parente n'existe pas.");
                }
                if (creeUnCycle(categorieDao.listerToutes(c), id, nouveauParentId)) {
                    throw new MetierException("Une catégorie ne peut pas devenir sa propre parente.");
                }
                Categorie a = cat.get();
                categorieDao.mettreAJour(c, new Categorie(a.id(), nouveauParentId, a.nom(), a.tauxCommission()));
                c.commit();
            } catch (MetierException | SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Categorie> toutesLesCategories() throws SQLException {
        try (Connection c = ConnexionBD.ouvrir()) {
            return categorieDao.listerToutes(c);
        }
    }

    public long creerProduit(Produit p) throws MetierException, SQLException {
        if (!Session.aLeRole(Role.ADMIN)) {
            Session.exiger(Role.VENDEUR);
        }
        validerProduit(p);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                if (categorieDao.trouverParId(c, p.categorieId()).isEmpty()) {
                    throw new MetierException("La catégorie du produit n'existe pas.");
                }
                long id = produitDao.creer(c, p);
                c.commit();
                return id;
            } catch (MetierException | SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Produit> produitsDeLaCategorie(long categorieId, int page, int taillePage) throws SQLException {
        int taille = limiter(taillePage);
        try (Connection c = ConnexionBD.ouvrir()) {
            return produitDao.listerParCategorie(c, categorieId, taille, Math.max(0, page) * taille);
        }
    }
}
