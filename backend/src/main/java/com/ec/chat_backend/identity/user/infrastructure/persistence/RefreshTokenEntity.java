package com.ec.chat_backend.identity.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code refresh_tokens} table.
 */
@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
public class RefreshTokenEntity {

    /** Primary key of the refresh-token row. */
    @Id
    @Column(length = 32)
    private String id;

    /** Identifier of the session that owns the refresh token. */
    @Column(name = "session_id", length = 32, nullable = false)
    private String sessionId;

    /** One-way hash of the refresh-token secret. */
    @Column(name = "refresh_token_hash", length = 1024, nullable = false)
    private String refreshTokenHash;

    /** Salt used when deriving the refresh-token hash. */
    @Column(name = "salt", length = 255, nullable = false)
    private String salt;

    /** Hashing algorithm identifier. */
    @Column(name = "algorithm", length = 100, nullable = false)
    private String algorithm;

    /** Time after which the refresh token is invalid. */
    @Column(name = "expires_at")
    private Instant expiresAt;

    /** Time at which the token row was created. */
    @Column(name = "created_at")
    private Instant createdAt;

    /** Previous refresh-token identifier in a rotation chain, when present. */
    @Column(name = "rotated_from_id", length = 32)
    private String rotatedFromId;

}
