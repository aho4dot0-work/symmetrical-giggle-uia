package com.ec.chat_backend.config;

import java.nio.charset.StandardCharsets;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Holds validated JWT configuration shared by token issuance and verification.
 *
 * <p>The signing secret is supplied by the deployment environment and must
 * contain at least 32 UTF-8 bytes for HS256. No built-in signing secret is
 * provided by the application.
 *
 * @param secretKey secret used to sign and verify access tokens
 * @param accessTokenTtlSeconds lifetime of an access token in seconds
 * @param refreshTokenTtlSeconds lifetime of a refresh token in seconds
 */
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        String secretKey,
        long accessTokenTtlSeconds,
        long refreshTokenTtlSeconds) {

    /**
     * Validates the secret and token lifetimes during application startup.
     *
     * @throws IllegalArgumentException if the secret is shorter than 32 UTF-8 bytes
     *                                  or either token lifetime is not positive
     */
    public JwtProperties {
        if (secretKey == null || secretKey.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException(
                    "app.security.jwt.secret-key must contain at least 32 UTF-8 bytes");
        }
        if (accessTokenTtlSeconds <= 0) {
            throw new IllegalArgumentException(
                    "app.security.jwt.access-token-ttl-seconds must be positive");
        }
        if (refreshTokenTtlSeconds <= 0) {
            throw new IllegalArgumentException(
                    "app.security.jwt.refresh-token-ttl-seconds must be positive");
        }
    }
}
