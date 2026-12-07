package com.app.chatapp.authentication.domain.model;

public class GoogleSignInResult {
    private final AuthTokens tokens;
    private final boolean onboardingRequired;
    private final String email;
    private final String displayName;

    public GoogleSignInResult(AuthTokens tokens, boolean onboardingRequired, String email, String displayName) {
        this.tokens = tokens;
        this.onboardingRequired = onboardingRequired;
        this.email = email;
        this.displayName = displayName;
    }

    public AuthTokens getTokens() {
        return tokens;
    }

    public boolean isOnboardingRequired() {
        return onboardingRequired;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }
}
