package sn.isep.marche.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import sn.isep.marche.dao.SousCommandeVueDao;
import sn.isep.marche.dao.SousCommandeVueDaoJdbc;
import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.SousCommandeVue;
import sn.isep.marche.util.ConnexionBD;

/** Les sous-commandes à traiter du vendeur connecté : il ne voit jamais celles des autres boutiques (RG-15). */
public class SuiviVendeurService {
    private static final int LIMITE = 100;
    private final SousCommandeVueDao dao = new SousCommandeVueDaoJdbc();

    public List<SousCommandeVue> mesSousCommandes() throws MetierException, SQLException {
        Session.exiger(Role.VENDEUR);
        long vendeurId = Session.utilisateurId();
        try (Connection c = ConnexionBD.ouvrir()) {
            return dao.aTraiter(c, vendeurId, LIMITE);
        }
    }
}
