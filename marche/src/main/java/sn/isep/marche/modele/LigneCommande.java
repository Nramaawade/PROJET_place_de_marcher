package sn.isep.marche.modele;

import java.math.BigDecimal;

public class LigneCommande {

    private long id;
    private long sousCommandeId;
    private long offreId;
    private int quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal tauxCommission;

    public LigneCommande() {
    }

    public LigneCommande(long sousCommandeId, long offreId,
                         int quantite, BigDecimal prixUnitaire,
                         BigDecimal tauxCommission) {
        this.sousCommandeId = sousCommandeId;
        this.offreId = offreId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.tauxCommission = tauxCommission;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSousCommandeId() {
        return sousCommandeId;
    }

    public void setSousCommandeId(long sousCommandeId) {
        this.sousCommandeId = sousCommandeId;
    }

    public long getOffreId() {
        return offreId;
    }

    public void setOffreId(long offreId) {
        this.offreId = offreId;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public BigDecimal getTauxCommission() {
        return tauxCommission;
    }

    public void setTauxCommission(BigDecimal tauxCommission) {
        this.tauxCommission = tauxCommission;
    }

    public BigDecimal calculerSousTotal() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }
}