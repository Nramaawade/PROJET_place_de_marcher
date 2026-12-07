package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.Offre;

public interface OffreDao {
    /** Statut et propriétaire d'une boutique, lus dans la même transaction que l'offre. */
    record InfoBoutique(String statut, long utilisateurId) { }

    long creer(Connection c, Offre o) throws SQLException;

    Optional<Offre> trouverParId(Connection c, long id) throws SQLException;

    List<Offre> listerParBoutique(Connection c, long boutiqueId, int limite, int decalage) throws SQLException;

    void changerActive(Connection c, long offreId, boolean active) throws SQLException;

    /** Désactive toutes les offres d'une boutique (suspension, RG-01). Renvoie le nombre d'offres touchées. */
    int desactiverToutes(Connection c, long boutiqueId) throws SQLException;

    Optional<InfoBoutique> infoBoutique(Connection c, long boutiqueId) throws SQLException;
}
