package sn.isep.marche.service;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class SaisieDateTest {
    @Test
    void ef23_date_valide() throws Exception {
        assertEquals(LocalDate.of(2026, 12, 1), SaisieDate.parser("01/12/2026", "Début"));
        assertEquals(LocalDate.of(2026, 12, 31), SaisieDate.parser(" 31/12/2026 ", "Fin"));
    }

    @Test
    void ef23_dates_invalides_refusees() {
        assertThrows(MetierException.class, () -> SaisieDate.parser("", "Début"));
        assertThrows(MetierException.class, () -> SaisieDate.parser("31/02/2026", "Début"));
        assertThrows(MetierException.class, () -> SaisieDate.parser("2026-12-01", "Début"));
        assertThrows(MetierException.class, () -> SaisieDate.parser("abc", "Début"));
    }

    @Test
    void ef23_mois_courant() {
        LocalDate d = LocalDate.of(2026, 2, 10);
        assertEquals(LocalDate.of(2026, 2, 1), SaisieDate.debutDuMois(d));
        assertEquals(LocalDate.of(2026, 2, 28), SaisieDate.finDuMois(d));
        assertEquals("01/02/2026", SaisieDate.formater(SaisieDate.debutDuMois(d)));
    }
}
