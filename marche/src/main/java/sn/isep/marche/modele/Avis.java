package sn.isep.marche.modele;

import java.time.LocalDateTime;

/** L'avis d'un client sur une ligne de commande livrée : note de 1 à 5 et commentaire (EF-28). */
public record Avis(long id, long ligneCommandeId, int note, String commentaire, LocalDateTime date) { }
