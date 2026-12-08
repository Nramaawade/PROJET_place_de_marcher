package sn.isep.marche.service;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import sn.isep.marche.modele.CritereRecherche;

class SaisieRechercheTest {
    @Test
    void ef30_prix_avec_espaces_et_virgule() throws Exception {
        assertEquals(new BigDecimal("12500.00"), SaisieRecherche.parserPrix("12 500", "Prix"));
        assertEquals(new BigDecimal("1999.99"), SaisieRecherche.parserPrix("1999,99", "Prix"));
        assertNull(SaisieRecherche.parserPrix("  ", "Prix"));
    }

    @Test
    void ef30_prix_invalide_ou_negatif_refuse() {
        assertThrows(MetierException.class, () -> SaisieRecherche.parserPrix("abc", "Prix min"));
        assertThrows(MetierException.class, () -> SaisieRecherche.parserPrix("-5", "Prix min"));
    }

    @Test
    void ef11_clic_sur_marque_et_attribut() {
        CritereRecherche c = new CritereRecherche().page(3);
        assertTrue(SaisieRecherche.appliquerFacette(c, "Marque", "Sony"));
        assertTrue(SaisieRecherche.appliquerFacette(c, "Couleur", "Noir"));
        assertEquals("Sony", c.marque());
        assertEquals("Noir", c.attributs().get("Couleur"));
        assertEquals(0, c.page());
    }

    @Test
    void ef11_categorie_et_vendeur_ne_filtrent_pas_par_clic() {
        CritereRecherche c = new CritereRecherche();
        assertFalse(SaisieRecherche.appliquerFacette(c, "Catégorie", "Maison"));
        assertFalse(SaisieRecherche.appliquerFacette(c, "Vendeur", "Awa"));
        assertNull(c.marque());
        assertTrue(c.attributs().isEmpty());
    }

    @Test
    void ef11_retirer_un_filtre() {
        CritereRecherche c = new CritereRecherche();
        SaisieRecherche.appliquerFacette(c, "Marque", "Sony");
        SaisieRecherche.appliquerFacette(c, "Couleur", "Noir");
        SaisieRecherche.retirerFacette(c, "Marque");
        SaisieRecherche.retirerFacette(c, "Couleur");
        assertNull(c.marque());
        assertTrue(c.attributs().isEmpty());
    }
}
