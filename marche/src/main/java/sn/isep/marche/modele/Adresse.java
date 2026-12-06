package sn.isep.marche.modele;

public class Adresse {

    private long id;
    private long utilisateurId;
    private String rue;
    private String ville;
    private boolean parDefaut;

    public Adresse() {
    }

    public Adresse(long utilisateurId, String rue, String ville, boolean parDefaut) {
        this.utilisateurId = utilisateurId;
        this.rue = rue;
        this.ville = ville;
        this.parDefaut = parDefaut;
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

    public String getRue() {
        return rue;
    }

    public void setRue(String rue) {
        this.rue = rue;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public boolean isParDefaut() {
        return parDefaut;
    }

    public void setParDefaut(boolean parDefaut) {
        this.parDefaut = parDefaut;
    }
}
