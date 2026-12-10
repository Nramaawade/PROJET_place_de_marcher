package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TableauBordDaoJdbc implements TableauBordDao {

    @Override
    public int sousCommandesATraiter(Connection c, long vendeurId) throws SQLException {
        return compter(c, "SELECT COUNT(*) FROM sous_commande sc JOIN boutique b ON b.id = sc.boutique_id"
                + " WHERE b.utilisateur_id = ? AND sc.statut IN ('PAYEE','EN_PREPARATION')", vendeurId);
    }

    @Override
    public int offresSousLeSeuil(Connection c, long vendeurId) throws SQLException {
        return compter(c, "SELECT COUNT(*) FROM offre o JOIN boutique b ON b.id = o.boutique_id"
                + " WHERE b.utilisateur_id = ? AND o.active = TRUE"
                + " AND (o.stock_physique - o.stock_reserve) <= o.seuil_alerte", vendeurId);
    }

    @Override
    public int boutiquesParStatut(Connection c, String statut) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM boutique WHERE statut = ?")) {
            ps.setString(1, statut);
            return lire(ps);
        }
    }

    private int compter(Connection c, String sql, long valeur) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, valeur);
            return lire(ps);
        }
    }

    private int lire(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}

