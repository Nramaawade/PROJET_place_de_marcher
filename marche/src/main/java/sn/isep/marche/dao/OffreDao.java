package sn.isep.marche.dao;

import sn.isep.marche.modele.OffreVue;
import sn.isep.marche.modele.Offre;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface OffreDao {

    record InfoBoutique(String statut, long utilisateurId) { }

    long creer(Connection c, Offre o) throws SQLException;

    Optional<Offre> trouverParId(Connection c, long id) throws SQLException;

    List<Offre> listerParBoutique(
            Connection c, long boutiqueId, int limite, int decalage
    ) throws SQLException;

    List<OffreVue> listerParProduit(
            Connection c, long produitId
    ) throws SQLException;

    void changerActive(
            Connection c, long offreId, boolean active
    ) throws SQLException;

    int desactiverToutes(
            Connection c, long boutiqueId
    ) throws SQLException;

    Optional<InfoBoutique> infoBoutique(
            Connection c, long boutiqueId
    ) throws SQLException;
}