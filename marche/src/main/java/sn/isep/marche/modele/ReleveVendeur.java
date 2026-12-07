package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Relevé d'une période : chiffre d'affaires brut, commissions, net à reverser (EF-23). */
public record ReleveVendeur(LocalDate debut, LocalDate fin, BigDecimal chiffreAffaires,
                            BigDecimal commissions, BigDecimal netAReverser, int nbLignes) { }
