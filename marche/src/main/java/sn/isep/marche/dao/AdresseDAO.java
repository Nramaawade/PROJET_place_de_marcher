package sn.isep.marche.dao;

import sn.isep.marche.modele.Adresse;
import sn.isep.marche.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AdresseDAO {

    public long ajouter(Adresse adresse) throws SQLException {

        String sql = """
                INSERT INTO adresse (utilisateur_id, rue, ville, par_defaut)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, adresse.getUtilisateurId());
            ps.setString(2, adresse.getRue());
            ps.setString(3, adresse.getVille());
            ps.setBoolean(4, adresse.isParDefaut());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Impossible de récupérer l'identifiant de l'adresse.");
    }
    public java.util.List<Adresse> listerParUtilisateur(long utilisateurId)
        throws SQLException {

    String sql = """
            SELECT id, utilisateur_id, rue, ville, par_defaut
            FROM adresse
            WHERE utilisateur_id = ?
            """;

    java.util.List<Adresse> adresses = new java.util.ArrayList<>();

    try (Connection connexion = ConnexionBD.ouvrir();
         PreparedStatement ps = connexion.prepareStatement(sql)) {

        ps.setLong(1, utilisateurId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Adresse adresse = new Adresse();

                adresse.setId(rs.getLong("id"));
                adresse.setUtilisateurId(rs.getLong("utilisateur_id"));
                adresse.setRue(rs.getString("rue"));
                adresse.setVille(rs.getString("ville"));
                adresse.setParDefaut(rs.getBoolean("par_defaut"));

                adresses.add(adresse);
            }
        }
    }

    return adresses;
}
public boolean modifier(Adresse adresse) throws SQLException {

    String sql = """
            UPDATE adresse
            SET rue = ?, ville = ?, par_defaut = ?
            WHERE id = ? AND utilisateur_id = ?
            """;

    try (Connection connexion = ConnexionBD.ouvrir();
         PreparedStatement ps = connexion.prepareStatement(sql)) {

        ps.setString(1, adresse.getRue());
        ps.setString(2, adresse.getVille());
        ps.setBoolean(3, adresse.isParDefaut());
        ps.setLong(4, adresse.getId());
        ps.setLong(5, adresse.getUtilisateurId());

        return ps.executeUpdate() > 0;
    }
}
public boolean supprimer(long adresseId, long utilisateurId)
        throws SQLException {

    String sql = """
            DELETE FROM adresse
            WHERE id = ? AND utilisateur_id = ?
            """;

    try (Connection connexion = ConnexionBD.ouvrir();
         PreparedStatement ps = connexion.prepareStatement(sql)) {

        ps.setLong(1, adresseId);
        ps.setLong(2, utilisateurId);

        return ps.executeUpdate() > 0;
    }
}
}
