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

import sn.isep.marche.modele.Remboursement;
import sn.isep.marche.modele.StatutRemboursement;
import sn.isep.marche.util.ConnexionBD;

public class RemboursementDAO {

    /**
     * Enregistre une nouvelle demande de remboursement.
     */
    public long enregistrer(Remboursement remboursement) throws SQLException {

        String sql = """
            INSERT INTO remboursement
            (paiement_id, montant, motif, statut)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, remboursement.getPaiementId());
            ps.setBigDecimal(2, remboursement.getMontant());
            ps.setString(3, remboursement.getMotif());
            ps.setString(4, remboursement.getStatut().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Impossible d'enregistrer le remboursement.");
    }

    /**
     * Recherche un remboursement par son identifiant.
     */
    public Optional<Remboursement> trouverParId(long id) throws SQLException {

        String sql = """
            SELECT *
            FROM remboursement
            WHERE id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(lireRemboursement(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Liste les remboursements liés à un paiement.
     */
    public List<Remboursement> listerParPaiement(long paiementId)
            throws SQLException {

        List<Remboursement> remboursements = new ArrayList<>();

        String sql = """
            SELECT *
            FROM remboursement
            WHERE paiement_id = ?
            ORDER BY date_demande DESC
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, paiementId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    remboursements.add(lireRemboursement(rs));
                }
            }
        }

        return remboursements;
    }

    /**
     * Modifie le statut et la référence de transaction.
     */
    public void modifierStatut(
            long remboursementId,
            StatutRemboursement statut,
            String idTransaction) throws SQLException {

        String sql = """
            UPDATE remboursement
            SET statut = ?,
                id_transaction_remboursement = ?,
                date_traitement = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (Connection c = ConnexionBD.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, statut.name());
            ps.setString(2, idTransaction);
            ps.setLong(3, remboursementId);

            int lignesModifiees = ps.executeUpdate();

            if (lignesModifiees == 0) {
                throw new SQLException("Remboursement introuvable.");
            }
        }
    }

    /**
     * Convertit une ligne SQL en objet Remboursement.
     */
    private Remboursement lireRemboursement(ResultSet rs)
            throws SQLException {

        Remboursement remboursement = new Remboursement();

        remboursement.setId(rs.getLong("id"));
        remboursement.setPaiementId(rs.getLong("paiement_id"));
        remboursement.setIdTransactionRemboursement(
                rs.getString("id_transaction_remboursement"));
        remboursement.setMontant(rs.getBigDecimal("montant"));
        remboursement.setMotif(rs.getString("motif"));

        remboursement.setStatut(
                StatutRemboursement.valueOf(rs.getString("statut")));

        Timestamp dateDemande = rs.getTimestamp("date_demande");
        if (dateDemande != null) {
            remboursement.setDateDemande(dateDemande.toLocalDateTime());
        }

        Timestamp dateTraitement = rs.getTimestamp("date_traitement");
        if (dateTraitement != null) {
            remboursement.setDateTraitement(dateTraitement.toLocalDateTime());
        }

        return remboursement;
    }
}
