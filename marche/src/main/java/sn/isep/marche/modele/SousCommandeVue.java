package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Une sous-commande vue par son vendeur : client, total, statut et colis éventuel. */
public record SousCommandeVue(long id, long commandeId, LocalDateTime dateCommande, String client,
                              BigDecimal total, StatutSousCommande statut, Long expeditionId,
                              String transporteur, String numeroSuivi, StatutSuivi dernierSuivi) {

    /** PAYEE : le vendeur peut commencer la préparation (RG-13). */
    public boolean peutCommencer() {
        return statut == StatutSousCommande.PAYEE;
    }

    /** EN_PREPARATION sans colis : le vendeur peut saisir transporteur et numéro de suivi (EF-25). */
    public boolean peutExpedier() {
        return statut == StatutSousCommande.EN_PREPARATION && expeditionId == null;
    }

    /** Colis existant dont le suivi n'est pas terminé : on peut interroger le transporteur (EF-26). */
    public boolean peutActualiser() {
        return expeditionId != null && (dernierSuivi == null || !dernierSuivi.estFinal());
    }
}
