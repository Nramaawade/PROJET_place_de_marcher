package sn.isep.marche;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import sn.isep.marche.util.MotDePasse;

class MotDePasseTest {
    @Test
    void rg15_motDePasseHacheEtVerifie() {
        String sel = MotDePasse.nouveauSel();
        String hache = MotDePasse.hacher("secret123", sel);
        assertNotEquals("secret123", hache);
        assertTrue(MotDePasse.verifier("secret123", sel, hache));
        assertFalse(MotDePasse.verifier("autre", sel, hache));
    }
}
