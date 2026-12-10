package sn.isep.marche.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import sn.isep.marche.dao.OffreVueDao;
import sn.isep.marche.dao.OffreVueDaoJdbc;
import sn.isep.marche.modele.OffreVue;
import sn.isep.marche.util.ConnexionBD;

public class OffreVueService {

    private final OffreVueDao offreVueDao;

    public OffreVueService() {
        this.offreVueDao = new OffreVueDaoJdbc();
    }

    public List<OffreVue> listerParProduit(long produitId)
            throws SQLException {

        if (produitId <= 0) {
            throw new IllegalArgumentException("Produit invalide.");
        }

        try (Connection connexion = ConnexionBD.ouvrir()) {
            return offreVueDao.listerParProduit(connexion, produitId);
        }
    }
}