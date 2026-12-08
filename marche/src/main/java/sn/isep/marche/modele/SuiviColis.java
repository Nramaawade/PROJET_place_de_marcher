package sn.isep.marche.modele;

import java.util.List;

/** Le colis d'une sous-commande et tout son historique (EF-27). */
public record SuiviColis(Expedition expedition, List<EvenementSuivi> evenements) { }
