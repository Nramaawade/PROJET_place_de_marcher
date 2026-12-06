package sn.isep.marche.service;

import sn.isep.marche.dao.AdresseDAO;
import sn.isep.marche.modele.Adresse;

import java.sql.SQLException;
import java.util.List;

public class AdresseService {

    private final AdresseDAO adresseDAO;

    public AdresseService() {
        this.adresseDAO = new AdresseDAO();
    }

    // Ajouter une adresse
    public long ajouterAdresse(Adresse adresse) throws SQLException {

        if (adresse == null) {
            throw new IllegalArgumentException("L'adresse est obligatoire.");
        }

        if (adresse.getRue() == null || adresse.getRue().isBlank()) {
            throw new IllegalArgumentException("La rue est obligatoire.");
        }

        if (adresse.getVille() == null || adresse.getVille().isBlank()) {
            throw new IllegalArgumentException("La ville est obligatoire.");
        }

        if (adresse.getUtilisateurId() <= 0) {
            throw new IllegalArgumentException("Utilisateur invalide.");
        }

        return adresseDAO.ajouter(adresse);
    }

    // Lister les adresses d'un utilisateur
    public List<Adresse> listerAdresses(long utilisateurId)
            throws SQLException {

        if (utilisateurId <= 0) {
            throw new IllegalArgumentException("Utilisateur invalide.");
        }

        return adresseDAO.listerParUtilisateur(utilisateurId);
    }

    // Modifier une adresse
    public boolean modifierAdresse(Adresse adresse)
            throws SQLException {

        if (adresse == null) {
            throw new IllegalArgumentException("L'adresse est obligatoire.");
        }

        if (adresse.getId() <= 0 || adresse.getUtilisateurId() <= 0) {
            throw new IllegalArgumentException("Identifiants invalides.");
        }

        if (adresse.getRue() == null || adresse.getRue().isBlank()
                || adresse.getVille() == null || adresse.getVille().isBlank()) {
            throw new IllegalArgumentException(
                    "La rue et la ville sont obligatoires.");
        }

        return adresseDAO.modifier(adresse);
    }

    // Supprimer une adresse
    public boolean supprimerAdresse(long adresseId, long utilisateurId)
            throws SQLException {

        if (adresseId <= 0 || utilisateurId <= 0) {
            throw new IllegalArgumentException("Identifiants invalides.");
        }

        return adresseDAO.supprimer(adresseId, utilisateurId);
    }
}