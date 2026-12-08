package sn.isep.marche.modele;

/** Le colis d'une sous-commande : transporteur et numéro de suivi (EF-25). */
public record Expedition(long id, long sousCommandeId, String transporteur, String numeroSuivi) { }

