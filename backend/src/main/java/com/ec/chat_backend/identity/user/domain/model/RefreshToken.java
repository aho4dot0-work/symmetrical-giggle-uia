package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain record for a refresh token bound to an authenticated user session.
 *
 * <p>The persisted token value is a derived hash; rotation links the new token to
 * the previous token record.
 */
@Getter
@Setter
@Builder
public class RefreshToken {
    /** Unique identifier of the refresh-token record. */
    private String id;
    /** Identifier of the session that owns the token. */
    private String sessionId;
    /** One-way hash of the refresh token secret. */
    private String refreshTokenHash;
    /** Salt used when deriving the token hash. */
    private String salt;
    /** Hashing algorithm identifier. */
    private String algorithm;
    /** Time after which the refresh token can no longer be used. */
    private Instant expiresAt;
    /** Time at which the refresh-token record was created. */
    private Instant createdAt;
    /** Identifier of the previous token record in a rotation chain, when present. */
    private String rotatedFromId;
}
