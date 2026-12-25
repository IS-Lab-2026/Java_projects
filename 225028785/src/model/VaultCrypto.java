
package model;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import java.security.SecureRandom;
import java.util.Base64;

public class VaultCrypto {

    private static final int ITERATIONS = 310000;
    private static final int KEY_LENGTH = 256;
    private static final int TAG_LENGTH = 128;

    private static final SecureRandom random =
            new SecureRandom();

    public static String generateSalt() {
        byte[] salt = new byte[16];
        random.nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    public static String generateIV() {
        byte[] iv = new byte[12];
        random.nextBytes(iv);

        return Base64.getEncoder().encodeToString(iv);
    }

    private static SecretKey deriveKey(
            char[] masterPassword, String salt)
            throws Exception {

        byte[] saltBytes =
                Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
                masterPassword,
                saltBytes,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] keyBytes =
                    factory.generateSecret(spec).getEncoded();

            return new SecretKeySpec(keyBytes, "AES");

        } finally {
            spec.clearPassword();
        }
    }

    public static String encrypt(
            String plainPassword,
            char[] masterPassword,
            String salt,
            String iv) throws Exception {

        SecretKey key = deriveKey(masterPassword, salt);

        byte[] ivBytes =
                Base64.getDecoder().decode(iv);

        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(
                Cipher.ENCRYPT_MODE,
                key,
                new GCMParameterSpec(TAG_LENGTH, ivBytes)
        );

        byte[] encrypted =
                cipher.doFinal(
                        plainPassword.getBytes(
                                java.nio.charset.StandardCharsets.UTF_8
                        )
                );

        return Base64.getEncoder()
                .encodeToString(encrypted);
    }

    public static String decrypt(
            String encryptedPassword,
            char[] masterPassword,
            String salt,
            String iv) throws Exception {

        SecretKey key = deriveKey(masterPassword, salt);

        byte[] ivBytes =
                Base64.getDecoder().decode(iv);

        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(
                Cipher.DECRYPT_MODE,
                key,
                new GCMParameterSpec(TAG_LENGTH, ivBytes)
        );

        byte[] encryptedBytes =
                Base64.getDecoder()
                .decode(encryptedPassword);

        byte[] decrypted =
                cipher.doFinal(encryptedBytes);

        return new String(
                decrypted,
                java.nio.charset.StandardCharsets.UTF_8
        );
    }
}

