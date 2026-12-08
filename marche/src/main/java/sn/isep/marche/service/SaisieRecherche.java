package sn.isep.marche.service;

import java.math.BigDecimal;

import sn.isep.marche.modele.CritereRecherche;

/** Règles pures entre l'écran de recherche et les critères (testées sans base ni fenêtre). */
public final class SaisieRecherche {
    public static final String FACETTE_CATEGORIE = "Catégorie";
    public static final String FACETTE_MARQUE = "Marque";
    public static final String FACETTE_VENDEUR = "Vendeur";

    private SaisieRecherche() { }

    /** Prix saisi comme « 12500 », « 12 500 » ou « 1999,99 » ; vide donne null. */
    public static BigDecimal parserPrix(String saisie, String champ) throws MetierException {
        if (saisie == null || saisie.isBlank()) {
            return null;
        }
        try {
            BigDecimal v = new BigDecimal(saisie.trim().replace(" ", "").replace(' ', ' ').replace(" ", "")
                    .replace(',', '.'));
            if (v.signum() < 0) {
                throw new MetierException(champ + " ne peut pas être négatif.");
            }
            return v.setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new MetierException(champ + " doit être un nombre (ex. 12500).");
        }
    }

    /** Un clic sur une facette de marque ou d'attribut. Catégorie et vendeur ne se filtrent pas par clic. */
    public static boolean appliquerFacette(CritereRecherche c, String facette, String valeur) {
        if (FACETTE_CATEGORIE.equals(facette) || FACETTE_VENDEUR.equals(facette)) {
            return false;
        }
        if (FACETTE_MARQUE.equals(facette)) {
            c.marque(valeur);
        } else {
            c.attribut(facette, valeur);
        }
        c.page(0);
        return true;
    }

    /** Retire un filtre posé par une facette (le même texte que l'étiquette affichée). */
    public static void retirerFacette(CritereRecherche c, String facette) {
        if (FACETTE_MARQUE.equals(facette)) {
            c.marque(null);
        } else {
            c.attributs().remove(facette);
        }
        c.page(0);
    }
}

