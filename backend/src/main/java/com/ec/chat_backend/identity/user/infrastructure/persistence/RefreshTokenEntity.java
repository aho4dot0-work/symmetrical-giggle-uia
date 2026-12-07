package com.ec.chat_backend.identity.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
public class RefreshTokenEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "session_id", length = 32, nullable = false)
    private String sessionId;

    @Column(name = "refresh_token_hash", length = 1024, nullable = false)
    private String refreshTokenHash;

    @Column(name = "salt", length = 255, nullable = false)
    private String salt;

    @Column(name = "algorithm", length = 100, nullable = false)
    private String algorithm;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "rotated_from_id", length = 32)
    private String rotatedFromId;

}
