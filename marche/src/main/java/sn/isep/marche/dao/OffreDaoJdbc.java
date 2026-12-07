package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.EtatOffre;
import sn.isep.marche.modele.Offre;

public class OffreDaoJdbc implements OffreDao {
    private static final String COLONNES =
            "id, boutique_id, produit_id, prix, etat, stock_physique, stock_reserve, seuil_alerte, active, version";

    @Override
    public long creer(Connection c, Offre o) throws SQLException {
        String sql = "INSERT INTO offre(boutique_id, produit_id, prix, etat, stock_physique, "
                + "stock_reserve, seuil_alerte, active) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, o.boutiqueId());
            ps.setLong(2, o.produitId());
            ps.setBigDecimal(3, o.prix());
            ps.setString(4, o.etat().name());
            ps.setInt(5, o.stockPhysique());
            ps.setInt(6, o.stockReserve());
            ps.setInt(7, o.seuilAlerte());
            ps.setBoolean(8, o.active());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    @Override
    public Optional<Offre> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLONNES + " FROM offre WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(lire(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Offre> listerParBoutique(Connection c, long boutiqueId, int limite, int decalage)
            throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM offre WHERE boutique_id = ? ORDER BY id LIMIT ? OFFSET ?";
        List<Offre> resultat = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, boutiqueId);
            ps.setInt(2, limite);
            ps.setInt(3, decalage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(lire(rs));
                }
            }
        }
        return resultat;
    }

    @Override
    public void changerActive(Connection c, long offreId, boolean active) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE offre SET active = ? WHERE id = ?")) {
            ps.setBoolean(1, active);
            ps.setLong(2, offreId);
            ps.executeUpdate();
        }
    }

    @Override
    public int desactiverToutes(Connection c, long boutiqueId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE offre SET active = FALSE WHERE boutique_id = ? AND active = TRUE")) {
            ps.setLong(1, boutiqueId);
            return ps.executeUpdate();
        }
    }

    @Override
    public Optional<InfoBoutique> infoBoutique(Connection c, long boutiqueId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT statut, utilisateur_id FROM boutique WHERE id = ?")) {
            ps.setLong(1, boutiqueId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new InfoBoutique(rs.getString("statut"), rs.getLong("utilisateur_id")))
                        : Optional.empty();
            }
        }
    }

    private Offre lire(ResultSet rs) throws SQLException {
        return new Offre(rs.getLong("id"), rs.getLong("boutique_id"), rs.getLong("produit_id"),
                rs.getBigDecimal("prix"), EtatOffre.valueOf(rs.getString("etat")),
                rs.getInt("stock_physique"), rs.getInt("stock_reserve"), rs.getInt("seuil_alerte"),
                rs.getBoolean("active"), rs.getInt("version"));
    }
}
