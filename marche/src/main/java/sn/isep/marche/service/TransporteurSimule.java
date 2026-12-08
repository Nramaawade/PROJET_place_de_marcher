package sn.isep.marche.service;

import java.util.Optional;

import sn.isep.marche.modele.StatutSuivi;

/**
 * Simulateur : PREPAREE, EXPEDIEE, EN_TRANSIT, LIVREE, un pas par appel.
 * Un numéro de suivi contenant « ECHEC » donne ECHEC après EN_TRANSIT (pour démontrer ce cas).
 */
public class TransporteurSimule implements Transporteur {
    @Override
    public Optional<StatutSuivi> prochainStatut(String numeroSuivi, StatutSuivi dernier) {
        if (dernier == null) {
            return Optional.of(StatutSuivi.PREPAREE);
        }
        return switch (dernier) {
            case PREPAREE -> Optional.of(StatutSuivi.EXPEDIEE);
            case EXPEDIEE -> Optional.of(StatutSuivi.EN_TRANSIT);
            case EN_TRANSIT -> Optional.of(numeroSuivi != null && numeroSuivi.toUpperCase().contains("ECHEC")
                    ? StatutSuivi.ECHEC : StatutSuivi.LIVREE);
            default -> Optional.empty();
        };
    }
}
