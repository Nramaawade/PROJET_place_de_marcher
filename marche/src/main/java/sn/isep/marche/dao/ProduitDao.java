package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marche.modele.Produit;

public interface ProduitDao {
    /** Enregistre le produit et ses attributs, et renvoie son identifiant. */
    long creer(Connection c, Produit p) throws SQLException;

    Optional<Produit> trouverParId(Connection c, long id) throws SQLException;

    /** Liste paginée (LIMIT / OFFSET), triée par identifiant. */
    List<Produit> listerParCategorie(Connection c, long categorieId, int limite, int decalage)
            throws SQLException;
}
