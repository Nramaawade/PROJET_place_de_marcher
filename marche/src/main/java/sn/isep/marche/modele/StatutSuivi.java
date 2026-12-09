package sn.isep.marche.modele;

/** Événements de suivi d'un colis (EF-26). LIVREE et ECHEC terminent le suivi. */
public enum StatutSuivi {
    PREPAREE, EXPEDIEE, EN_TRANSIT, LIVREE, ECHEC;

    public boolean estFinal() {
        return this == LIVREE || this == ECHEC;
    }
}
