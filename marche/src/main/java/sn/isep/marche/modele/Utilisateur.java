package sn.isep.marche.modele;

public class Utilisateur {

    private long id;
    private String nom;
    private String email;
    private String telephone;
    private String motDePasseHache;
    private String sel;

    public Utilisateur() {
    }

    public Utilisateur(String nom, String email, String telephone,
                       String motDePasseHache, String sel) {
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.motDePasseHache = motDePasseHache;
        this.sel = sel;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMotDePasseHache() {
        return motDePasseHache;
    }

    public void setMotDePasseHache(String motDePasseHache) {
        this.motDePasseHache = motDePasseHache;
    }

    public String getSel() {
        return sel;
    }

    public void setSel(String sel) {
        this.sel = sel;
    }
}