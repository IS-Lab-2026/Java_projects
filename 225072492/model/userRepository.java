
package model;

import java.io.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import java.util.ArrayList;
import java.util.List;

public class userRepository {

    private static final String FILE_NAME = "waterwatch_users.txt";
    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    public boolean registerUser(
            String fullName,
            String username,
            String email,
            String password) {

        if (fullName.isEmpty() || username.isEmpty()
                || email.isEmpty() || password.isEmpty()) {
            return false;
        }

        if (usernameExists(username) || emailExists(email)) {
            return false;
        }

        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            String encodedSalt =
                    Base64.getEncoder().encodeToString(salt);

            String hashedPassword =
                    hashPassword(password, salt);

            try (PrintWriter writer =
                    new PrintWriter(new FileWriter(FILE_NAME, true))) {

                writer.println(
                        encode(fullName) + "|" +
                        encode(username) + "|" +
                        encode(email) + "|" +
                        encodedSalt + "|" +
                        hashedPassword
                );
            }

            return true;

        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    public boolean loginUser(String username, String password) {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return false;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", -1);

                if (parts.length != 5) {
                    continue;
                }

                String savedUsername = decode(parts[1]);

                if (savedUsername.equalsIgnoreCase(username)) {

                    byte[] salt =
                            Base64.getDecoder().decode(parts[3]);

                    String enteredHash =
                            hashPassword(password, salt);

                    return MessageDigest.isEqual(
                            enteredHash.getBytes("UTF-8"),
                            parts[4].getBytes("UTF-8")
                    );
                }
            }

        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
        }

        return false;
    }

    private boolean usernameExists(String username) {
        return accountExists(username, true);
    }

    private boolean emailExists(String email) {
        return accountExists(email, false);
    }

    private boolean accountExists(String value, boolean checkUsername) {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return false;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", -1);

                if (parts.length == 5) {

                    String savedValue =
                            decode(parts[checkUsername ? 1 : 2]);

                    if (savedValue.equalsIgnoreCase(value)) {
                        return true;
                    }
                }
            }

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        return false;
    }

    private String hashPassword(String password, byte[] salt)
            throws Exception {

        PBEKeySpec spec =
                new PBEKeySpec(password.toCharArray(),
                        salt, ITERATIONS, KEY_LENGTH);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    private String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                java.nio.charset.StandardCharsets.UTF_8
        );
    }
}

