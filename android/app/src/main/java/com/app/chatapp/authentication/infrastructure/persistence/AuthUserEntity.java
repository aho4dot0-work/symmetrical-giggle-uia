package com.app.chatapp.authentication.infrastructure.persistence;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "auth_user")
public class AuthUserEntity {
    @PrimaryKey
    @NonNull
    private final String userId;

    private final String email;
    private final String vdspaceEmail;
    private final String googleEmail;
    private final String displayName;
    private final String sessionId;
    private final long cachedAtMillis;

    public AuthUserEntity(@NonNull String userId, String email, String vdspaceEmail, String googleEmail, String displayName, String sessionId, long cachedAtMillis) {
        this.userId = userId;
        this.email = email;
        this.vdspaceEmail = vdspaceEmail;
        this.googleEmail = googleEmail;
        this.displayName = displayName;
        this.sessionId = sessionId;
        this.cachedAtMillis = cachedAtMillis;
    }

    @NonNull
    public String getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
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

    public String getSessionId() {
        return sessionId;
    }

    public long getCachedAtMillis() {
        return cachedAtMillis;
    }
}
