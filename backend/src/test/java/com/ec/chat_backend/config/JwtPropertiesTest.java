package com.ec.chat_backend.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

/**
 * Verifies validation of the application's JWT configuration.
 */
class JwtPropertiesTest {

    /**
     * Confirms that a sufficiently long secret and positive token lifetimes are accepted.
     */
    @Test
    void acceptsValidConfiguration() {
        assertDoesNotThrow(() -> new JwtProperties(
                "a-valid-test-signing-secret-with-at-least-32-bytes",
                900,
                2592000));
    }

    /**
     * Confirms that a missing or short signing secret is rejected.
     */
    @Test
    void rejectsShortSecret() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtProperties("too-short", 900, 2592000));
    }

    /**
     * Confirms that zero or negative access-token lifetimes are rejected.
     */
    @Test
    void rejectsNonPositiveAccessTokenLifetime() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtProperties(
                        "a-valid-test-signing-secret-with-at-least-32-bytes",
                        0,
                        2592000));
    }

    /**
     * Confirms that zero or negative refresh-token lifetimes are rejected.
     */
    @Test
    void rejectsNonPositiveRefreshTokenLifetime() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtProperties(
                        "a-valid-test-signing-secret-with-at-least-32-bytes",
                        900,
                        0));
    }
}
