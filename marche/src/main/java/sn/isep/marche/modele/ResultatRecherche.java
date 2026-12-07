package sn.isep.marche.modele;

import java.util.List;
import java.util.Map;

/**
 * Réponse d'une recherche : une page de produits et, pour chaque facette,
 * les valeurs possibles avec leur nombre de résultats (EF-11).
 */
public record ResultatRecherche(List<ResumeProduit> produits, Map<String, Map<String, Integer>> facettes,
                                int total, int page, int taille) {
    public int nbPages() {
        return taille <= 0 ? 0 : (total + taille - 1) / taille;
    }
}

