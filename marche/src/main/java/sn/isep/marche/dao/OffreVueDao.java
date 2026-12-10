package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import sn.isep.marche.modele.OffreVue;

public interface OffreVueDao {

    List<OffreVue> listerParBoutique(
            Connection c,
            long boutiqueId,
            int limite,
            int decalage
    ) throws SQLException;

    List<OffreVue> listerParProduit(
            Connection c,
            long produitId
    ) throws SQLException;
}