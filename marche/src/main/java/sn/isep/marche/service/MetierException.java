package sn.isep.marche.service;

/** Erreur métier avec un message clair pour l'utilisateur. */
public class MetierException extends Exception {
    public MetierException(String message) {
        super(message);
    }
}
