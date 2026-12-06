package sn.isep.marche.dao;

import sn.isep.marche.modele.Boutique;
import sn.isep.marche.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class BoutiqueDAO {

    // Ajouter une boutique
    public long ajouter(Boutique boutique) throws SQLException {

        String sql = """
                INSERT INTO boutique
                (utilisateur_id, nom, description,
                 coordonnees_reversement, statut,
                 taux_commission, date_demande)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, boutique.getUtilisateurId());
            ps.setString(2, boutique.getNom());
            ps.setString(3, boutique.getDescription());
            ps.setString(4, boutique.getCoordonneesReversement());
            ps.setString(5, boutique.getStatut());
            ps.setDouble(6, boutique.getTauxCommission());
            ps.setTimestamp(7, Timestamp.valueOf(boutique.getDateDemande()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Impossible de récupérer l'identifiant de la boutique.");
    }

    // Rechercher une boutique par l'identifiant de son propriétaire
    public Boutique trouverParUtilisateur(long utilisateurId)
            throws SQLException {

        String sql = """
                SELECT * FROM boutique
                WHERE utilisateur_id = ?
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, utilisateurId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Boutique boutique = new Boutique();

                    boutique.setId(rs.getLong("id"));
                    boutique.setUtilisateurId(rs.getLong("utilisateur_id"));
                    boutique.setNom(rs.getString("nom"));
                    boutique.setDescription(rs.getString("description"));
                    boutique.setCoordonneesReversement(
                            rs.getString("coordonnees_reversement"));
                    boutique.setStatut(rs.getString("statut"));
                    boutique.setTauxCommission(rs.getDouble("taux_commission"));
                    boutique.setDateDemande(
                            rs.getTimestamp("date_demande").toLocalDateTime());

                    return boutique;
                }
            }
        }

        return null;
    }
}
