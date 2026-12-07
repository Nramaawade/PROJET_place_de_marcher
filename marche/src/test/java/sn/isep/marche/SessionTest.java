package sn.isep.marche;

import java.util.EnumSet;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.Utilisateur;
import sn.isep.marche.service.MetierException;
import sn.isep.marche.service.Session;

class SessionTest {
    @AfterEach
    void nettoyer() {
        Session.fermer();
    }

    private Utilisateur awa() {
        Utilisateur u = new Utilisateur("Awa", "awa@marche.sn", "770000000", "h", "s");
        u.setId(2);
        return u;
    }

    @Test
    void rg15_sansConnexionToutEstRefuse() {
        assertFalse(Session.estConnecte());
        assertThrows(MetierException.class, () -> Session.exiger(Role.CLIENT));
        assertThrows(MetierException.class, Session::utilisateurId);
    }

    @Test
    void rg15_unVendeurNEstPasAdministrateur() throws MetierException {
        Session.ouvrir(awa(), EnumSet.of(Role.CLIENT, Role.VENDEUR));
        assertDoesNotThrow(() -> Session.exiger(Role.VENDEUR));
        assertThrows(MetierException.class, () -> Session.exiger(Role.ADMIN));
        assertEquals(2, Session.utilisateurId());
    }

    @Test
    void deconnexionEffaceLaSession() {
        Session.ouvrir(awa(), EnumSet.of(Role.VENDEUR));
        Session.fermer();
        assertFalse(Session.aLeRole(Role.VENDEUR));
        assertNull(Session.utilisateur());
    }
}
