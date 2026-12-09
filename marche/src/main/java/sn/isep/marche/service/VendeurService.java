package sn.isep.marche.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import sn.isep.marche.dao.OffreDao;
import sn.isep.marche.dao.OffreDaoJdbc;
import sn.isep.marche.dao.OffreVueDao;
import sn.isep.marche.dao.OffreVueDaoJdbc;
import sn.isep.marche.modele.OffreVue;
import sn.isep.marche.util.ConnexionBD;

/** Données de l'espace vendeur : un vendeur ne voit que les offres de sa boutique (RG-15). */
public class VendeurService {
    public record PageOffres(List<OffreVue> offres, boolean pageSuivante) { }

    private final OffreDao offreDao = new OffreDaoJdbc();
    private final OffreVueDao vueDao = new OffreVueDaoJdbc();

    public PageOffres mesOffres(long utilisateurId, long boutiqueId, int page, int taillePage)
            throws MetierException, SQLException {
        int taille = CatalogueService.limiter(taillePage);
        try (Connection c = ConnexionBD.ouvrir()) {
            OffreDao.InfoBoutique b = offreDao.infoBoutique(c, boutiqueId)
                    .orElseThrow(() -> new MetierException("La boutique n'existe pas."));
            if (b.utilisateurId() != utilisateurId) {
                throw new MetierException("Cette boutique ne vous appartient pas.");
            }
            // On demande une ligne de plus pour savoir s'il existe une page suivante
            List<OffreVue> lues = vueDao.listerParBoutique(c, boutiqueId, taille + 1, Math.max(0, page) * taille);
            boolean suivante = lues.size() > taille;
            return new PageOffres(new ArrayList<>(suivante ? lues.subList(0, taille) : lues), suivante);
        }
    }
}

