package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import sn.isep.marche.modele.CritereRecherche;
import sn.isep.marche.modele.ResultatRecherche;

public interface RechercheDao {
    /**
     * @param categorieIds catégories à inclure (la catégorie choisie et ses sous-catégories),
     *                     ou null pour ne pas filtrer par catégorie
     */
    ResultatRecherche rechercher(Connection c, CritereRecherche crit, List<Long> categorieIds,
                                 int limite, int decalage) throws SQLException;
}

