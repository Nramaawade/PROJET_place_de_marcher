package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marche.modele.Categorie;

public class CategorieDaoJdbc implements CategorieDao {

    @Override
    public long creer(Connection c, Categorie cat) throws SQLException {
        String sql = "INSERT INTO categorie(parent_id, nom, taux_commission) VALUES (?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, cat);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    @Override
    public Optional<Categorie> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, parent_id, nom, taux_commission FROM categorie WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(lire(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Categorie> listerToutes(Connection c) throws SQLException {
        List<Categorie> resultat = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, parent_id, nom, taux_commission FROM categorie ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(lire(rs));
            }
        }
        return resultat;
    }

    @Override
    public void mettreAJour(Connection c, Categorie cat) throws SQLException {
        String sql = "UPDATE categorie SET parent_id = ?, nom = ?, taux_commission = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            remplir(ps, cat);
            ps.setLong(4, cat.id());
            ps.executeUpdate();
        }
    }

    private void remplir(PreparedStatement ps, Categorie cat) throws SQLException {
        if (cat.parentId() == null) {
            ps.setNull(1, Types.BIGINT);
        } else {
            ps.setLong(1, cat.parentId());
        }
        ps.setString(2, cat.nom());
        ps.setBigDecimal(3, cat.tauxCommission());
    }

    // Le passage ResultSet -> objet est écrit à la main (imposé par l'énoncé)
    private Categorie lire(ResultSet rs) throws SQLException {
        long parent = rs.getLong("parent_id");
        Long parentId = rs.wasNull() ? null : parent;
        return new Categorie(rs.getLong("id"), parentId, rs.getString("nom"),
                rs.getBigDecimal("taux_commission"));
    }
}
