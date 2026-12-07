package sn.isep.marche.modele;

import java.math.BigDecimal;

/** Une ligne de résultat : le produit, son meilleur prix et le nombre d'offres correspondantes. */
public record ResumeProduit(long produitId, String nom, String marque, BigDecimal prixMin,
                            int nbOffres, Double noteMoyenne) { }
