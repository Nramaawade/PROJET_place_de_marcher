package sn.isep.marche.service;

import sn.isep.marche.dao.BoutiqueDAO;
import sn.isep.marche.dao.UtilisateurDAO;
import sn.isep.marche.modele.Boutique;
import sn.isep.marche.modele.Role;

import java.sql.SQLException;

public class BoutiqueService {

    private final BoutiqueDAO boutiqueDAO;
    private final UtilisateurDAO utilisateurDAO;

    public BoutiqueService() {
        this.boutiqueDAO = new BoutiqueDAO();
        this.utilisateurDAO = new UtilisateurDAO();
    }

    // Demander la création d'une boutique
    public long creerBoutique(Boutique boutique) throws SQLException {

        if (boutique == null) {
            throw new IllegalArgumentException("La boutique est obligatoire.");
        }

        if (boutique.getUtilisateurId() <= 0) {
            throw new IllegalArgumentException("Utilisateur invalide.");
        }

        if (boutique.getNom() == null || boutique.getNom().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de la boutique est obligatoire.");
        }

        if (boutique.getNom().length() > 150) {
            throw new IllegalArgumentException("Le nom est trop long.");
        }

        if (boutiqueDAO.trouverParUtilisateur(
                boutique.getUtilisateurId()) != null) {
            throw new IllegalArgumentException(
                    "Cet utilisateur possède déjà une boutique.");
        }

        boutique.setStatut("EN_ATTENTE");

        long id = boutiqueDAO.ajouter(boutique);

        utilisateurDAO.ajouterRole(
                boutique.getUtilisateurId(),
                Role.VENDEUR
        );

        return id;
    }

    // Consulter la boutique d'un utilisateur
    public Boutique consulterBoutique(long utilisateurId)
            throws SQLException {

        if (utilisateurId <= 0) {
            throw new IllegalArgumentException("Utilisateur invalide.");
        }

        return boutiqueDAO.trouverParUtilisateur(utilisateurId);
    }
}