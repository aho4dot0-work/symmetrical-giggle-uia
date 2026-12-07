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

@Component
public class PasswordHasher {
    private static final Logger log = LoggerFactory.getLogger(PasswordHasher.class);
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;
    private final SecureRandom random = new SecureRandom();
    
    private final PasswordEncoder passwordEncoder;

    public PasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public Credential hashPassword(String password) {
        return hashSecret(password);
    }

    public Credential hashSecret(String secret) {
        String salt = generateSalt();
        String hash = computeHash(secret, salt);
        return Credential.builder()
                .passwordHash(hash)
                .salt(salt)
                .algorithm(ALGORITHM)
                .build();
    }

    public boolean verifyPassword(String password, Credential credential) {
        return verifySecret(password, credential);
    }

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

    private String generateSalt() {
        byte[] saltBytes = new byte[SALT_BYTES];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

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
