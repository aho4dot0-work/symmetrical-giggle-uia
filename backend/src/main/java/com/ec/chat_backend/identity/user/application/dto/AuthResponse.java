package com.ec.chat_backend.identity.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String userAccountId;
    private String primaryEmail;
    private String vdspaceEmail;
    private String googleEmail;
    private String displayName;
    private boolean onboardingRequired;
    private String sessionId;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private Instant expiresAt;
    private Instant scheduledDeletionAt;
}
