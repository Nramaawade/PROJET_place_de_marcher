package sn.isep.marche.modele;

import java.math.BigDecimal;

/** Ce que l'administrateur doit voir en ouvrant l'application (EF-31). */
public record TableauBordAdmin(int boutiquesAValider, int boutiquesActives, BigDecimal ventesDuMois,
                               BigDecimal commissionsDuMois) { }
