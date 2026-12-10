package sn.isep.marche.modele;

import java.math.BigDecimal;

/** Ce que le vendeur doit voir en ouvrant l'application (EF-31). */
public record TableauBordVendeur(int sousCommandesATraiter, int offresSousLeSeuil, BigDecimal chiffreAffairesDuMois,
                                 BigDecimal netDuMois) { }
