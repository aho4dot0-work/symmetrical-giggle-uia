package com.ec.chat_backend.identity.user.application.service;

import com.ec.chat_backend.identity.user.domain.model.Credential;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Derives and verifies password and secret hashes using PBKDF2 with HMAC-SHA-256.
 *
 * <p>Each secret is hashed with a fresh random salt; the encoded result records the
 * salt and algorithm required for later verification.
 */
@Component
public class PasswordHasher {
    /** Logger for cryptographic processing failures. */
    private static final Logger log = LoggerFactory.getLogger(PasswordHasher.class);
    /** PBKDF2 algorithm identifier used for secret derivation. */
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    /** Number of PBKDF2 iterations applied during derivation. */
    private static final int ITERATIONS = 65536;
    /** Derived key length in bits. */
    private static final int KEY_LENGTH = 256;
    /** Number of random bytes generated for each salt. */
    private static final int SALT_BYTES = 16;
    /** Cryptographically secure random source for salt generation. */
    private final SecureRandom random = new SecureRandom();
    
    /** Spring password encoder used for compatibility verification when applicable. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates the hasher with a password encoder for supported legacy formats.
     * @param passwordEncoder configured Spring Security password encoder
     */
    public PasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Hashes a user password and packages the derived material as a credential.
     * @param password plaintext password
     * @return credential containing the derived hash, salt, and algorithm
     */
    public Credential hashPassword(String password) {
        return hashSecret(password);
    }

    /**
     * Derives a salted hash for an arbitrary secret such as a token.
     * @param secret plaintext secret to hash
     * @return credential containing the derived hash, salt, and algorithm
     */
    public Credential hashSecret(String secret) {
        String salt = generateSalt();
        String hash = computeHash(secret, salt);
        return Credential.builder()
                .passwordHash(hash)
                .salt(salt)
                .algorithm(ALGORITHM)
                .build();
    }

    /**
     * Verifies a password against a stored credential.
     * @param password candidate plaintext password
     * @param credential stored credential metadata and hash
     * @return {@code true} when the candidate matches the stored credential
     */
    public boolean verifyPassword(String password, Credential credential) {
        return verifySecret(password, credential);
    }

    /**
     * Verifies a secret using the algorithm and salt recorded in the credential.
     * @param secret candidate plaintext secret
     * @param credential stored credential metadata and hash
     * @return {@code true} when the candidate matches the stored hash
     */
    public boolean verifySecret(String secret, Credential credential) {
        if (credential == null || credential.getAlgorithm() == null) {
            return false;
        }

        if ("bcrypt".equalsIgnoreCase(credential.getAlgorithm())) {
            return passwordEncoder.matches(secret, credential.getPasswordHash());
        }

        if (!ALGORITHM.equalsIgnoreCase(credential.getAlgorithm())) {
            log.warn("Algorithm mismatch: expected {}, got {}", ALGORITHM, credential.getAlgorithm());
            return false;
        }

        if (credential.getSalt() == null) {
            return false;
        }

        String expectedHash = computeHash(secret, credential.getSalt());
        return expectedHash.equals(credential.getPasswordHash());
    }

    /** @return Base64-encoded cryptographically random salt */
    private String generateSalt() {
        byte[] saltBytes = new byte[SALT_BYTES];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    /**
     * Derives a PBKDF2 hash using the configured iteration count and key length.
     * @param secret plaintext secret to derive
     * @param salt Base64-encoded salt
     * @return Base64-encoded derived key
     */
    private String computeHash(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hashBytes = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("Failed to hash password", ex);
        }
    }
}
