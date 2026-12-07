package com.app.chatapp.conversation.domain.model;

import java.util.List;

public class Conversation {
    private final String id;
    private final String title;
    private final String avatarUrl;
    private final String wallpaperUrl;
    private final String lastMessage;
    private final long updatedAt;
    private final int unreadCount;
    private final String type; // DIRECT, GROUP
    private final boolean isOnline;
    private final String lastMessageStatus; // SENT, DELIVERED, READ
    private final List<Participant> participants;

    public static class Participant {
        private final String userId;
        private final String displayName;
        private final String avatarUrl;
        private final boolean online;
        private final String status;
        private final boolean friend;

        public Participant(String userId, String displayName, String avatarUrl, boolean online, String status, boolean friend) {
            this.userId = userId;
            this.displayName = displayName;
            this.avatarUrl = avatarUrl;
            this.online = online;
            this.status = status;
            this.friend = friend;
        }

        public String getUserId() { return userId; }
        public String getDisplayName() { return displayName; }
        public String getAvatarUrl() { return avatarUrl; }
        public boolean isOnline() { return online; }
        public String getStatus() { return status; }
        public boolean isFriend() { return friend; }
    }

    public Conversation(String id, String title, String avatarUrl, String wallpaperUrl, String lastMessage, long updatedAt, int unreadCount, String type, boolean isOnline, String lastMessageStatus, List<Participant> participants) {
        this.id = id;
        this.title = title;
        this.avatarUrl = avatarUrl;
        this.wallpaperUrl = wallpaperUrl;
        this.lastMessage = lastMessage;
        this.updatedAt = updatedAt;
        this.unreadCount = unreadCount;
        this.type = type;
        this.isOnline = isOnline;
        this.lastMessageStatus = lastMessageStatus;
        this.participants = participants;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getWallpaperUrl() { return wallpaperUrl; }
    public String getLastMessage() { return lastMessage; }
    public long getUpdatedAt() { return updatedAt; }
    public int getUnreadCount() { return unreadCount; }
    public String getType() { return type; }
    public boolean isOnline() { return isOnline; }
    public String getLastMessageStatus() { return lastMessageStatus; }
    public List<Participant> getParticipants() { return participants; }
}
