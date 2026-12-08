package com.app.chatapp.conversation.domain.model;

import java.util.List;

/**
 * Represents conversation data used by the conversation feature.
 */
public class Conversation {
    /**
     * stable identifier.
     */
    private final String id;
    /**
     * conversation display title.
     */
    private final String title;
    /**
     * conversation or participant avatar URL.
     */
    private final String avatarUrl;
    /**
     * conversation wallpaper URL.
     */
    private final String wallpaperUrl;
    /**
     * latest message preview.
     */
    private final String lastMessage;
    /**
     * last activity timestamp.
     */
    private final long updatedAt;
    /**
     * number of unread messages.
     */
    private final int unreadCount;
    /**
     * attachment or conversation category.
     */
    private final String type; // DIRECT, GROUP
    /**
     * whether the participant is currently online.
     */
    private final boolean isOnline;
    /**
     * delivery status of the latest message.
     */
    private final String lastMessageStatus; // SENT, DELIVERED, READ
    /**
     * conversation participants.
     */
    private final List<Participant> participants;

    /**
     * Represents a member and their presence state within a conversation.
     */
    public static class Participant {
        /**
         * account identifier.
         */
        private final String userId;
        /**
         * participant display name.
         */
        private final String displayName;
        /**
         * conversation or participant avatar URL.
         */
        private final String avatarUrl;
        /**
         * whether the participant is online.
         */
        private final boolean online;
        /**
         * participant membership status.
         */
        private final String status;
        /**
         * whether the participant is a friend.
         */
        private final boolean friend;

        /**
         * Creates a conversation participant using the supplied values.
         *
         * @param userId participant account identifier
         *
         * @param displayName participant display name
         *
         * @param avatarUrl avatar URL
         *
         * @param online online presence state
         *
         * @param status membership or delivery status
         *
         * @param friend friend relationship state
         */
        public Participant(String userId, String displayName, String avatarUrl, boolean online, String status, boolean friend) {
            this.userId = userId;
            this.displayName = displayName;
            this.avatarUrl = avatarUrl;
            this.online = online;
            this.status = status;
            this.friend = friend;
        }

        /**
         * Returns account identifier.
         *
         * @return account identifier.
         */
        public String getUserId() { return userId; }
        /**
         * Returns participant display name.
         *
         * @return participant display name.
         */
        public String getDisplayName() { return displayName; }
        /**
         * Returns conversation or participant avatar URL.
         *
         * @return conversation or participant avatar URL.
         */
        public String getAvatarUrl() { return avatarUrl; }
        /**
         * Returns whether the participant is online.
         *
         * @return whether the participant is online.
         */
        public boolean isOnline() { return online; }
        /**
         * Returns participant membership status.
         *
         * @return participant membership status.
         */
        public String getStatus() { return status; }
        /**
         * Returns whether the participant is a friend.
         *
         * @return whether the participant is a friend.
         */
        public boolean isFriend() { return friend; }
    }

    /**
     * Creates a conversation model using the supplied values.
     *
     * @param id stable model identifier
     *
     * @param title conversation title
     *
     * @param avatarUrl avatar URL
     *
     * @param wallpaperUrl wallpaper URL
     *
     * @param lastMessage latest message preview
     *
     * @param updatedAt last activity timestamp
     *
     * @param unreadCount unread message count
     *
     * @param type model category
     *
     * @param isOnline online presence state
     *
     * @param lastMessageStatus latest message delivery state
     *
     * @param participants conversation participants
     */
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

    /**
     * Returns stable identifier.
     *
     * @return stable identifier.
     */
    public String getId() { return id; }
    /**
     * Returns conversation display title.
     *
     * @return conversation display title.
     */
    public String getTitle() { return title; }
    /**
     * Returns conversation or participant avatar URL.
     *
     * @return conversation or participant avatar URL.
     */
    public String getAvatarUrl() { return avatarUrl; }
    /**
     * Returns conversation wallpaper URL.
     *
     * @return conversation wallpaper URL.
     */
    public String getWallpaperUrl() { return wallpaperUrl; }
    /**
     * Returns latest message preview.
     *
     * @return latest message preview.
     */
    public String getLastMessage() { return lastMessage; }
    /**
     * Returns last activity timestamp.
     *
     * @return last activity timestamp.
     */
    public long getUpdatedAt() { return updatedAt; }
    /**
     * Returns number of unread messages.
     *
     * @return number of unread messages.
     */
    public int getUnreadCount() { return unreadCount; }
    /**
     * Returns attachment or conversation category.
     *
     * @return attachment or conversation category.
     */
    public String getType() { return type; }
    /**
     * Returns whether the participant is online.
     *
     * @return whether the participant is online.
     */
    public boolean isOnline() { return isOnline; }
    /**
     * Returns delivery status of the latest message.
     *
     * @return delivery status of the latest message.
     */
    public String getLastMessageStatus() { return lastMessageStatus; }
    /**
     * Returns conversation participants.
     *
     * @return conversation participants.
     */
    public List<Participant> getParticipants() { return participants; }
}
