package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Paiement {

    private long id;
    private long commandeId;
    private String idTransaction;
    private BigDecimal montant;
    private StatutPaiement statut;
    private LocalDateTime datePaiement;

    public Paiement() {
    }

    public Paiement(long commandeId, String idTransaction,
                    BigDecimal montant, StatutPaiement statut) {
        this.commandeId = commandeId;
        this.idTransaction = idTransaction;
        this.montant = montant;
        this.statut = statut;
    }

    public Paiement(long id, long commandeId, String idTransaction,
                    BigDecimal montant, StatutPaiement statut,
                    LocalDateTime datePaiement) {
        this.id = id;
        this.commandeId = commandeId;
        this.idTransaction = idTransaction;
        this.montant = montant;
        this.statut = statut;
        this.datePaiement = datePaiement;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(long commandeId) {
        this.commandeId = commandeId;
    }

    public String getIdTransaction() {
        return idTransaction;
    }

    public void setIdTransaction(String idTransaction) {
        this.idTransaction = idTransaction;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public StatutPaiement getStatut() {
        return statut;
    }

    public void setStatut(StatutPaiement statut) {
        this.statut = statut;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }
}
