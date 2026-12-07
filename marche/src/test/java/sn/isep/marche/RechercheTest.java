package sn.isep.marche;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import sn.isep.marche.dao.FiltreSql;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.CritereRecherche;
import sn.isep.marche.modele.ResultatRecherche;
import sn.isep.marche.service.MetierException;
import sn.isep.marche.service.RechercheService;

class RechercheTest {
    private final List<Categorie> arbre = List.of(
            new Categorie(1, null, "Mode", null),
            new Categorie(2, 1L, "Sacs", null),
            new Categorie(3, 2L, "Sacs à dos", null),
            new Categorie(4, null, "Maison", null));

    @Test
    void ef10_categorieInclutSesSousCategories() {
        assertEquals(List.of(1L, 2L, 3L), RechercheService.descendants(arbre, 1));
        assertEquals(List.of(4L), RechercheService.descendants(arbre, 4));
    }

    @Test
    void ef10_filtresIncoherentsRefuses() {
        assertThrows(MetierException.class, () -> RechercheService.valider(
                new CritereRecherche().prixMin(new BigDecimal("500")).prixMax(new BigDecimal("100"))));
        assertThrows(MetierException.class, () -> RechercheService.valider(new CritereRecherche().noteMin(6)));
        assertDoesNotThrow(() -> RechercheService.valider(
                new CritereRecherche().texte("sac").prixMin(new BigDecimal("100")).noteMin(3)));
    }

    @Test
    void securite_leTexteSaisiNeVaJamaisDansLeSql() {
        String piege = "'; DROP TABLE produit; --";
        FiltreSql.Filtre f = FiltreSql.de(new CritereRecherche().texte(piege).marque("x' OR '1'='1"), null);
        assertFalse(f.where().contains("DROP"));
        assertFalse(f.where().contains("OR '1'"));
        assertEquals(f.where().chars().filter(ch -> ch == '?').count(), f.params().size());
    }

    @Test
    void ef09_caracteresSpeciauxDuLikeSontEchappes() {
        FiltreSql.Filtre f = FiltreSql.de(new CritereRecherche().texte("100%_ok"), null);
        assertEquals("%100\\%\\_ok%", f.params().get(0));
    }

    @Test
    void ef10_unCritereParFiltreActif() {
        CritereRecherche c = new CritereRecherche().texte("sac").prixMax(new BigDecimal("9000"))
                .boutiqueId(1L).disponibleSeulement(true).attribut("Couleur", "rouge");
        FiltreSql.Filtre f = FiltreSql.de(c, List.of(1L, 2L));
        // texte (2) + categories (2) + prixMax (1) + boutique (1) + attribut (2)
        assertEquals(8, f.params().size());
        assertTrue(f.where().contains("stock_physique - o.stock_reserve"));
    }

    @Test
    void ef12_nombreDePages() {
        ResultatRecherche r = new ResultatRecherche(List.of(), Map.of(), 101, 0, 50);
        assertEquals(3, r.nbPages());
        assertEquals(0, new ResultatRecherche(List.of(), Map.of(), 0, 0, 50).nbPages());
    }
}
