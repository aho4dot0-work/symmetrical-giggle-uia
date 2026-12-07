package com.app.chatapp.authentication.domain.model;

import java.io.Serializable;

public class UserProfile implements Serializable {
    private final String userId;
    private final String email;
    private final String vdspaceEmail;
    private final String googleEmail;
    private final String username;
    private final String displayName;
    private final String professionalStatus;
    private final String bio;
    private final String phoneNumber;
    private final String location;
    private final String avatarUrl;
    private final boolean emailVerified;
    private final boolean publicProfile;
    private final int projectsCount;
    private final int connectionsCount;
    private final String status;
    private final String scheduledDeletionAt;
    private final String createdAt;
    private boolean online;

    public UserProfile(String userId, String email, String vdspaceEmail, String googleEmail, String username, String displayName, String professionalStatus, String bio, String phoneNumber, String location, String avatarUrl, boolean emailVerified, boolean publicProfile, int projectsCount, int connectionsCount, String status, String scheduledDeletionAt, String createdAt) {
        this.userId = userId;
        this.email = email;
        this.vdspaceEmail = vdspaceEmail;
        this.googleEmail = googleEmail;
        this.username = username;
        this.displayName = displayName;
        this.professionalStatus = professionalStatus;
        this.bio = bio;
        this.phoneNumber = phoneNumber;
        this.location = location;
        this.avatarUrl = avatarUrl;
        this.emailVerified = emailVerified;
        this.publicProfile = publicProfile;
        this.projectsCount = projectsCount;
        this.connectionsCount = connectionsCount;
        this.status = status;
        this.scheduledDeletionAt = scheduledDeletionAt;
        this.createdAt = createdAt;
    }

    public void setOnline(boolean online) { this.online = online; }
    public boolean isOnline() { return online; }

    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getVdspaceEmail() { return vdspaceEmail; }
    public String getGoogleEmail() { return googleEmail; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public String getProfessionalStatus() { return professionalStatus; }
    public String getBio() { return bio; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getLocation() { return location; }
    public String getAvatarUrl() { return avatarUrl; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isPublicProfile() { return publicProfile; }
    public int getProjectsCount() { return projectsCount; }
    public int getConnectionsCount() { return connectionsCount; }
    public String getStatus() { return status; }
    public String getScheduledDeletionAt() { return scheduledDeletionAt; }
    public String getCreatedAt() { return createdAt; }
}
