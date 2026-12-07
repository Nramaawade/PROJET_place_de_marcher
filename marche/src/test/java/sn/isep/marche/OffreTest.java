package sn.isep.marche;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import sn.isep.marche.modele.EtatOffre;
import sn.isep.marche.modele.Offre;
import sn.isep.marche.service.MetierException;
import sn.isep.marche.service.OffreService;

class OffreTest {
    private Offre offre(int physique, int reserve) {
        return new Offre(1, 1, 1, new BigDecimal("8000.00"), EtatOffre.NEUF, physique, reserve, 2, true, 0);
    }

    @Test
    void rg01_boutiqueNonValideeRefusee() {
        assertThrows(MetierException.class, () -> OffreService.verifierBoutiqueValidee("EN_ATTENTE"));
        assertThrows(MetierException.class, () -> OffreService.verifierBoutiqueValidee("SUSPENDUE"));
        assertDoesNotThrow(() -> OffreService.verifierBoutiqueValidee("VALIDEE"));
    }

    @Test
    void rg03_stockDisponibleEgalPhysiqueMoinsReserve() {
        assertEquals(7, offre(10, 3).stockDisponible());
    }

    @Test
    void rg03_stockNeJamaisNegatif() {
        assertThrows(IllegalArgumentException.class, () -> offre(2, 5));
        assertThrows(IllegalArgumentException.class, () -> offre(2, -1));
    }

    @Test
    void ef07_prixEtStockValides() {
        assertThrows(MetierException.class, () -> OffreService.validerOffre(BigDecimal.ZERO, 1, 0));
        assertThrows(MetierException.class, () -> OffreService.validerOffre(new BigDecimal("10.123"), 1, 0));
        assertThrows(MetierException.class, () -> OffreService.validerOffre(new BigDecimal("10"), -1, 0));
        assertDoesNotThrow(() -> OffreService.validerOffre(new BigDecimal("8000.00"), 5, 2));
    }

    @Test
    void ef15_alerteSousLeSeuil() {
        assertTrue(offre(4, 2).sousLeSeuil());
        assertFalse(offre(10, 0).sousLeSeuil());
    }
}
