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
@Table(name = "password_reset_tokens")
@Getter
@Setter
@NoArgsConstructor
public class PasswordResetTokenEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    @Column(name = "token_hash", length = 1024, nullable = false)
    private String tokenHash;

    @Column(name = "salt", length = 255, nullable = false)
    private String salt;

    @Column(name = "algorithm", length = 100, nullable = false)
    private String algorithm;

    @Column(name = "issued_at")
    private Instant issuedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "created_at")
    private Instant createdAt;
}
