package sn.isep.marche.modele;

import java.time.LocalDateTime;

public class Commande {

    private long id;
    private long utilisateurId;
    private LocalDateTime dateCreation;
    private StatutCommande statut;
    private String adresseLivraison;

    public Commande() {
    }

    public Commande(long utilisateurId, String adresseLivraison) {
        this.utilisateurId = utilisateurId;
        this.adresseLivraison = adresseLivraison;
        this.statut = StatutCommande.EN_ATTENTE;
    }

    public Commande(long id, long utilisateurId,
                    LocalDateTime dateCreation,
                    StatutCommande statut,
                    String adresseLivraison) {

        this.id = id;
        this.utilisateurId = utilisateurId;
        this.dateCreation = dateCreation;
        this.statut = statut;
        this.adresseLivraison = adresseLivraison;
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

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }

    public String getAdresseLivraison() {
        return adresseLivraison;
    }

    public void setAdresseLivraison(String adresseLivraison) {
        this.adresseLivraison = adresseLivraison;
    }
}
