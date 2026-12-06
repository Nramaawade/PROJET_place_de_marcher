package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marche.modele.Categorie;

public interface CategorieDao {
    /** Enregistre la catégorie et renvoie son identifiant. */
    long creer(Connection c, Categorie cat) throws SQLException;

    Optional<Categorie> trouverParId(Connection c, long id) throws SQLException;

    /** Toutes les catégories, en une seule requête (pour construire l'arbre). */
    List<Categorie> listerToutes(Connection c) throws SQLException;

    void mettreAJour(Connection c, Categorie cat) throws SQLException;
}