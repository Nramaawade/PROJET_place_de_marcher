package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import sn.isep.marche.modele.Attribut;
import sn.isep.marche.modele.Produit;

public class ProduitDaoJdbc implements ProduitDao {

    @Override
    public long creer(Connection c, Produit p) throws SQLException {
        String sql = "INSERT INTO produit(categorie_id, nom, description, marque) VALUES (?,?,?,?)";
        long id;
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.categorieId());
            ps.setString(2, p.nom());
            ps.setString(3, p.description());
            ps.setString(4, p.marque());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                id = rs.getLong(1);
            }
        }
        if (p.attributs() != null && !p.attributs().isEmpty()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO attribut(produit_id, nom, valeur) VALUES (?,?,?)")) {
                for (Attribut a : p.attributs()) {
                    ps.setLong(1, id);
                    ps.setString(2, a.nom());
                    ps.setString(3, a.valeur());
                    ps.addBatch(); // écritures groupées
                }
                ps.executeBatch();
            }
        }
        return id;
    }

    @Override
    public Optional<Produit> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, categorie_id, nom, description, marque, date_creation "
                        + "FROM produit WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(lire(rs, attributsDe(c, List.of(id)).getOrDefault(id, List.of())));
            }
        }
    }

    @Override
    public List<Produit> listerParCategorie(Connection c, long categorieId, int limite, int decalage)
            throws SQLException {
        String sql = "SELECT id, categorie_id, nom, description, marque, date_creation "
                + "FROM produit WHERE categorie_id = ? ORDER BY id LIMIT ? OFFSET ?";
        List<Produit> sansAttributs = new ArrayList<>();
        List<Long> ids = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, categorieId);
            ps.setInt(2, limite);
            ps.setInt(3, decalage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sansAttributs.add(lire(rs, List.of()));
                    ids.add(rs.getLong("id"));
                }
            }
        }
        // Une seule requête pour tous les attributs, pas une par produit (problème N+1)
        Map<Long, List<Attribut>> attributs = attributsDe(c, ids);
        List<Produit> resultat = new ArrayList<>();
        for (Produit p : sansAttributs) {
            resultat.add(new Produit(p.id(), p.categorieId(), p.nom(), p.description(), p.marque(),
                    p.dateCreation(), attributs.getOrDefault(p.id(), List.of())));
        }
        return resultat;
    }

    private Map<Long, List<Attribut>> attributsDe(Connection c, List<Long> ids) throws SQLException {
        Map<Long, List<Attribut>> resultat = new HashMap<>();
        if (ids.isEmpty()) {
            return resultat;
        }
        String marques = String.join(",", java.util.Collections.nCopies(ids.size(), "?"));
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT produit_id, nom, valeur FROM attribut WHERE produit_id IN (" + marques + ")")) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setLong(i + 1, ids.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.computeIfAbsent(rs.getLong("produit_id"), k -> new ArrayList<>())
                            .add(new Attribut(rs.getString("nom"), rs.getString("valeur")));
                }
            }
        }
        return resultat;
    }

    private Produit lire(ResultSet rs, List<Attribut> attributs) throws SQLException {
        return new Produit(rs.getLong("id"), rs.getLong("categorie_id"), rs.getString("nom"),
                rs.getString("description"), rs.getString("marque"),
                rs.getTimestamp("date_creation").toLocalDateTime(), attributs);
    }
}
