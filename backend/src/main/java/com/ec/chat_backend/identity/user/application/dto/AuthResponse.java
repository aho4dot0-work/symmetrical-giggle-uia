package com.ec.chat_backend.identity.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Application response containing authentication tokens, account identity, and onboarding state.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    /** Identifier of the authenticated account. */
    private String userAccountId;
    /** Canonical email address of the account. */
    private String primaryEmail;
    /** Optional VDSpace-managed email address. */
    private String vdspaceEmail;
    /** Optional Google identity email address. */
    private String googleEmail;
    /** User-facing display name. */
    private String displayName;
    /** Whether the client must complete additional onboarding steps. */
    private boolean onboardingRequired;
    /** Identifier of the authenticated device session. */
    private String sessionId;
    /** Signed JWT used to authenticate API requests. */
    private String accessToken;
    /** Refresh token used to obtain a replacement access token. */
    private String refreshToken;
    /** Access-token lifetime in seconds. */
    private Long expiresIn;
    /** Absolute access-token expiration timestamp. */
    private Instant expiresAt;
    /** Scheduled account-deletion timestamp, when applicable. */
    private Instant scheduledDeletionAt;
}
