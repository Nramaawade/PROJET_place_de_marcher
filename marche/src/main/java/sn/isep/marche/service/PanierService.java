package sn.isep.marche.service;

import java.sql.SQLException;
import sn.isep.marche.dao.PanierDAO;
import sn.isep.marche.modele.Panier;

public class PanierService {

    private final PanierDAO panierDAO;

    public PanierService() {
        this.panierDAO = new PanierDAO();
    }

    public void ajouterOffre(long utilisateurId, long offreId, int quantite)
            throws SQLException {

        verifierUtilisateur(utilisateurId);

        if (offreId <= 0) {
            throw new IllegalArgumentException("Identifiant de l'offre invalide.");
        }

        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        panierDAO.ajouterOffre(utilisateurId, offreId, quantite);
    }

    public void modifierQuantite(long utilisateurId, long offreId, int quantite)
            throws SQLException {

        verifierUtilisateur(utilisateurId);

        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        panierDAO.modifierQuantite(utilisateurId, offreId, quantite);
    }

    public void supprimerOffre(long utilisateurId, long offreId)
            throws SQLException {

        verifierUtilisateur(utilisateurId);
        panierDAO.supprimerOffre(utilisateurId, offreId);
    }

    public void viderPanier(long utilisateurId) throws SQLException {

        verifierUtilisateur(utilisateurId);
        panierDAO.vider(utilisateurId);
    }

    public Panier consulterPanier(long utilisateurId) throws SQLException {

        verifierUtilisateur(utilisateurId);
        return panierDAO.consulter(utilisateurId);
    }

    private void verifierUtilisateur(long utilisateurId) {

        if (utilisateurId <= 0) {
            throw new IllegalArgumentException("Identifiant utilisateur invalide.");
        }
    }
}
