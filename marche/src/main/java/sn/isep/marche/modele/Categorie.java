package sn.isep.marche.modele;

import java.math.BigDecimal;

/**
 * Une catégorie de l'arbre du catalogue (EF-05).
 * parentId vaut null pour une catégorie racine.
 * tauxCommission vaut null si la catégorie n'a pas de taux propre (RG-08).
 */
public record Categorie(long id, Long parentId, String nom, BigDecimal tauxCommission) {
    public boolean estRacine() {
        return parentId == null;
    }
}