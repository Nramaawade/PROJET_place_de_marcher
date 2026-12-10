package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import sn.isep.marche.modele.SousCommandeVue;

public interface SousCommandeVueDao {
    /** Sous-commandes payées, en préparation ou expédiées de la boutique de ce vendeur, les plus récentes d'abord. */
    List<SousCommandeVue> aTraiter(Connection c, long vendeurId, int limite) throws SQLException;
}
