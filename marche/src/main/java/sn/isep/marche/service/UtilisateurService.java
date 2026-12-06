package sn.isep.marche.service;

import sn.isep.marche.modele.Role;
import sn.isep.marche.dao.UtilisateurDAO;
import sn.isep.marche.modele.Utilisateur;
import sn.isep.marche.util.MotDePasse;

import java.sql.SQLException;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO;

    public UtilisateurService() {
        this.utilisateurDAO = new UtilisateurDAO();
    }

    public long inscrire(String nom, String email, String telephone,
                         String motDePasse) throws SQLException {

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire.");
        }

        if (motDePasse == null || motDePasse.length() < 8) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères.");
        }

        if (utilisateurDAO.trouverParEmail(email) != null) {
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }

        String sel = MotDePasse.nouveauSel();
        String motDePasseHache = MotDePasse.hacher(motDePasse, sel);

        Utilisateur utilisateur = new Utilisateur(
                nom, email, telephone, motDePasseHache, sel
        );

        long id = utilisateurDAO.ajouter(utilisateur);
        utilisateurDAO.ajouterRole(id, Role.CLIENT);

return id;
    }
    
   

    public Utilisateur seConnecter(String email, String motDePasse)
        throws SQLException {

    if (email == null || email.isBlank()
            || motDePasse == null || motDePasse.isBlank()) {
        throw new IllegalArgumentException(
                "L'email et le mot de passe sont obligatoires.");
    }

    Utilisateur utilisateur = utilisateurDAO.trouverParEmail(email);

    if (utilisateur == null) {
        throw new IllegalArgumentException(
                "Email ou mot de passe incorrect.");
    }

    boolean valide = MotDePasse.verifier(
            motDePasse,
            utilisateur.getSel(),
            utilisateur.getMotDePasseHache()
    );

    if (!valide) {
        throw new IllegalArgumentException(
                "Email ou mot de passe incorrect.");
    }

    return utilisateur;
}
}