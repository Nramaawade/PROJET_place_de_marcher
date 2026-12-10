package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import sn.isep.marche.modele.EtatOffre;
import sn.isep.marche.modele.OffreVue;

public class OffreVueDaoJdbc implements OffreVueDao {

    @Override
    public List<OffreVue> listerParBoutique(
            Connection c, long boutiqueId, int limite, int decalage
    ) throws SQLException {

        String sql = "SELECT o.id, p.nom, p.marque, o.prix, o.etat, "
                + "(o.stock_physique - o.stock_reserve) AS dispo, "
                + "o.seuil_alerte, o.active "
                + "FROM offre o "
                + "JOIN produit p ON p.id = o.produit_id "
                + "WHERE o.boutique_id = ? "
                + "ORDER BY o.id LIMIT ? OFFSET ?";

        List<OffreVue> resultat = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, boutiqueId);
            ps.setInt(2, limite);
            ps.setInt(3, decalage);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new OffreVue(
                            rs.getLong("id"),
                            rs.getString("nom"),
                            rs.getString("marque"),
                            rs.getBigDecimal("prix"),
                            EtatOffre.valueOf(rs.getString("etat")),
                            rs.getInt("dispo"),
                            rs.getInt("seuil_alerte"),
                            rs.getBoolean("active")
                    ));
                }
            }
        }

        return resultat;
    }

    @Override
    public List<OffreVue> listerParProduit(
            Connection c, long produitId
    ) throws SQLException {

        String sql = "SELECT o.id, p.nom, p.marque, o.prix, o.etat, "
                + "(o.stock_physique - o.stock_reserve) AS dispo, "
                + "o.seuil_alerte, o.active "
                + "FROM offre o "
                + "JOIN produit p ON p.id = o.produit_id "
                + "JOIN boutique b ON b.id = o.boutique_id "
                + "WHERE o.produit_id = ? "
                + "AND o.active = TRUE "
                + "AND b.statut = 'VALIDEE' "
                + "AND (o.stock_physique - o.stock_reserve) > 0 "
                + "ORDER BY o.prix ASC";

        List<OffreVue> resultat = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, produitId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new OffreVue(
                            rs.getLong("id"),
                            rs.getString("nom"),
                            rs.getString("marque"),
                            rs.getBigDecimal("prix"),
                            EtatOffre.valueOf(rs.getString("etat")),
                            rs.getInt("dispo"),
                            rs.getInt("seuil_alerte"),
                            rs.getBoolean("active")
                    ));
                }
            }
        }

        return resultat;
    }
}