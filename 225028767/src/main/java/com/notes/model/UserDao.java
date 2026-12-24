package com.notes.model;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Data Access Object for user registration and authentication.
 */
public class UserDao {

    private static final int SALT_BYTES = 16;
    private static final int HASH_ITERATIONS = 65_536;
    private static final int KEY_LENGTH_BITS = 256;

    private final DatabaseManager dbManager;
    private final SecureRandom secureRandom = new SecureRandom();

    public UserDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public User register(String username, char[] password) throws SQLException {
        String cleanUsername = username != null ? username.trim() : "";
        if (cleanUsername.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        }
        if (password == null || password.length < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (findByUsername(cleanUsername).isPresent()) {
            throw new IllegalArgumentException("Username '" + cleanUsername + "' is already taken.");
        }

        String passwordHash = hashPassword(password);
        String createdAt = Instant.now().toString();
        String sql = "INSERT INTO users (username, password_hash, created_at) VALUES (?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cleanUsername);
            ps.setString(2, passwordHash);
            ps.setString(3, createdAt);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                long id = keys.next() ? keys.getLong(1) : 0L;
                return new User(id, cleanUsername, passwordHash, createdAt);
            }
        }
    }

    public Optional<User> authenticate(String username, char[] password) throws SQLException {
        String cleanUsername = username != null ? username.trim() : "";
        if (cleanUsername.isEmpty() || password == null || password.length == 0) {
            return Optional.empty();
        }

        Optional<User> maybeUser = findByUsername(cleanUsername);
        if (maybeUser.isEmpty()) {
            return Optional.empty();
        }

        User user = maybeUser.get();
        return verifyPassword(password, user.getPasswordHash())
                ? Optional.of(user)
                : Optional.empty();
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, created_at FROM users WHERE username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("created_at")
                    ));
                }
                return Optional.empty();
            }
        }
    }

    private String hashPassword(char[] password) {
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] derived = pbkdf2(password, salt);
        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(derived);
    }

    private boolean verifyPassword(char[] password, String storedHash) {
        if (storedHash == null || !storedHash.contains(":")) {
            return false;
        }
        String[] parts = storedHash.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        byte[] actual = pbkdf2(password, salt);
        return MessageDigest.isEqual(expected, actual);
    }

    private byte[] pbkdf2(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, HASH_ITERATIONS, KEY_LENGTH_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing failed.", e);
        }
    }
}
