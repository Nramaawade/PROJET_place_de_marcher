package sn.isep.marche.modele;

import java.math.BigDecimal;

/**
 * Une offre : un vendeur propose un produit avec son prix, son état et son stock (EF-07).
 * Stock disponible = stock physique - stock réservé (RG-03).
 */
public record Offre(long id, long boutiqueId, long produitId, BigDecimal prix, EtatOffre etat,
                    int stockPhysique, int stockReserve, int seuilAlerte, boolean active, int version) {

    public Offre {
        if (stockReserve < 0 || stockPhysique < stockReserve) {
            throw new IllegalArgumentException("Le stock disponible ne peut pas être négatif (RG-03).");
        }
    }

    public int stockDisponible() {
        return stockPhysique - stockReserve;
    }

    public boolean sousLeSeuil() {
        return stockDisponible() <= seuilAlerte;
    }
}

