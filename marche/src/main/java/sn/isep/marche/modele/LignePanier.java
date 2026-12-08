package sn.isep.marche.modele;

import java.math.BigDecimal;

public class LignePanier {

    private long panierId;
    private Offre offre;
    private int quantite;

    public LignePanier() {
    }

    public LignePanier(long panierId, Offre offre, int quantite) {
        this.panierId = panierId;
        this.offre = offre;
        this.quantite = quantite;
    }

    public long getPanierId() {
        return panierId;
    }

    public void setPanierId(long panierId) {
        this.panierId = panierId;
    }

    public Offre getOffre() {
        return offre;
    }

    public void setOffre(Offre offre) {
        this.offre = offre;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal calculerSousTotal() {

        if (offre == null) {
            return BigDecimal.ZERO;
        }

        return offre.prix().multiply(BigDecimal.valueOf(quantite));
    }
}
