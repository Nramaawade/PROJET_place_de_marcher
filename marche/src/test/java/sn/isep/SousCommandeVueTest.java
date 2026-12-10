package sn.isep.marche.modele;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class SousCommandeVueTest {
    private static SousCommandeVue vue(StatutSousCommande s, Long exp, StatutSuivi suivi) {
        return new SousCommandeVue(1, 1, null, "Client", BigDecimal.TEN, s, exp, null, null, suivi);
    }

    @Test
    void rg13_on_ne_commence_que_si_payee() {
        assertTrue(vue(StatutSousCommande.PAYEE, null, null).peutCommencer());
        assertFalse(vue(StatutSousCommande.EN_PREPARATION, null, null).peutCommencer());
        assertFalse(vue(StatutSousCommande.EXPEDIEE, 5L, null).peutCommencer());
    }

    @Test
    void ef25_on_expedie_seulement_en_preparation_et_sans_colis() {
        assertTrue(vue(StatutSousCommande.EN_PREPARATION, null, null).peutExpedier());
        assertFalse(vue(StatutSousCommande.EN_PREPARATION, 5L, StatutSuivi.PREPAREE).peutExpedier());
        assertFalse(vue(StatutSousCommande.PAYEE, null, null).peutExpedier());
    }

    @Test
    void ef26_on_actualise_tant_que_le_suivi_n_est_pas_termine() {
        assertTrue(vue(StatutSousCommande.EN_PREPARATION, 5L, StatutSuivi.PREPAREE).peutActualiser());
        assertTrue(vue(StatutSousCommande.EXPEDIEE, 5L, StatutSuivi.EN_TRANSIT).peutActualiser());
        assertFalse(vue(StatutSousCommande.EXPEDIEE, 5L, StatutSuivi.ECHEC).peutActualiser());
        assertFalse(vue(StatutSousCommande.PAYEE, null, null).peutActualiser());
    }
}
