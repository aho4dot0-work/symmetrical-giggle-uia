package com.app.chatapp.authentication.infrastructure.persistence;

import android.content.SharedPreferences;
import com.app.chatapp.authentication.domain.model.AuthTokens;

public class AuthPreferences {
    private static final String KEY_USER_ACCOUNT_ID = "user_account_id";
    private static final String KEY_SESSION_ID = "session_id";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_EXPIRES_AT = "expires_at";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_SCHEDULED_DELETION_AT = "scheduled_deletion_at";

    private final SharedPreferences sharedPreferences;

    public AuthPreferences(SharedPreferences sharedPreferences) {
        this.sharedPreferences = sharedPreferences;
    }

    public void setThemeMode(int mode) {
        sharedPreferences.edit().putInt(KEY_THEME_MODE, mode).apply();
    }

    public int getThemeMode() {
        // Default to MODE_NIGHT_FOLLOW_SYSTEM ( -1 )
        return sharedPreferences.getInt(KEY_THEME_MODE, -1);
    }

    public void storeAuthTokens(AuthTokens tokens) {
        sharedPreferences.edit()
                .putString(KEY_USER_ACCOUNT_ID, tokens.getUserAccountId())
                .putString(KEY_SESSION_ID, tokens.getSessionId())
                .putString(KEY_ACCESS_TOKEN, tokens.getAccessToken())
                .putString(KEY_REFRESH_TOKEN, tokens.getRefreshToken())
                .putLong(KEY_EXPIRES_AT, tokens.getExpiresAtMillis())
                .apply();
    }

    public AuthTokens getAuthTokens() {
        String userAccountId = sharedPreferences.getString(KEY_USER_ACCOUNT_ID, null);
        String sessionId = sharedPreferences.getString(KEY_SESSION_ID, null);
        String accessToken = sharedPreferences.getString(KEY_ACCESS_TOKEN, null);
        String refreshToken = sharedPreferences.getString(KEY_REFRESH_TOKEN, null);
        long expiresAtMillis = sharedPreferences.getLong(KEY_EXPIRES_AT, -1);

        if (userAccountId == null || sessionId == null || accessToken == null || refreshToken == null) {
            return null;
        }

        return new AuthTokens(userAccountId, sessionId, accessToken, refreshToken, expiresAtMillis);
    }

    public String getAccessToken() {
        return sharedPreferences.getString(KEY_ACCESS_TOKEN, null);
    }

    public String getRefreshToken() {
        return sharedPreferences.getString(KEY_REFRESH_TOKEN, null);
    }

    public void setScheduledDeletionAt(String timestamp) {
        sharedPreferences.edit().putString(KEY_SCHEDULED_DELETION_AT, timestamp).apply();
    }

    public String getScheduledDeletionAt() {
        return sharedPreferences.getString(KEY_SCHEDULED_DELETION_AT, null);
    }

    public void clearAuthTokens() {
        sharedPreferences.edit()
                .remove(KEY_USER_ACCOUNT_ID)
                .remove(KEY_SESSION_ID)
                .remove(KEY_ACCESS_TOKEN)
                .remove(KEY_REFRESH_TOKEN)
                .remove(KEY_EXPIRES_AT)
                .remove(KEY_SCHEDULED_DELETION_AT)
                .apply();
    }

    public void setOnboardingCompleted(boolean completed) {
        sharedPreferences.edit()
                .putBoolean(KEY_ONBOARDING_COMPLETED, completed)
                .apply();
    }

    public boolean isOnboardingCompleted() {
        return sharedPreferences.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }

    public void registerOnSharedPreferenceChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener);
    }

    public void unregisterOnSharedPreferenceChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener);
    }
}
