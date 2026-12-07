package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain record for a time-limited email-verification secret.
 *
 * <p>Only the derived token hash and its verification parameters are persisted.
 */
@Getter
@Setter
@Builder
public class EmailVerificationToken {
    /** Unique identifier used as the public token prefix. */
    private String id;
    /** Identifier of the account whose email is being verified. */
    private String userAccountId;
    /** One-way hash of the secret token component. */
    private String tokenHash;
    /** Salt used when deriving the token hash. */
    private String salt;
    /** Hashing algorithm identifier. */
    private String algorithm;
    /** Time at which the verification token was issued. */
    private Instant issuedAt;
    /** Time after which the token can no longer be used. */
    private Instant expiresAt;
    /** Time at which the token was successfully consumed, or null while unused. */
    private Instant verifiedAt;
    /** Time at which the token record was created. */
    private Instant createdAt;
}
