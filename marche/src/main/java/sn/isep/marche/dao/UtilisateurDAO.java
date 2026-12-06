package sn.isep.marche.dao;

import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.Utilisateur;
import sn.isep.marche.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UtilisateurDAO {

    // Enregistrer un utilisateur
    public long ajouter(Utilisateur utilisateur) throws SQLException {

        String sql = """
                INSERT INTO utilisateur
                (nom, email, telephone, mot_de_passe_hache, sel)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getEmail());
            ps.setString(3, utilisateur.getTelephone());
            ps.setString(4, utilisateur.getMotDePasseHache());
            ps.setString(5, utilisateur.getSel());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Impossible de récupérer l'identifiant utilisateur.");
    }

    // Rechercher un utilisateur par son email
    public Utilisateur trouverParEmail(String email) throws SQLException {

        String sql = """
                SELECT * FROM utilisateur WHERE email = ?
                """;

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Utilisateur utilisateur = new Utilisateur();

                    utilisateur.setId(rs.getLong("id"));
                    utilisateur.setNom(rs.getString("nom"));
                    utilisateur.setEmail(rs.getString("email"));
                    utilisateur.setTelephone(rs.getString("telephone"));
                    utilisateur.setMotDePasseHache(
                            rs.getString("mot_de_passe_hache"));
                    utilisateur.setSel(rs.getString("sel"));

                    return utilisateur;
                }
            }
        }

        return null;
    }
    // Attribuer un rôle à un utilisateur
public void ajouterRole(long utilisateurId, Role role) throws SQLException {

    String sql = """
            INSERT INTO utilisateur_role (utilisateur_id, role)
            VALUES (?, ?)
            """;

    try (Connection connexion = ConnexionBD.ouvrir();
         PreparedStatement ps = connexion.prepareStatement(sql)) {

        ps.setLong(1, utilisateurId);
        ps.setString(2, role.name());

        ps.executeUpdate();
    }
}
}