package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marche.modele.Paiement;
import sn.isep.marche.modele.StatutPaiement;
import sn.isep.marche.util.ConnexionBD;

public class PaiementDAO {

    /**
     * Enregistre un nouveau paiement.
     */
    public long enregistrer(Paiement paiement) throws SQLException {

        String sql = """
            INSERT INTO paiement
            (commande_id, id_transaction, montant, statut)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, paiement.getCommandeId());
            ps.setString(2, paiement.getIdTransaction());
            ps.setBigDecimal(3, paiement.getMontant());
            ps.setString(4, paiement.getStatut().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Impossible d'enregistrer le paiement.");
    }

    /**
     * Recherche un paiement par son identifiant.
     */
    public Optional<Paiement> trouverParId(long id) throws SQLException {

        String sql = """
            SELECT *
            FROM paiement
            WHERE id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(lirePaiement(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Recherche un paiement par son identifiant de transaction.
     */
    public Optional<Paiement> trouverParTransaction(String idTransaction)
            throws SQLException {

        String sql = """
            SELECT *
            FROM paiement
            WHERE id_transaction = ?
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, idTransaction);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(lirePaiement(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Liste tous les paiements d'une commande.
     */
    public List<Paiement> listerParCommande(long commandeId)
            throws SQLException {

        List<Paiement> paiements = new ArrayList<>();

        String sql = """
            SELECT *
            FROM paiement
            WHERE commande_id = ?
            ORDER BY date_paiement DESC
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, commandeId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    paiements.add(lirePaiement(rs));
                }
            }
        }

        return paiements;
    }

    /**
     * Modifie le statut d'un paiement.
     */
    public void modifierStatut(long paiementId, StatutPaiement statut)
            throws SQLException {

        String sql = """
            UPDATE paiement
            SET statut = ?
            WHERE id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, statut.name());
            ps.setLong(2, paiementId);

            int lignesModifiees = ps.executeUpdate();

            if (lignesModifiees == 0) {
                throw new SQLException("Paiement introuvable.");
            }
        }
    }

    /**
     * Confirme le paiement et met à jour la commande
     * ainsi que toutes ses sous-commandes.
     *
     * Les trois modifications sont réalisées dans une seule transaction.
     */
    public void confirmerPaiementEtCommande(long paiementId)
            throws SQLException {

        String sqlPaiement = """
            SELECT commande_id, statut
            FROM paiement
            WHERE id = ?
            FOR UPDATE
            """;

        String sqlCommande = """
            SELECT statut
            FROM commande
            WHERE id = ?
            FOR UPDATE
            """;

        String sqlModifierPaiement = """
            UPDATE paiement
            SET statut = 'REUSSI'
            WHERE id = ?
            """;

        String sqlModifierCommande = """
            UPDATE commande
            SET statut = 'PAYEE'
            WHERE id = ?
            """;

        String sqlModifierSousCommandes = """
            UPDATE sous_commande
            SET statut = 'PAYEE'
            WHERE commande_id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir()) {

            c.setAutoCommit(false);

            try {

                long commandeId;
                String statutPaiement;

                // 1. Verrouiller et lire le paiement.
                try (PreparedStatement ps =
                             c.prepareStatement(sqlPaiement)) {

                    ps.setLong(1, paiementId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Paiement introuvable.");
                        }

                        commandeId = rs.getLong("commande_id");
                        statutPaiement = rs.getString("statut");
                    }
                }

                // 2. Vérifier le statut du paiement.
                if (!"EN_COURS".equals(statutPaiement)
                        && !"REUSSI".equals(statutPaiement)) {

                    throw new SQLException(
                            "Ce paiement ne peut pas être confirmé."
                    );
                }

                // 3. Vérifier et verrouiller la commande.
                String statutCommande;

                try (PreparedStatement ps =
                             c.prepareStatement(sqlCommande)) {

                    ps.setLong(1, commandeId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Commande introuvable.");
                        }

                        statutCommande = rs.getString("statut");
                    }
                }

                if (!"EN_ATTENTE".equals(statutCommande)
                        && !"PAYEE".equals(statutCommande)) {

                    throw new SQLException(
                            "Cette commande ne peut pas être payée."
                    );
                }

                // 4. Confirmer le paiement.
                if ("EN_COURS".equals(statutPaiement)) {

                    try (PreparedStatement ps =
                                 c.prepareStatement(sqlModifierPaiement)) {

                        ps.setLong(1, paiementId);
                        ps.executeUpdate();
                    }
                }

                // 5. Passer la commande à PAYEE.
                try (PreparedStatement ps =
                             c.prepareStatement(sqlModifierCommande)) {

                    ps.setLong(1, commandeId);
                    ps.executeUpdate();
                }

                // 6. Passer toutes les sous-commandes à PAYEE.
                try (PreparedStatement ps =
                             c.prepareStatement(sqlModifierSousCommandes)) {

                    ps.setLong(1, commandeId);
                    ps.executeUpdate();
                }

                // 7. Valider toutes les modifications.
                c.commit();

            } catch (SQLException | RuntimeException e) {

                c.rollback();
                throw e;

            } finally {

                c.setAutoCommit(true);
            }
        }
    }

    /**
     * Convertit une ligne SQL en objet Paiement.
     */
    private Paiement lirePaiement(ResultSet rs) throws SQLException {

        Timestamp date = rs.getTimestamp("date_paiement");

        return new Paiement(
            rs.getLong("id"),
            rs.getLong("commande_id"),
            rs.getString("id_transaction"),
            rs.getBigDecimal("montant"),
            StatutPaiement.valueOf(rs.getString("statut")),
            date.toLocalDateTime()
        );
    }
}