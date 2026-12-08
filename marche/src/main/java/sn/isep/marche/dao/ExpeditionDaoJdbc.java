package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.EvenementSuivi;
import sn.isep.marche.modele.Expedition;
import sn.isep.marche.modele.StatutSuivi;

public class ExpeditionDaoJdbc implements ExpeditionDao {

    @Override
    public long creer(Connection c, Expedition e) throws SQLException {
        String sql = "INSERT INTO expedition(sous_commande_id, transporteur, numero_suivi) VALUES (?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, e.sousCommandeId());
            ps.setString(2, e.transporteur());
            ps.setString(3, e.numeroSuivi());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    @Override
    public Optional<Expedition> trouverParId(Connection c, long id) throws SQLException {
        return trouver(c, "WHERE id = ?", id);
    }

    @Override
    public Optional<Expedition> trouverParSousCommande(Connection c, long sousCommandeId) throws SQLException {
        return trouver(c, "WHERE sous_commande_id = ?", sousCommandeId);
    }

    private Optional<Expedition> trouver(Connection c, String condition, long valeur) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, sous_commande_id, transporteur, numero_suivi FROM expedition " + condition)) {
            ps.setLong(1, valeur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new Expedition(rs.getLong("id"), rs.getLong("sous_commande_id"),
                                rs.getString("transporteur"), rs.getString("numero_suivi")))
                        : Optional.empty();
            }
        }
    }

    @Override
    public void ajouterEvenement(Connection c, long expeditionId, StatutSuivi statut, LocalDateTime date)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO evenement_suivi(expedition_id, statut, date_evenement) VALUES (?,?,?)")) {
            ps.setLong(1, expeditionId);
            ps.setString(2, statut.name());
            ps.setTimestamp(3, Timestamp.valueOf(date));
            ps.executeUpdate();
        }
    }

    @Override
    public List<EvenementSuivi> evenements(Connection c, long expeditionId) throws SQLException {
        List<EvenementSuivi> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT statut, date_evenement FROM evenement_suivi WHERE expedition_id = ?"
                        + " ORDER BY date_evenement, id")) {
            ps.setLong(1, expeditionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new EvenementSuivi(StatutSuivi.valueOf(rs.getString("statut")),
                            rs.getTimestamp("date_evenement").toLocalDateTime()));
                }
            }
        }
        return liste;
    }
}
