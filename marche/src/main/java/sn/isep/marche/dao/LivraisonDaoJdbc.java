package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.StatutSousCommande;

public class LivraisonDaoJdbc implements LivraisonDao {

    @Override
    public Optional<InfoSousCommande> infoSousCommande(Connection c, long sousCommandeId, boolean verrouiller)
            throws SQLException {
        String sql = "SELECT sc.id, sc.commande_id, sc.boutique_id, sc.statut,"
                + " b.utilisateur_id AS vendeur_id, co.utilisateur_id AS client_id"
                + " FROM sous_commande sc"
                + " JOIN boutique b ON b.id = sc.boutique_id"
                + " JOIN commande co ON co.id = sc.commande_id"
                + " WHERE sc.id = ?" + (verrouiller ? " FOR UPDATE OF sc" : "");
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, sousCommandeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new InfoSousCommande(rs.getLong("id"), rs.getLong("commande_id"),
                        rs.getLong("boutique_id"), rs.getLong("vendeur_id"), rs.getLong("client_id"),
                        StatutSousCommande.valueOf(rs.getString("statut"))));
            }
        }
    }

    @Override
    public void changerStatut(Connection c, long sousCommandeId, StatutSousCommande statut) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE sous_commande SET statut = ? WHERE id = ?")) {
            ps.setString(1, statut.name());
            ps.setLong(2, sousCommandeId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<StatutSousCommande> statutsDeLaCommande(Connection c, long commandeId) throws SQLException {
        List<StatutSousCommande> statuts = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT statut FROM sous_commande WHERE commande_id = ?")) {
            ps.setLong(1, commandeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    statuts.add(StatutSousCommande.valueOf(rs.getString("statut")));
                }
            }
        }
        return statuts;
    }

    @Override
    public void marquerCommandeLivree(Connection c, long commandeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE commande SET statut = 'LIVREE' WHERE id = ?")) {
            ps.setLong(1, commandeId);
            ps.executeUpdate();
        }
    }
}
