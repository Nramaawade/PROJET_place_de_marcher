package sn.isep.marche;

import org.junit.jupiter.api.Test;
import sn.isep.marche.modele.Adresse;
import sn.isep.marche.service.AdresseService;

import static org.junit.jupiter.api.Assertions.*;

class AdresseServiceTest {

    private final AdresseService service = new AdresseService();

    @Test
    void adresseNullDoitEtreRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.ajouterAdresse(null));
    }

    @Test
    void rueVideDoitEtreRefusee() {
        Adresse adresse = new Adresse();
        adresse.setUtilisateurId(1);
        adresse.setRue("");
        adresse.setVille("Dakar");

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouterAdresse(adresse));
    }

    @Test
    void villeVideDoitEtreRefusee() {
        Adresse adresse = new Adresse();
        adresse.setUtilisateurId(1);
        adresse.setRue("Rue 10");
        adresse.setVille("");

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouterAdresse(adresse));
    }

    @Test
    void utilisateurInvalideDoitEtreRefuse() {
        Adresse adresse = new Adresse();
        adresse.setUtilisateurId(0);
        adresse.setRue("Rue 10");
        adresse.setVille("Dakar");

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouterAdresse(adresse));
    }

    @Test
    void utilisateurInvalideNePeutPasListerLesAdresses() {
        assertThrows(IllegalArgumentException.class,
                () -> service.listerAdresses(0));
    }

    @Test
    void adresseNullNePeutPasEtreModifiee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.modifierAdresse(null));
    }

    @Test
    void identifiantsInvalidesNePeuventPasEtreSupprimes() {
        assertThrows(IllegalArgumentException.class,
                () -> service.supprimerAdresse(0, 1));
    }
}
