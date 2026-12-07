package sn.isep.marche.modele;

import java.time.LocalDateTime;

public class MouvementStock {

    private long id;
    private long offreId;
    private String type;
    private int quantite;
    private LocalDateTime dateMouvement;

    public MouvementStock() {
    }

    public MouvementStock(long offreId, String type, int quantite) {
        this.offreId = offreId;
        this.type = type;
        this.quantite = quantite;
        this.dateMouvement = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getOffreId() {
        return offreId;
    }

    public void setOffreId(long offreId) {
        this.offreId = offreId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public LocalDateTime getDateMouvement() {
        return dateMouvement;
    }

    public void setDateMouvement(LocalDateTime dateMouvement) {
        this.dateMouvement = dateMouvement;
    }
}
