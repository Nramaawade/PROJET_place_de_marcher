package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Une ligne vendue, avec le prix et le taux figés à la commande (RG-05).
 * Calculs de la RG-09 : commission = prix unitaire x quantité x taux ;
 * net vendeur = sous-total - commission. Tout est en BigDecimal, arrondi à 2 décimales.
 */
public record LigneVente(BigDecimal prixUnitaire, int quantite, BigDecimal tauxCommission) {

    public BigDecimal sousTotal() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal commission() {
        return sousTotal().multiply(tauxCommission).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal netVendeur() {
        return sousTotal().subtract(commission());
    }
}

