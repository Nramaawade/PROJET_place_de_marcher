package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Remboursement {

    private long id;
    private long paiementId;
    private String idTransactionRemboursement;
    private BigDecimal montant;
    private String motif;
    private StatutRemboursement statut;
    private LocalDateTime dateDemande;
    private LocalDateTime dateTraitement;

    public Remboursement() {
    }

    public Remboursement(long paiementId, BigDecimal montant, String motif) {
        this.paiementId = paiementId;
        this.montant = montant;
        this.motif = motif;
        this.statut = StatutRemboursement.EN_ATTENTE;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPaiementId() {
        return paiementId;
    }

    public void setPaiementId(long paiementId) {
        this.paiementId = paiementId;
    }

    public String getIdTransactionRemboursement() {
        return idTransactionRemboursement;
    }

    public void setIdTransactionRemboursement(String idTransactionRemboursement) {
        this.idTransactionRemboursement = idTransactionRemboursement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public StatutRemboursement getStatut() {
        return statut;
    }

    public void setStatut(StatutRemboursement statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(LocalDateTime dateDemande) {
        this.dateDemande = dateDemande;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }
}
