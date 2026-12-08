package sn.isep.marche.service;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import sn.isep.marche.modele.Attribut;
import sn.isep.marche.modele.Produit;

class FicheProduitTest {
    private static Produit produit(String nom, String marque, List<Attribut> attributs) {
        return new Produit(0, 1, nom, null, marque, null, attributs);
    }

    @Test
    void ef06_fiche_valide_acceptee() throws Exception {
        CatalogueService.validerProduit(produit("Casque", "Sony", List.of(new Attribut("Couleur", "Noir"))));
    }

    @Test
    void ef06_nom_obligatoire_et_limite_a_150() {
        assertThrows(MetierException.class, () -> CatalogueService.validerProduit(produit(" ", null, List.of())));
        assertThrows(MetierException.class,
                () -> CatalogueService.validerProduit(produit("x".repeat(151), null, List.of())));
    }

    @Test
    void ef06_marque_limitee_a_100() {
        assertThrows(MetierException.class,
                () -> CatalogueService.validerProduit(produit("Casque", "m".repeat(101), List.of())));
    }

    @Test
    void ef06_attribut_sans_nom_ou_sans_valeur_refuse() {
        assertThrows(MetierException.class, () -> CatalogueService.validerAttributs(List.of(new Attribut("", "Noir"))));
        assertThrows(MetierException.class, () -> CatalogueService.validerAttributs(List.of(new Attribut("Couleur", " "))));
    }

    @Test
    void ef06_attribut_en_double_refuse_meme_avec_casse_differente() {
        assertThrows(MetierException.class, () -> CatalogueService.validerAttributs(
                List.of(new Attribut("Couleur", "Noir"), new Attribut("couleur", "NOIR"))));
    }

    @Test
    void ef06_plusieurs_valeurs_pour_un_meme_attribut_acceptees() throws Exception {
        CatalogueService.validerAttributs(List.of(new Attribut("Couleur", "Noir"), new Attribut("Couleur", "Blanc")));
    }

    @Test
    void ef06_trop_d_attributs_refuse() {
        List<Attribut> liste = new ArrayList<>();
        for (int i = 0; i < 31; i++) {
            liste.add(new Attribut("a" + i, "v"));
        }
        assertThrows(MetierException.class, () -> CatalogueService.validerAttributs(liste));
    }
}
