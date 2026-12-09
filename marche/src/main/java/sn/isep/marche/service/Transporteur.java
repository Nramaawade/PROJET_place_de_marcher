package sn.isep.marche.service;

import java.util.Optional;

import sn.isep.marche.modele.StatutSuivi;

/** Un transporteur externe (EF-26). Une vraie API serait branchée ici ; le projet utilise un simulateur. */
public interface Transporteur {
    /** Prochain événement du colis, ou vide s'il n'y a rien de nouveau. */
    Optional<StatutSuivi> prochainStatut(String numeroSuivi, StatutSuivi dernierStatut);
}
