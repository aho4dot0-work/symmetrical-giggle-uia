package com.app.chatapp.authentication.domain.model;

public class AuthTokens {
    private final String userAccountId;
    private final String sessionId;
    private final String accessToken;
    private final String refreshToken;
    private final long expiresAtMillis;

    public AuthTokens(String userAccountId, String sessionId, String accessToken, String refreshToken, long expiresAtMillis) {
        this.userAccountId = userAccountId;
        this.sessionId = sessionId;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAtMillis = expiresAtMillis;
    }

    public String getUserAccountId() {
        return userAccountId;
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

    public long getExpiresAtMillis() {
        return expiresAtMillis;
    }
}
