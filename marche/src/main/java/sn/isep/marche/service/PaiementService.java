package sn.isep.marche.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marche.dao.PaiementDAO;
import sn.isep.marche.modele.Paiement;
import sn.isep.marche.modele.StatutPaiement;

public class PaiementService {

    private final PaiementDAO paiementDAO;

    public PaiementService() {
        this.paiementDAO = new PaiementDAO();
    }

    /**
     * Enregistre un paiement en attente de confirmation.
     */
    public long initierPaiement(Paiement paiement) throws SQLException {

        if (paiement == null) {
            throw new IllegalArgumentException("Le paiement est obligatoire.");
        }

        if (paiement.getCommandeId() <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de commande invalide."
            );
        }

        if (paiement.getIdTransaction() == null
                || paiement.getIdTransaction().isBlank()) {
            throw new IllegalArgumentException(
                "L'identifiant de transaction est obligatoire."
            );
        }

        BigDecimal montant = paiement.getMontant();

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Le montant doit être supérieur à zéro."
            );
        }

        paiement.setStatut(StatutPaiement.EN_COURS);

        return paiementDAO.enregistrer(paiement);
    }

    /**
     * Consulte un paiement par son identifiant.
     */
    public Optional<Paiement> consulterPaiement(long paiementId)
            throws SQLException {

        if (paiementId <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de paiement invalide."
            );
        }

        return paiementDAO.trouverParId(paiementId);
    }

    /**
     * Recherche un paiement par son identifiant de transaction.
     */
    public Optional<Paiement> rechercherParTransaction(String idTransaction)
            throws SQLException {

        if (idTransaction == null || idTransaction.isBlank()) {
            throw new IllegalArgumentException(
                "Identifiant de transaction obligatoire."
            );
        }

        return paiementDAO.trouverParTransaction(idTransaction);
    }

    /**
     * Liste les paiements d'une commande.
     */
    public List<Paiement> listerPaiements(long commandeId)
            throws SQLException {

        if (commandeId <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de commande invalide."
            );
        }

        return paiementDAO.listerParCommande(commandeId);
    }

    /**
     * Confirme le paiement et met automatiquement
     * la commande et ses sous-commandes à PAYEE.
     */
    public void confirmerPaiement(long paiementId) throws SQLException {

        if (paiementId <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de paiement invalide."
            );
        }

        paiementDAO.confirmerPaiementEtCommande(paiementId);
    }

    /**
     * Signale l'échec d'un paiement.
     */
    public void marquerPaiementEchoue(long paiementId) throws SQLException {

        Paiement paiement = obtenirPaiement(paiementId);

        if (paiement.getStatut() == StatutPaiement.ECHOUE) {
            return;
        }

        if (paiement.getStatut() != StatutPaiement.EN_COURS) {
            throw new IllegalStateException(
                "Seul un paiement en cours peut être marqué comme échoué."
            );
        }

        paiementDAO.modifierStatut(
            paiementId,
            StatutPaiement.ECHOUE
        );
    }

    /**
     * Récupère un paiement ou signale son absence.
     */
    private Paiement obtenirPaiement(long paiementId) throws SQLException {

        if (paiementId <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de paiement invalide."
            );
        }

        return paiementDAO.trouverParId(paiementId)
            .orElseThrow(() ->
                new IllegalArgumentException("Paiement introuvable.")
            );
    }
}