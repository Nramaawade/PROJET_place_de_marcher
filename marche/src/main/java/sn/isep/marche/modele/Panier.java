package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Panier {

    private long id;
    private long utilisateurId;
    private List<LignePanier> lignes;

    public Panier() {
        this.lignes = new ArrayList<>();
    }

    public Panier(long utilisateurId) {
        this.utilisateurId = utilisateurId;
        this.lignes = new ArrayList<>();
    }

    public Panier(long id, long utilisateurId) {
        this.id = id;
        this.utilisateurId = utilisateurId;
        this.lignes = new ArrayList<>();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public List<LignePanier> getLignes() {
        return lignes;
    }

    public void setLignes(List<LignePanier> lignes) {
        this.lignes = lignes;
    }

    public BigDecimal calculerTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (LignePanier ligne : lignes) {
            total = total.add(ligne.calculerSousTotal());
        }

        return total;
    }
}
