package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import sn.isep.marche.modele.Panier;
import sn.isep.marche.modele.LignePanier;
import sn.isep.marche.modele.Offre;
import sn.isep.marche.modele.EtatOffre;
import sn.isep.marche.util.ConnexionBD;

public class PanierDAO {

    private long obtenirOuCreerPanierId(Connection c, long utilisateurId)
            throws SQLException {

        String insertion = """
            INSERT INTO panier (utilisateur_id)
            VALUES (?)
            ON DUPLICATE KEY UPDATE utilisateur_id = utilisateur_id
            """;

        try (PreparedStatement ps = c.prepareStatement(insertion)) {
            ps.setLong(1, utilisateurId);
            ps.executeUpdate();
        }

        String recherche = """
            SELECT id FROM panier
            WHERE utilisateur_id = ?
            """;

        try (PreparedStatement ps = c.prepareStatement(recherche)) {
            ps.setLong(1, utilisateurId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }

        throw new SQLException("Impossible de retrouver le panier.");
    }

    /**
     * Vérifie l'existence de l'offre, son activation,
     * la validation de sa boutique et le stock disponible.
     */
    private Offre verifierOffre(Connection c, long offreId, int quantite)
            throws SQLException {

        String sql = """
            SELECT o.id, o.boutique_id, o.produit_id, o.prix,
                   o.etat, o.stock_physique, o.stock_reserve,
                   o.seuil_alerte, o.active, o.version,
                   b.statut AS statut_boutique
            FROM offre o
            INNER JOIN boutique b ON o.boutique_id = b.id
            WHERE o.id = ?
            FOR UPDATE
            """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, offreId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                        "Cette offre n'existe pas ou sa boutique est introuvable."
                    );
                }

                Offre offre = new Offre(
                    rs.getLong("id"),
                    rs.getLong("boutique_id"),
                    rs.getLong("produit_id"),
                    rs.getBigDecimal("prix"),
                    EtatOffre.valueOf(rs.getString("etat")),
                    rs.getInt("stock_physique"),
                    rs.getInt("stock_reserve"),
                    rs.getInt("seuil_alerte"),
                    rs.getBoolean("active"),
                    rs.getInt("version")
                );

                String statutBoutique = rs.getString("statut_boutique");

                if (!"VALIDEE".equals(statutBoutique)) {
                    throw new SQLException(
                        "Impossible d'ajouter cette offre : la boutique n'est pas validée."
                    );
                }

                if (!offre.active()) {
                    throw new SQLException("Cette offre n'est plus active.");
                }

                if (quantite > offre.stockDisponible()) {
                    throw new SQLException(
                        "Stock insuffisant. Stock disponible : "
                        + offre.stockDisponible()
                    );
                }

                return offre;
            }
        }
    }

    public void ajouterOffre(long utilisateurId, long offreId, int quantite)
            throws SQLException {

        if (utilisateurId <= 0 || offreId <= 0 || quantite <= 0) {
            throw new IllegalArgumentException("Paramètres invalides.");
        }

        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);

            try {
                Offre offre = verifierOffre(c, offreId, quantite);
                long panierId = obtenirOuCreerPanierId(c, utilisateurId);

                int ancienneQuantite = 0;

                String recherche = """
                    SELECT quantite
                    FROM ligne_panier
                    WHERE panier_id = ? AND offre_id = ?
                    """;

                try (PreparedStatement ps = c.prepareStatement(recherche)) {
                    ps.setLong(1, panierId);
                    ps.setLong(2, offreId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ancienneQuantite = rs.getInt("quantite");
                        }
                    }
                }

                int nouvelleQuantite = ancienneQuantite + quantite;

                if (nouvelleQuantite > offre.stockDisponible()) {
                    throw new SQLException(
                        "Stock insuffisant pour cette quantité."
                    );
                }

                if (ancienneQuantite == 0) {

                    String insertion = """
                        INSERT INTO ligne_panier (panier_id, offre_id, quantite)
                        VALUES (?, ?, ?)
                        """;

                    try (PreparedStatement ps = c.prepareStatement(insertion)) {
                        ps.setLong(1, panierId);
                        ps.setLong(2, offreId);
                        ps.setInt(3, nouvelleQuantite);
                        ps.executeUpdate();
                    }

                } else {

                    String modification = """
                        UPDATE ligne_panier
                        SET quantite = ?
                        WHERE panier_id = ? AND offre_id = ?
                        """;

                    try (PreparedStatement ps = c.prepareStatement(modification)) {
                        ps.setInt(1, nouvelleQuantite);
                        ps.setLong(2, panierId);
                        ps.setLong(3, offreId);
                        ps.executeUpdate();
                    }
                }

                c.commit();

            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void modifierQuantite(long utilisateurId, long offreId, int quantite)
            throws SQLException {

        if (quantite <= 0) {
            throw new IllegalArgumentException(
                "La quantité doit être supérieure à zéro."
            );
        }

        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);

            try {
                long panierId = obtenirOuCreerPanierId(c, utilisateurId);

                verifierOffre(c, offreId, quantite);

                String sql = """
                    UPDATE ligne_panier
                    SET quantite = ?
                    WHERE panier_id = ? AND offre_id = ?
                    """;

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, panierId);
                    ps.setLong(3, offreId);

                    int lignesModifiees = ps.executeUpdate();

                    if (lignesModifiees == 0) {
                        throw new SQLException(
                            "Cette offre n'existe pas dans le panier."
                        );
                    }
                }

                c.commit();

            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void supprimerOffre(long utilisateurId, long offreId)
            throws SQLException {

        String sql = """
            DELETE lp FROM ligne_panier lp
            INNER JOIN panier p ON lp.panier_id = p.id
            WHERE p.utilisateur_id = ? AND lp.offre_id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, utilisateurId);
            ps.setLong(2, offreId);
            ps.executeUpdate();
        }
    }

    public void vider(long utilisateurId) throws SQLException {

        String sql = """
            DELETE lp FROM ligne_panier lp
            INNER JOIN panier p ON lp.panier_id = p.id
            WHERE p.utilisateur_id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, utilisateurId);
            ps.executeUpdate();
        }
    }

    public Panier consulter(long utilisateurId) throws SQLException {

        String recherchePanier = """
            SELECT id FROM panier
            WHERE utilisateur_id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir()) {

            long panierId;

            try (PreparedStatement ps = c.prepareStatement(recherchePanier)) {
                ps.setLong(1, utilisateurId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return new Panier(utilisateurId);
                    }

                    panierId = rs.getLong("id");
                }
            }

            Panier panier = new Panier(panierId, utilisateurId);

            String sql = """
                SELECT lp.quantite,
                       o.id, o.boutique_id, o.produit_id, o.prix,
                       o.etat, o.stock_physique, o.stock_reserve,
                       o.seuil_alerte, o.active, o.version
                FROM ligne_panier lp
                INNER JOIN offre o ON lp.offre_id = o.id
                WHERE lp.panier_id = ?
                """;

            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, panierId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Offre offre = new Offre(
                            rs.getLong("id"),
                            rs.getLong("boutique_id"),
                            rs.getLong("produit_id"),
                            rs.getBigDecimal("prix"),
                            EtatOffre.valueOf(rs.getString("etat")),
                            rs.getInt("stock_physique"),
                            rs.getInt("stock_reserve"),
                            rs.getInt("seuil_alerte"),
                            rs.getBoolean("active"),
                            rs.getInt("version")
                        );

                        LignePanier ligne = new LignePanier(
                            panierId,
                            offre,
                            rs.getInt("quantite")
                        );

                        panier.getLignes().add(ligne);
                    }
                }
            }

            return panier;
        }
    }
}
