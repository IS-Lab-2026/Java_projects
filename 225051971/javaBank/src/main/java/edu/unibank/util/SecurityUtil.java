package edu.unibank.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Security helper for hashing student PINs before storing them in SQLite.
 * Keeps credential handling simple while ensuring plain-text PINs are never saved.
 */
public final class SecurityUtil {

    private static final String APP_SALT = "UniBank-Campus-2026-Salt:";

    private SecurityUtil() {
    }

    /**
     * Hashes a student's PIN using SHA-256 with a per-student salt (studentId).
     */
    public static String hashPin(String studentId, char[] pinChars) {
        String normalizedId = studentId == null ? "" : studentId.trim().toUpperCase();
        String input = APP_SALT + normalizedId + ":" + new String(pinChars);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    public static boolean verifyPin(String studentId, char[] rawPin, String storedHash) {
        if (storedHash == null || rawPin == null) {
            return false;
        }
        String candidateHash = hashPin(studentId, rawPin);
        return MessageDigest.isEqual(
                candidateHash.getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8)
        );
    }
}
