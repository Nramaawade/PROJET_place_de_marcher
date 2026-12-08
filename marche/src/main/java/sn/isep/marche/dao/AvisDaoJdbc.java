package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import sn.isep.marche.modele.StatutSousCommande;

public class AvisDaoJdbc implements AvisDao {

    @Override
    public Optional<InfoLigne> infoLigne(Connection c, long ligneCommandeId) throws SQLException {
        String sql = "SELECT co.utilisateur_id AS client_id, sc.statut FROM ligne_commande lc"
                + " JOIN sous_commande sc ON sc.id = lc.sous_commande_id"
                + " JOIN commande co ON co.id = sc.commande_id WHERE lc.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, ligneCommandeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new InfoLigne(rs.getLong("client_id"),
                                StatutSousCommande.valueOf(rs.getString("statut"))))
                        : Optional.empty();
            }
        }
    }

    @Override
    public long creer(Connection c, long ligneCommandeId, int note, String commentaire) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO avis(ligne_commande_id, note, commentaire) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, ligneCommandeId);
            ps.setInt(2, note);
            ps.setString(3, commentaire);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
