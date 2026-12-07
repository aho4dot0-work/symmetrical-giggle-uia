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
 * JPA entity mapped to the {@code email_verification_tokens} table.
 */
@Entity
@Table(name = "email_verification_tokens")
@Getter
@Setter
@NoArgsConstructor
public class EmailVerificationTokenEntity {

    /** Primary key and public identifier prefix of the verification token. */
    @Id
    @Column(length = 32)
    private String id;

    /** Identifier of the account whose email is being verified. */
    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    /** One-way hash of the secret verification token. */
    @Column(name = "token_hash", length = 1024, nullable = false)
    private String tokenHash;

    /** Salt used when deriving the token hash. */
    @Column(name = "salt", length = 255, nullable = false)
    private String salt;

    /** Hashing algorithm identifier. */
    @Column(name = "algorithm", length = 100, nullable = false)
    private String algorithm;

    /** Time at which the token was issued. */
    @Column(name = "issued_at")
    private Instant issuedAt;

    /** Time after which the token is invalid. */
    @Column(name = "expires_at")
    private Instant expiresAt;

    /** Time at which the token was consumed, or null while unverified. */
    @Column(name = "verified_at")
    private Instant verifiedAt;

    /** Time at which the persistence row was created. */
    @Column(name = "created_at")
    private Instant createdAt;
}
