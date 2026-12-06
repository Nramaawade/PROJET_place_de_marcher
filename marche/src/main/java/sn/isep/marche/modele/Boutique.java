package sn.isep.marche.modele;

import java.time.LocalDateTime;

public class Boutique {

    private long id;
    private long utilisateurId;
    private String nom;
    private String description;
    private String coordonneesReversement;
    private String statut;
    private double tauxCommission;
    private LocalDateTime dateDemande;

    public Boutique() {
    }

    public Boutique(long utilisateurId, String nom,
                    String description, String coordonneesReversement) {
        this.utilisateurId = utilisateurId;
        this.nom = nom;
        this.description = description;
        this.coordonneesReversement = coordonneesReversement;
        this.statut = "EN_ATTENTE";
        this.tauxCommission = 10.0;
        this.dateDemande = LocalDateTime.now();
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoordonneesReversement() {
        return coordonneesReversement;
    }

    public void setCoordonneesReversement(String coordonneesReversement) {
        this.coordonneesReversement = coordonneesReversement;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public double getTauxCommission() {
        return tauxCommission;
    }

    public void setTauxCommission(double tauxCommission) {
        this.tauxCommission = tauxCommission;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(LocalDateTime dateDemande) {
        this.dateDemande = dateDemande;
    }
}
