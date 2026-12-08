package sn.isep.marche.modele;

import java.math.BigDecimal;

/** Une offre avec le nom de son produit, pour l'affichage (une seule requête avec jointure). */
public record OffreVue(long offreId, String produit, String marque, BigDecimal prix, EtatOffre etat,
                       int stockDisponible, int seuilAlerte, boolean active) { }

