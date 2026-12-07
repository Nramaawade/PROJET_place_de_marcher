package sn.isep.marche.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import sn.isep.marche.dao.CategorieDao;
import sn.isep.marche.dao.CategorieDaoJdbc;
import sn.isep.marche.dao.RechercheDao;
import sn.isep.marche.dao.RechercheDaoJdbc;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.CritereRecherche;
import sn.isep.marche.modele.ResultatRecherche;
import sn.isep.marche.util.ConnexionBD;

/** Recherche à facettes : EF-09 (texte), EF-10 (filtres), EF-11 (compteurs), EF-12 (tri, pagination). */
public class RechercheService {
    private final RechercheDao rechercheDao = new RechercheDaoJdbc();
    private final CategorieDao categorieDao = new CategorieDaoJdbc();

    // ---------- Règles pures, testables sans base de données ----------

    public static void valider(CritereRecherche c) throws MetierException {
        if (c == null) {
            throw new MetierException("Les critères de recherche sont obligatoires.");
        }
        if (c.texte() != null && c.texte().length() > 100) {
            throw new MetierException("Le texte recherché ne doit pas dépasser 100 caractères.");
        }
        BigDecimal min = c.prixMin();
        BigDecimal max = c.prixMax();
        if ((min != null && min.signum() < 0) || (max != null && max.signum() < 0)) {
            throw new MetierException("Les prix ne peuvent pas être négatifs.");
        }
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new MetierException("Le prix minimum ne peut pas dépasser le prix maximum.");
        }
        if (c.noteMin() != null && (c.noteMin() < 1 || c.noteMin() > 5)) {
            throw new MetierException("La note minimale doit être comprise entre 1 et 5.");
        }
    }

    /** La catégorie choisie et toutes ses sous-catégories, à tous les niveaux. */
    public static List<Long> descendants(List<Categorie> toutes, long racineId) {
        List<Long> resultat = new ArrayList<>();
        Set<Long> vues = new HashSet<>();
        Deque<Long> aTraiter = new ArrayDeque<>();
        aTraiter.add(racineId);
        while (!aTraiter.isEmpty()) {
            long id = aTraiter.poll();
            if (!vues.add(id)) {
                continue;
            }
            resultat.add(id);
            for (Categorie c : toutes) {
                if (c.parentId() != null && c.parentId() == id) {
                    aTraiter.add(c.id());
                }
            }
        }
        return resultat;
    }

    // ---------- Opération ----------

    public ResultatRecherche rechercher(CritereRecherche crit) throws MetierException, SQLException {
        valider(crit);
        int taille = CatalogueService.limiter(crit.taille());
        int page = Math.max(0, crit.page());
        try (Connection c = ConnexionBD.ouvrir()) {
            List<Long> categories = null;
            if (crit.categorieId() != null) {
                categories = descendants(categorieDao.listerToutes(c), crit.categorieId());
            }
            return rechercheDao.rechercher(c, crit, categories, taille, page * taille);
        }
    }
}
