package com.app.chatapp.relationship.domain.model;

import java.io.Serializable;

public class Friend implements Serializable {
    private final String id;
    private final String userId;
    private final String displayName;
    private final String professionalStatus;
    private final String avatarUrl;
    private final String status;
    private final boolean online;

    public Friend(String id, String userId, String displayName, String professionalStatus, String avatarUrl, String status, boolean online) {
        this.id = id;
        this.userId = userId;
        this.displayName = displayName;
        this.professionalStatus = professionalStatus;
        this.avatarUrl = avatarUrl;
        this.status = status;
        this.online = online;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getDisplayName() { return displayName; }
    public String getProfessionalStatus() { return professionalStatus; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getStatus() { return status; }
    public boolean isOnline() { return online; }
}
