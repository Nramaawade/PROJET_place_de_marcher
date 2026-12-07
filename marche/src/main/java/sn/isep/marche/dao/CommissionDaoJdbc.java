package sn.isep.marche.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.LigneVente;

public class CommissionDaoJdbc implements CommissionDao {

    @Override
    public Optional<InfoTaux> infoTaux(Connection c, long offreId) throws SQLException {
        String sql = "SELECT b.taux_commission, p.categorie_id FROM offre o"
                + " JOIN boutique b ON b.id = o.boutique_id"
                + " JOIN produit p ON p.id = o.produit_id WHERE o.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, offreId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new InfoTaux(rs.getBigDecimal("taux_commission"), rs.getLong("categorie_id")))
                        : Optional.empty();
            }
        }
    }

    @Override
    public void definirTauxBoutique(Connection c, long boutiqueId, BigDecimal taux) throws SQLException {
        mettreAJour(c, "UPDATE boutique SET taux_commission = ? WHERE id = ?", boutiqueId, taux);
    }

    @Override
    public void definirTauxCategorie(Connection c, long categorieId, BigDecimal taux) throws SQLException {
        mettreAJour(c, "UPDATE categorie SET taux_commission = ? WHERE id = ?", categorieId, taux);
    }

    private void mettreAJour(Connection c, String sql, long id, BigDecimal taux) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (taux == null) {
                ps.setNull(1, Types.DECIMAL);
            } else {
                ps.setBigDecimal(1, taux);
            }
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<LigneVente> lignesPayees(Connection c, Long boutiqueId, LocalDateTime debut,
                                         LocalDateTime finExclue) throws SQLException {
        String sql = "SELECT lc.prix_unitaire, lc.quantite, lc.taux_commission FROM ligne_commande lc"
                + " JOIN sous_commande sc ON sc.id = lc.sous_commande_id"
                + " JOIN paiement pa ON pa.commande_id = sc.commande_id AND pa.statut = 'REUSSI'"
                + " WHERE sc.statut <> 'ANNULEE' AND pa.date_paiement >= ? AND pa.date_paiement < ?"
                + " AND (? IS NULL OR sc.boutique_id = ?)";
        List<LigneVente> lignes = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(debut));
            ps.setTimestamp(2, Timestamp.valueOf(finExclue));
            if (boutiqueId == null) {
                ps.setNull(3, Types.BIGINT);
                ps.setNull(4, Types.BIGINT);
            } else {
                ps.setLong(3, boutiqueId);
                ps.setLong(4, boutiqueId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lignes.add(new LigneVente(rs.getBigDecimal("prix_unitaire"), rs.getInt("quantite"),
                            rs.getBigDecimal("taux_commission")));
                }
            }
        }
        return lignes;
    }
}

