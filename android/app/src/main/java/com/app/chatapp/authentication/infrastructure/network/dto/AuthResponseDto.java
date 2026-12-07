package com.app.chatapp.authentication.infrastructure.network.dto;

public class AuthResponseDto {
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
    private String expiresAt;
    private String scheduledDeletionAt;

    public AuthResponseDto() {
    }

    public String getUserAccountId() {
        return userAccountId;
    }

    public String getPrimaryEmail() {
        return primaryEmail;
    }

    public String getVdspaceEmail() {
        return vdspaceEmail;
    }

    public String getGoogleEmail() {
        return googleEmail;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isOnboardingRequired() {
        return onboardingRequired;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public String getExpiresAt() {
        return expiresAt;
    }

    public String getScheduledDeletionAt() {
        return scheduledDeletionAt;
    }
}
