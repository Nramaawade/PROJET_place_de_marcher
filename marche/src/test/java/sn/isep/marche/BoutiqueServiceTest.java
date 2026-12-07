package sn.isep.marche;

import org.junit.jupiter.api.Test;
import sn.isep.marche.modele.Boutique;
import sn.isep.marche.service.BoutiqueService;

import static org.junit.jupiter.api.Assertions.*;

class BoutiqueServiceTest {

    private final BoutiqueService service = new BoutiqueService();

    @Test
    void boutiqueNullDoitEtreRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.creerBoutique(null));
    }

    @Test
    void utilisateurInvalideDoitEtreRefuse() {
        Boutique boutique = new Boutique(
                0, "Boutique Test", "Description", "Compte test"
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.creerBoutique(boutique));
    }

    @Test
    void nomVideDoitEtreRefuse() {
        Boutique boutique = new Boutique(
                1, "", "Description", "Compte test"
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.creerBoutique(boutique));
    }

    @Test
    void nomNullDoitEtreRefuse() {
        Boutique boutique = new Boutique(
                1, null, "Description", "Compte test"
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.creerBoutique(boutique));
    }

    @Test
    void nomTropLongDoitEtreRefuse() {
        String nom = "A".repeat(151);

        Boutique boutique = new Boutique(
                1, nom, "Description", "Compte test"
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.creerBoutique(boutique));
    }

    @Test
    void identifiantInvalideNePeutPasConsulterUneBoutique() {
        assertThrows(IllegalArgumentException.class,
                () -> service.consulterBoutique(0));
    }
}
