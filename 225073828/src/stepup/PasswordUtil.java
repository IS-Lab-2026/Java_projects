package stepup;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * We never save the real password. We save a "hash": scrambled text that
 * cannot be turned back into the password.
 */
public class PasswordUtil {

    /** Scrambles a password. The result looks like  salt:hash  */
    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);   // random, so equal passwords look different
        return Base64.getEncoder().encodeToString(salt) + ":"
             + Base64.getEncoder().encodeToString(scramble(password, salt));
    }

    /** Checks if the typed password matches the saved hash. */
    public static boolean matches(String password, String saved) {
        String[] parts = saved.split(":");
        if (parts.length != 2) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, scramble(password, salt));
    }

    private static byte[] scramble(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                                   .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Java cannot hash passwords here", e);
        }
    }
}
