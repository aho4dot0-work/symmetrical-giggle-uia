package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain record for a one-time password-reset request and its OTP verification state.
 *
 * <p>The reset code is stored as a derived hash; verification and use timestamps
 * prevent replay of the request.
 */
@Getter
@Setter
@Builder
public class PasswordResetToken {
    /** Reset-request identifier returned to the client. */
    private String id;
    /** Identifier of the account whose password may be reset. */
    private String userAccountId;
    /** One-way hash of the reset OTP. */
    private String tokenHash;
    /** Salt used when deriving the OTP hash. */
    private String salt;
    /** Hashing algorithm identifier. */
    private String algorithm;
    /** Time at which the reset OTP was issued. */
    private Instant issuedAt;
    /** Time after which the OTP request expires. */
    private Instant expiresAt;
    /** Time at which the OTP was successfully verified, or null while unverified. */
    private Instant verifiedAt;
    /** Time at which the reset request was consumed, or null while unused. */
    private Instant usedAt;
    /** Time at which the reset-request record was created. */
    private Instant createdAt;
}
