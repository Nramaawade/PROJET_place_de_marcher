package sn.isep.marche.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marche.dao.PaiementDAO;
import sn.isep.marche.dao.RemboursementDAO;
import sn.isep.marche.modele.Paiement;
import sn.isep.marche.modele.Remboursement;
import sn.isep.marche.modele.StatutPaiement;
import sn.isep.marche.modele.StatutRemboursement;

public class RemboursementService {

    private final PaiementDAO paiementDAO;
    private final RemboursementDAO remboursementDAO;

    public RemboursementService() {
        this.paiementDAO = new PaiementDAO();
        this.remboursementDAO = new RemboursementDAO();
    }

    /**
     * Demande un remboursement intégral ou partiel.
     */
    public long demanderRemboursement(
            long paiementId,
            BigDecimal montant,
            String motif) throws SQLException {

        if (paiementId <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de paiement invalide."
            );
        }

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Le montant doit être supérieur à zéro."
            );
        }

        Paiement paiement = paiementDAO.trouverParId(paiementId)
            .orElseThrow(() ->
                new IllegalArgumentException("Paiement introuvable.")
            );

        if (paiement.getStatut() != StatutPaiement.REUSSI) {
            throw new IllegalStateException(
                "Seul un paiement réussi peut être remboursé."
            );
        }

        // Calcul du montant déjà remboursé avec succès.
        List<Remboursement> remboursements =
                remboursementDAO.listerParPaiement(paiementId);

        BigDecimal montantDejaRembourse = BigDecimal.ZERO;

        for (Remboursement remboursement : remboursements) {
           if (remboursement.getStatut() == StatutRemboursement.REUSSI
        || remboursement.getStatut() == StatutRemboursement.EN_ATTENTE) {

    montantDejaRembourse =
        montantDejaRembourse.add(remboursement.getMontant());
}
        }

        BigDecimal montantRestant =
                paiement.getMontant().subtract(montantDejaRembourse);

        if (montant.compareTo(montantRestant) > 0) {
            throw new IllegalArgumentException(
                "Le montant demandé dépasse le montant restant à rembourser."
            );
        }

        Remboursement remboursement =
                new Remboursement(paiementId, montant, motif);

        remboursement.setStatut(StatutRemboursement.EN_ATTENTE);

        return remboursementDAO.enregistrer(remboursement);
    }

    /**
     * Consulte un remboursement par son identifiant.
     */
    public Optional<Remboursement> consulterRemboursement(long id)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de remboursement invalide."
            );
        }

        return remboursementDAO.trouverParId(id);
    }

    /**
     * Liste les remboursements d'un paiement.
     */
    public List<Remboursement> listerRemboursements(long paiementId)
            throws SQLException {

        if (paiementId <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de paiement invalide."
            );
        }

        return remboursementDAO.listerParPaiement(paiementId);
    }

    /**
     * Confirme le traitement réussi d'un remboursement.
     */
    public void confirmerRemboursement(
            long remboursementId,
            String idTransaction) throws SQLException {

        Remboursement remboursement = obtenirRemboursement(remboursementId);

        if (remboursement.getStatut() == StatutRemboursement.REUSSI) {
            return;
        }

        if (remboursement.getStatut() != StatutRemboursement.EN_ATTENTE) {
            throw new IllegalStateException(
                "Seul un remboursement en attente peut être confirmé."
            );
        }

        if (idTransaction == null || idTransaction.isBlank()) {
            throw new IllegalArgumentException(
                "La référence de transaction est obligatoire."
            );
        }

        remboursementDAO.modifierStatut(
            remboursementId,
            StatutRemboursement.REUSSI,
            idTransaction
        );
    }

    /**
     * Signale l'échec d'un remboursement.
     */
    public void marquerRemboursementEchoue(long remboursementId)
            throws SQLException {

        Remboursement remboursement = obtenirRemboursement(remboursementId);

        if (remboursement.getStatut() == StatutRemboursement.ECHOUE) {
            return;
        }

        if (remboursement.getStatut() != StatutRemboursement.EN_ATTENTE) {
            throw new IllegalStateException(
                "Seul un remboursement en attente peut échouer."
            );
        }

        remboursementDAO.modifierStatut(
            remboursementId,
            StatutRemboursement.ECHOUE,
            null
        );
    }

    /**
     * Récupère un remboursement ou signale son absence.
     */
    private Remboursement obtenirRemboursement(long id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "Identifiant de remboursement invalide."
            );
        }

        return remboursementDAO.trouverParId(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Remboursement introuvable.")
            );
    }
}

