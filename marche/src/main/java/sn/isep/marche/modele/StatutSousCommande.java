package sn.isep.marche.modele;

import java.util.Optional;

/**
 * Statuts d'une sous-commande. RG-13 : l'ordre est EN_ATTENTE, PAYEE, EN_PREPARATION,
 * EXPEDIEE, LIVREE ; toute autre transition est refusée.
 * L'annulation (RG-11) n'est pas dans cette chaîne : elle est traitée par l'annulation de la commande.
 */
public enum StatutSousCommande {
    EN_ATTENTE, PAYEE, EN_PREPARATION, EXPEDIEE, LIVREE, ANNULEE;

    /** Le seul statut qui peut suivre celui-ci, ou vide si la chaîne est terminée. */
    public Optional<StatutSousCommande> suivant() {
        return switch (this) {
            case EN_ATTENTE -> Optional.of(PAYEE);
            case PAYEE -> Optional.of(EN_PREPARATION);
            case EN_PREPARATION -> Optional.of(EXPEDIEE);
            case EXPEDIEE -> Optional.of(LIVREE);
            default -> Optional.empty();
        };
    }

    public boolean peutPasserA(StatutSousCommande cible) {
        return suivant().filter(cible::equals).isPresent();
    }
}
