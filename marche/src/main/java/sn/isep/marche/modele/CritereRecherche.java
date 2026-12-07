package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Ce que l'utilisateur demande : texte, filtres, tri et page (EF-09, EF-10, EF-12). */
public class CritereRecherche {
    private String texte;
    private Long categorieId;
    private BigDecimal prixMin;
    private BigDecimal prixMax;
    private Long boutiqueId;
    private String marque;
    private final Map<String, String> attributs = new LinkedHashMap<>();
    private boolean disponibleSeulement;
    private Integer noteMin;
    private Tri tri = Tri.PERTINENCE;
    private int page = 0;
    private int taille = 20;

    public String texte() { return texte; }
    public CritereRecherche texte(String v) { this.texte = v; return this; }
    public Long categorieId() { return categorieId; }
    public CritereRecherche categorieId(Long v) { this.categorieId = v; return this; }
    public BigDecimal prixMin() { return prixMin; }
    public CritereRecherche prixMin(BigDecimal v) { this.prixMin = v; return this; }
    public BigDecimal prixMax() { return prixMax; }
    public CritereRecherche prixMax(BigDecimal v) { this.prixMax = v; return this; }
    public Long boutiqueId() { return boutiqueId; }
    public CritereRecherche boutiqueId(Long v) { this.boutiqueId = v; return this; }
    public String marque() { return marque; }
    public CritereRecherche marque(String v) { this.marque = v; return this; }
    public Map<String, String> attributs() { return attributs; }
    public CritereRecherche attribut(String nom, String valeur) { attributs.put(nom, valeur); return this; }
    public boolean disponibleSeulement() { return disponibleSeulement; }
    public CritereRecherche disponibleSeulement(boolean v) { this.disponibleSeulement = v; return this; }
    public Integer noteMin() { return noteMin; }
    public CritereRecherche noteMin(Integer v) { this.noteMin = v; return this; }
    public Tri tri() { return tri; }
    public CritereRecherche tri(Tri v) { this.tri = v; return this; }
    public int page() { return page; }
    public CritereRecherche page(int v) { this.page = v; return this; }
    public int taille() { return taille; }
    public CritereRecherche taille(int v) { this.taille = v; return this; }
}
