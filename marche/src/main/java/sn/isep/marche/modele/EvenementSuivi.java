package sn.isep.marche.modele;

import java.time.LocalDateTime;

/** Un événement horodaté du suivi d'un colis (EF-26). */
public record EvenementSuivi(StatutSuivi statut, LocalDateTime date) { }
