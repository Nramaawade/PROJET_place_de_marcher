package sn.isep.marche;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import sn.isep.marche.modele.Categorie;
import sn.isep.marche.service.CatalogueService;
import sn.isep.marche.service.MetierException;

class CatalogueServiceTest {
    private final List<Categorie> arbre = List.of(
            new Categorie(1, null, "Mode", null),
            new Categorie(2, 1L, "Sacs", null),
            new Categorie(3, 2L, "Sacs à dos", null));

    @Test
    void ef05_nomObligatoire() {
        assertThrows(MetierException.class, () -> CatalogueService.validerNom("  ", "Le nom"));
        assertDoesNotThrow(() -> CatalogueService.validerNom("Sacs", "Le nom"));
    }

    @Test
    void ef05_tauxEntreZeroEtUn() {
        assertThrows(MetierException.class, () -> CatalogueService.validerTaux(new BigDecimal("1.5")));
        assertThrows(MetierException.class, () -> CatalogueService.validerTaux(new BigDecimal("-0.1")));
        assertDoesNotThrow(() -> CatalogueService.validerTaux(new BigDecimal("0.10")));
        assertDoesNotThrow(() -> CatalogueService.validerTaux(null));
    }

    @Test
    void ef05_uneCategorieNePeutPasEtreSaPropreParente() {
        assertTrue(CatalogueService.creeUnCycle(arbre, 1, 1L));
    }

    @Test
    void ef05_pasDeBoucleParUneSousCategorie() {
        assertTrue(CatalogueService.creeUnCycle(arbre, 1, 3L));
        assertFalse(CatalogueService.creeUnCycle(arbre, 3, 1L));
        assertFalse(CatalogueService.creeUnCycle(arbre, 2, null));
    }

    @Test
    void ef12_taillePageLimiteACinquante() {
        assertEquals(50, CatalogueService.limiter(500));
        assertEquals(1, CatalogueService.limiter(0));
        assertEquals(20, CatalogueService.limiter(20));
    }
}

