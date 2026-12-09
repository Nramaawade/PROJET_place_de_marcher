package sn.isep.marche.modele;

public class SousCommande {

    private long id;
    private long commandeId;
    private long boutiqueId;
    private StatutSousCommande statut;

    public SousCommande() {
    }

    public SousCommande(long commandeId, long boutiqueId) {
        this.commandeId = commandeId;
        this.boutiqueId = boutiqueId;
        this.statut = StatutSousCommande.EN_ATTENTE;
    }

    public SousCommande(long id, long commandeId,
                        long boutiqueId, StatutSousCommande statut) {
        this.id = id;
        this.commandeId = commandeId;
        this.boutiqueId = boutiqueId;
        this.statut = statut;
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

    public long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public StatutSousCommande getStatut() {
        return statut;
    }

    public void setStatut(StatutSousCommande statut) {
        this.statut = statut;
    }
}