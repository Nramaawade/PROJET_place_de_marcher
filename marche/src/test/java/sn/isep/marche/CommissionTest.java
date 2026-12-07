package sn.isep.marche;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.LigneVente;
import sn.isep.marche.modele.ReleveVendeur;
import sn.isep.marche.service.CommissionService;
import sn.isep.marche.service.MetierException;

class CommissionTest {
    private static BigDecimal bd(String s) {
        return new BigDecimal(s);
    }

    private final List<Categorie> arbre = List.of(
            new Categorie(1, null, "Mode", bd("0.0600")),
            new Categorie(2, 1L, "Sacs", null),
            new Categorie(3, 2L, "Sacs à dos", null),
            new Categorie(4, null, "Maison", null));

    @Test
    void rg08_tauxDuVendeurPasseEnPremier() {
        assertEquals(bd("0.0800"), CommissionService.tauxApplicable(bd("0.0800"), bd("0.0500")));
    }

    @Test
    void rg08_sinonTauxDeLaCategorie() {
        assertEquals(bd("0.0500"), CommissionService.tauxApplicable(null, bd("0.0500")));
    }

    @Test
    void rg08_sinonTauxParDefautDixPourCent() {
        assertEquals(bd("0.1000"), CommissionService.tauxApplicable(null, null));
    }

    @Test
    void rg08_unTauxDeZeroDuVendeurEstUnVraiTaux() {
        assertEquals(0, CommissionService.tauxApplicable(BigDecimal.ZERO, bd("0.05")).signum());
    }

    @Test
    void rg08_laCategorieHeriteDuTauxDeSonParent() {
        assertEquals(bd("0.0600"), CommissionService.tauxDeLaCategorie(arbre, 3));
        assertNull(CommissionService.tauxDeLaCategorie(arbre, 4));
    }

    @Test
    void rg09_commissionEtNetSurUneLigne() {
        LigneVente l = new LigneVente(bd("15000.00"), 2, bd("0.1000"));
        assertEquals(bd("30000.00"), l.sousTotal());
        assertEquals(bd("3000.00"), l.commission());
        assertEquals(bd("27000.00"), l.netVendeur());
    }

    @Test
    void rg09_arrondiADeuxDecimalesSansErreurDeDouble() {
        // 1999.99 x 3 x 7,5 % = 449,99775 -> 450,00
        LigneVente l = new LigneVente(bd("1999.99"), 3, bd("0.0750"));
        assertEquals(bd("450.00"), l.commission());
        assertEquals(l.sousTotal(), l.commission().add(l.netVendeur()));
    }

    @Test
    void ef23_releveAdditionneLesLignes() {
        LocalDate d = LocalDate.of(2026, 12, 1);
        LocalDate f = LocalDate.of(2026, 12, 31);
        ReleveVendeur r = CommissionService.agreger(d, f, List.of(
                new LigneVente(bd("15000.00"), 2, bd("0.1000")),
                new LigneVente(bd("12000.00"), 1, bd("0.1000"))));
        assertEquals(bd("42000.00"), r.chiffreAffaires());
        assertEquals(bd("4200.00"), r.commissions());
        assertEquals(bd("37800.00"), r.netAReverser());
        assertEquals(2, r.nbLignes());
    }

    @Test
    void ef23_releveVideSiAucuneVente() {
        ReleveVendeur r = CommissionService.agreger(LocalDate.now(), LocalDate.now(), List.of());
        assertEquals(bd("0.00"), r.netAReverser());
        assertEquals(0, r.nbLignes());
    }

    @Test
    void ef23_periodeIncoherenteRefusee() {
        assertThrows(MetierException.class,
                () -> CommissionService.validerPeriode(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)));
        assertThrows(MetierException.class, () -> CommissionService.validerPeriode(null, LocalDate.now()));
        assertDoesNotThrow(() -> CommissionService.validerPeriode(LocalDate.now(), LocalDate.now()));
    }
}
