package sn.isep.marche.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MotDePasse {
    private MotDePasse() { }

    public static String nouveauSel() {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        return Base64.getEncoder().encodeToString(sel);
    }

    public static String hacher(String motDePasse, String sel) {
        PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(),
                Base64.getDecoder().decode(sel), 100_000, 256);
        try {
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(f.generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Hachage impossible", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verifier(String saisi, String sel, String hacheAttendu) {
        return MessageDigest.isEqual(hacher(saisi, sel).getBytes(), hacheAttendu.getBytes());
    }
}

    

