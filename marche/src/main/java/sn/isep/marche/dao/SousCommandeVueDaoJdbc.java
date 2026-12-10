package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sn.isep.marche.modele.SousCommandeVue;
import sn.isep.marche.modele.StatutSousCommande;
import sn.isep.marche.modele.StatutSuivi;

public class SousCommandeVueDaoJdbc implements SousCommandeVueDao {

    private static final String SQL = "SELECT sc.id, sc.commande_id, co.date_creation, u.nom AS client, sc.statut,"
            + " (SELECT COALESCE(SUM(lc.prix_unitaire * lc.quantite), 0) FROM ligne_commande lc"
            + "   WHERE lc.sous_commande_id = sc.id) AS total,"
            + " ex.id AS expedition_id, ex.transporteur, ex.numero_suivi,"
            + " (SELECT es.statut FROM evenement_suivi es WHERE es.expedition_id = ex.id"
            + "   ORDER BY es.date_evenement DESC, es.id DESC LIMIT 1) AS dernier_suivi"
            + " FROM sous_commande sc"
            + " JOIN boutique b ON b.id = sc.boutique_id"
            + " JOIN commande co ON co.id = sc.commande_id"
            + " JOIN utilisateur u ON u.id = co.utilisateur_id"
            + " LEFT JOIN expedition ex ON ex.sous_commande_id = sc.id"
            + " WHERE b.utilisateur_id = ? AND sc.statut IN ('PAYEE','EN_PREPARATION','EXPEDIEE')"
            + " ORDER BY co.date_creation DESC, sc.id DESC LIMIT ?";

    @Override
    public List<SousCommandeVue> aTraiter(Connection c, long vendeurId, int limite) throws SQLException {
        List<SousCommandeVue> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(SQL)) {
            ps.setLong(1, vendeurId);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long ex = rs.getLong("expedition_id");
                    Long expeditionId = rs.wasNull() ? null : ex;
                    String suivi = rs.getString("dernier_suivi");
                    liste.add(new SousCommandeVue(rs.getLong("id"), rs.getLong("commande_id"),
                            rs.getTimestamp("date_creation").toLocalDateTime(), rs.getString("client"),
                            rs.getBigDecimal("total"), StatutSousCommande.valueOf(rs.getString("statut")),
                            expeditionId, rs.getString("transporteur"), rs.getString("numero_suivi"),
                            suivi == null ? null : StatutSuivi.valueOf(suivi)));
                }
            }
        }
        return liste;
    }
}
