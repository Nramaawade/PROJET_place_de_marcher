package sn.isep.marche.dao;

import sn.isep.marche.modele.MouvementStock;
import sn.isep.marche.util.ConnexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockDAO {

    // Ajouter du stock
    public void ajouterStock(long offreId, int quantite)
            throws SQLException {
        executerMouvement(offreId, quantite, "ENTREE");
    }

    // Sortir du stock
    public void sortirStock(long offreId, int quantite)
            throws SQLException {
        executerMouvement(offreId, quantite, "SORTIE");
    }

    // Réserver du stock
    public void reserverStock(long offreId, int quantite)
            throws SQLException {
        executerMouvement(offreId, quantite, "RESERVATION");
    }

    // Réserver du stock avec une connexion existante
    public void reserverStock(Connection connexion,
                              long offreId,
                              int quantite) throws SQLException {

        executerMouvement(connexion, offreId, quantite, "RESERVATION");
    }

    // Libérer une réservation
    public void libererStock(long offreId, int quantite)
            throws SQLException {
        executerMouvement(offreId, quantite, "LIBERATION");
    }

    // Exécuter un mouvement avec une connexion existante
    private void executerMouvement(Connection connexion,
                                   long offreId,
                                   int quantite,
                                   String type)
            throws SQLException {

        if (connexion == null) {
            throw new IllegalArgumentException("Connexion invalide.");
        }

        if (offreId <= 0 || quantite <= 0) {
            throw new IllegalArgumentException("Paramètres invalides.");
        }

        String sql;

        switch (type) {
            case "ENTREE" -> sql = """
                    UPDATE offre
                    SET stock_physique = stock_physique + ?,
                        version = version + 1
                    WHERE id = ?
                    """;

            case "SORTIE" -> sql = """
                    UPDATE offre
                    SET stock_physique = stock_physique - ?,
                        version = version + 1
                    WHERE id = ?
                    AND stock_physique - stock_reserve >= ?
                    """;

            case "RESERVATION" -> sql = """
                    UPDATE offre
                    SET stock_reserve = stock_reserve + ?,
                        version = version + 1
                    WHERE id = ?
                    AND stock_physique - stock_reserve >= ?
                    """;

            case "LIBERATION" -> sql = """
                    UPDATE offre
                    SET stock_reserve = stock_reserve - ?,
                        version = version + 1
                    WHERE id = ?
                    AND stock_reserve >= ?
                    """;

            default -> throw new SQLException(
                    "Type de mouvement inconnu.");
        }

        String sqlHistorique = """
                INSERT INTO mouvement_stock
                (offre_id, type, quantite)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = connexion.prepareStatement(sql);
             PreparedStatement historique =
                     connexion.prepareStatement(sqlHistorique)) {

            ps.setInt(1, quantite);
            ps.setLong(2, offreId);

            if (type.equals("SORTIE")
                    || type.equals("RESERVATION")
                    || type.equals("LIBERATION")) {
                ps.setInt(3, quantite);
            }

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "Opération impossible : offre introuvable "
                                + "ou stock insuffisant.");
            }

            historique.setLong(1, offreId);
            historique.setString(2, type);
            historique.setInt(3, quantite);

            historique.executeUpdate();
        }
    }

    // Exécuter un mouvement avec sa propre transaction
    private void executerMouvement(long offreId,
                                   int quantite,
                                   String type)
            throws SQLException {

        if (offreId <= 0 || quantite <= 0) {
            throw new IllegalArgumentException("Paramètres invalides.");
        }

        try (Connection connexion = ConnexionBD.ouvrir()) {

            connexion.setAutoCommit(false);

            try {
                executerMouvement(connexion, offreId, quantite, type);
                connexion.commit();

            } catch (SQLException | RuntimeException e) {
                connexion.rollback();
                throw e;
            }
        }
    }

    // Consulter le stock physique
    public int consulterStock(long offreId) throws SQLException {

        String sql = """
                SELECT stock_physique
                FROM offre
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, offreId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_physique");
                }
            }
        }

        throw new SQLException("Offre introuvable.");
    }

    // Consulter le stock réservé
    public int consulterStockReserve(long offreId)
            throws SQLException {

        String sql = """
                SELECT stock_reserve
                FROM offre
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, offreId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_reserve");
                }
            }
        }

        throw new SQLException("Offre introuvable.");
    }

    // Consulter le stock disponible
    public int consulterStockDisponible(long offreId)
            throws SQLException {

        String sql = """
                SELECT stock_physique - stock_reserve AS disponible
                FROM offre
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, offreId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("disponible");
                }
            }
        }

        throw new SQLException("Offre introuvable.");
    }

    // Historique des mouvements
    public List<MouvementStock> historique(long offreId)
            throws SQLException {

        String sql = """
                SELECT id, offre_id, type, quantite, date_mouvement
                FROM mouvement_stock
                WHERE offre_id = ?
                ORDER BY date_mouvement DESC
                """;

        List<MouvementStock> mouvements = new ArrayList<>();

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, offreId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    MouvementStock mouvement = new MouvementStock();

                    mouvement.setId(rs.getLong("id"));
                    mouvement.setOffreId(rs.getLong("offre_id"));
                    mouvement.setType(rs.getString("type"));
                    mouvement.setQuantite(rs.getInt("quantite"));
                    mouvement.setDateMouvement(
                            rs.getTimestamp("date_mouvement")
                                    .toLocalDateTime());

                    mouvements.add(mouvement);
                }
            }
        }

        return mouvements;
    }

    // Vérifier si le stock est en alerte
    public boolean estEnAlerte(long offreId) throws SQLException {

        String sql = """
                SELECT (stock_physique - stock_reserve) <= seuil_alerte
                FROM offre
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, offreId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean(1);
                }

                throw new SQLException("Offre introuvable.");
            }
        }
    }
}