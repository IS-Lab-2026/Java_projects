
package sarurasoko.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sarurasoko.entity.PasswordResetToken;
import sarurasoko.entity.User;
import sarurasoko.repository.PasswordResetTokenRepository;
import sarurasoko.repository.UserRepository;

@Service
public class PasswordResetService {

    private static final int TOKEN_EXPIRY_MINUTES = 30;
    private static final int TOKEN_BYTES = 32;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // GENERATE A SECURE PASSWORD RESET TOKEN
    @Transactional
    public Optional<String> createPasswordResetToken(String email) {

        String cleanEmail = email == null
                ? ""
                : email.trim().toLowerCase();

        Optional<User> optionalUser =
                userRepository.findByEmail(cleanEmail);

        if (optionalUser.isEmpty()) {
            return Optional.empty();
        }

        User user = optionalUser.get();

        // Invalidate all previous unused tokens for this user.
        List<PasswordResetToken> previousTokens =
                tokenRepository.findByUserAndUsedAtIsNull(user);

        LocalDateTime now = LocalDateTime.now();

        for (PasswordResetToken previousToken : previousTokens) {
            previousToken.setUsedAt(now);
        }

        tokenRepository.saveAll(previousTokens);

        // Generate 32 cryptographically random bytes.
        byte[] randomBytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(randomBytes);

        // Convert the token into a URL-safe string.
        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the SHA-256 hash in the database.
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setUser(user);
        resetToken.setTokenHash(tokenHash);
        resetToken.setExpiresAt(
                now.plusMinutes(TOKEN_EXPIRY_MINUTES));

        tokenRepository.save(resetToken);

        // The raw token is returned only so the email service
        // can include it in the password-reset link.
        return Optional.of(rawToken);
    }

    // CHECK WHETHER A RESET TOKEN IS VALID
    @Transactional(readOnly = true)
    public boolean isTokenValid(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return false;
        }

        String tokenHash = hashToken(rawToken);

        Optional<PasswordResetToken> optionalToken =
                tokenRepository.findByTokenHash(tokenHash);

        if (optionalToken.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = optionalToken.get();

        return !resetToken.isUsed()
                && resetToken.getExpiresAt().isAfter(LocalDateTime.now());
    }

    // RESET THE USER'S PASSWORD
    @Transactional
    public void resetPassword(
            String rawToken,
            String newPassword,
            String confirmPassword) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid or expired password reset link.");
        }

        if (newPassword == null || newPassword.length() < 10) {
            throw new IllegalArgumentException(
                    "Your new password must contain at least 10 characters.");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                    "Your passwords do not match.");
        }

        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired password reset link."));

        LocalDateTime now = LocalDateTime.now();

        if (resetToken.isUsed()
                || !resetToken.getExpiresAt().isAfter(now)) {

            throw new IllegalArgumentException(
                    "Invalid or expired password reset link.");
        }

        User user = resetToken.getUser();

        // Change only the password.
        // Never reactivate suspended accounts or change roles.
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        // Mark the token as used so it cannot be reused.
        resetToken.setUsedAt(now);

        tokenRepository.save(resetToken);
    }

    // GENERATE A SHA-256 HASH
    private String hashToken(String rawToken) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();

            for (byte value : hash) {
                hex.append(String.format("%02x", value));
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 hashing is not available.",
                    exception);
        }
    }
}
