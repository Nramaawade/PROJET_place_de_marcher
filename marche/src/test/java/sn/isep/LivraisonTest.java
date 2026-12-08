package sn.isep.marche.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import sn.isep.marche.modele.StatutSousCommande;
import static sn.isep.marche.modele.StatutSousCommande.EN_ATTENTE;
import static sn.isep.marche.modele.StatutSousCommande.EN_PREPARATION;
import static sn.isep.marche.modele.StatutSousCommande.EXPEDIEE;
import static sn.isep.marche.modele.StatutSousCommande.LIVREE;
import static sn.isep.marche.modele.StatutSousCommande.PAYEE;
import sn.isep.marche.modele.StatutSuivi;

class LivraisonTest {

    @Test
    void rg13_la_chaine_normale_est_acceptee() throws Exception {
        LivraisonService.verifierTransition(EN_ATTENTE, PAYEE);
        LivraisonService.verifierTransition(PAYEE, EN_PREPARATION);
        LivraisonService.verifierTransition(EN_PREPARATION, EXPEDIEE);
        LivraisonService.verifierTransition(EXPEDIEE, LIVREE);
    }

    @Test
    void rg13_sauter_une_etape_est_refuse() {
        assertThrows(MetierException.class, () -> LivraisonService.verifierTransition(PAYEE, EXPEDIEE));
        assertThrows(MetierException.class, () -> LivraisonService.verifierTransition(EN_ATTENTE, LIVREE));
    }

    @Test
    void rg13_revenir_en_arriere_est_refuse() {
        assertThrows(MetierException.class, () -> LivraisonService.verifierTransition(LIVREE, EXPEDIEE));
        assertThrows(MetierException.class, () -> LivraisonService.verifierTransition(LIVREE, LIVREE));
    }

    @Test
    void rg12_commande_livree_seulement_si_toutes_les_sous_commandes_le_sont() {
        assertTrue(LivraisonService.commandeLivree(List.of(LIVREE, LIVREE)));
        assertFalse(LivraisonService.commandeLivree(List.of(LIVREE, EXPEDIEE)));
        assertFalse(LivraisonService.commandeLivree(List.of()));
    }

    @Test
    void ef26_le_simulateur_suit_la_chaine_normale() {
        TransporteurSimule t = new TransporteurSimule();
        assertEquals(Optional.of(StatutSuivi.EXPEDIEE), t.prochainStatut("SN1", StatutSuivi.PREPAREE));
        assertEquals(Optional.of(StatutSuivi.EN_TRANSIT), t.prochainStatut("SN1", StatutSuivi.EXPEDIEE));
        assertEquals(Optional.of(StatutSuivi.LIVREE), t.prochainStatut("SN1", StatutSuivi.EN_TRANSIT));
        assertTrue(t.prochainStatut("SN1", StatutSuivi.LIVREE).isEmpty());
    }

    @Test
    void ef26_un_numero_echec_donne_un_echec_de_livraison() {
        TransporteurSimule t = new TransporteurSimule();
        assertEquals(Optional.of(StatutSuivi.ECHEC), t.prochainStatut("SN-ECHEC-1", StatutSuivi.EN_TRANSIT));
        assertTrue(t.prochainStatut("SN-ECHEC-1", StatutSuivi.ECHEC).isEmpty());
    }

    @Test
    void ef26_seuls_expediee_et_livree_changent_la_sous_commande() {
        assertEquals(Optional.of(StatutSousCommande.EXPEDIEE),
                LivraisonService.statutApresEvenement(StatutSuivi.EXPEDIEE));
        assertEquals(Optional.of(StatutSousCommande.LIVREE),
                LivraisonService.statutApresEvenement(StatutSuivi.LIVREE));
        assertTrue(LivraisonService.statutApresEvenement(StatutSuivi.EN_TRANSIT).isEmpty());
        assertTrue(LivraisonService.statutApresEvenement(StatutSuivi.ECHEC).isEmpty());
    }

    @Test
    void ef25_expedition_sans_transporteur_ou_numero_refusee() {
        assertThrows(MetierException.class, () -> LivraisonService.validerExpedition(" ", "SN1"));
        assertThrows(MetierException.class, () -> LivraisonService.validerExpedition("DHL", null));
    }

    @Test
    void rg14_note_entre_1_et_5() throws Exception {
        LivraisonService.validerAvis(1, null);
        LivraisonService.validerAvis(5, "Très bien");
        assertThrows(MetierException.class, () -> LivraisonService.validerAvis(0, null));
        assertThrows(MetierException.class, () -> LivraisonService.validerAvis(6, null));
    }

    @Test
    void rg14_avis_seulement_par_l_acheteur_apres_livraison() throws Exception {
        LivraisonService.verifierAvisPossible(7, 7, LIVREE);
        assertThrows(MetierException.class, () -> LivraisonService.verifierAvisPossible(7, 8, LIVREE));
        assertThrows(MetierException.class, () -> LivraisonService.verifierAvisPossible(7, 7, EXPEDIEE));
    }
}
