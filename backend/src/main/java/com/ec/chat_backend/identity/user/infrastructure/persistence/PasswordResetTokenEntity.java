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
 * JPA entity mapped to the {@code password_reset_tokens} table.
 */
@Entity
@Table(name = "password_reset_tokens")
@Getter
@Setter
@NoArgsConstructor
public class PasswordResetTokenEntity {

    /** Primary key and client-visible reset-request identifier. */
    @Id
    @Column(length = 32)
    private String id;

    /** Identifier of the account whose password may be reset. */
    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    /** One-way hash of the password-reset OTP. */
    @Column(name = "token_hash", length = 1024, nullable = false)
    private String tokenHash;

    /** Salt used when deriving the OTP hash. */
    @Column(name = "salt", length = 255, nullable = false)
    private String salt;

    /** Hashing algorithm identifier. */
    @Column(name = "algorithm", length = 100, nullable = false)
    private String algorithm;

    /** Time at which the OTP was issued. */
    @Column(name = "issued_at")
    private Instant issuedAt;

    /** Time after which the reset request expires. */
    @Column(name = "expires_at")
    private Instant expiresAt;

    /** Time at which the OTP was verified, or null while unverified. */
    @Column(name = "verified_at")
    private Instant verifiedAt;

    /** Time at which the reset request was consumed, or null while unused. */
    @Column(name = "used_at")
    private Instant usedAt;

    /** Time at which the persistence row was created. */
    @Column(name = "created_at")
    private Instant createdAt;
}
