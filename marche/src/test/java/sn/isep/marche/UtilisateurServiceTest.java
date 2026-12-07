package sn.isep.marche;

import org.junit.jupiter.api.Test;
import sn.isep.marche.service.UtilisateurService;

import static org.junit.jupiter.api.Assertions.*;

class UtilisateurServiceTest {

    private final UtilisateurService service = new UtilisateurService();

    @Test
    void nomVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.inscrire("", "test@gmail.com",
                        "770000000", "Test1234"));
    }

    @Test
    void nomNullDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.inscrire(null, "test@gmail.com",
                        "770000000", "Test1234"));
    }

    @Test
    void emailVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.inscrire("Adama", "",
                        "770000000", "Test1234"));
    }

    @Test
    void emailNullDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.inscrire("Adama", null,
                        "770000000", "Test1234"));
    }

    @Test
    void motDePasseTropCourtDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.inscrire("Adama", "test@gmail.com",
                        "770000000", "123"));
    }

    @Test
    void motDePasseNullDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.inscrire("Adama", "test@gmail.com",
                        "770000000", null));
    }

    @Test
    void connexionSansEmailDoitEtreRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.seConnecter("", "Test1234"));
    }

    @Test
    void connexionSansMotDePasseDoitEtreRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.seConnecter("test@gmail.com", ""));
    }
}
