package com.ec.chat_backend.communication.conversation.presentation;

/**
 * API representation of a conversation participant and selected profile attributes.
 */
public class ParticipantDto {
    /** Account identifier of the participant. */
    private String userId;
    /** Display name exposed to the conversation viewer. */
    private String displayName;
    /** Optional participant avatar URL. */
    private String avatarUrl;
    /** Whether the participant is currently reported online. */
    private boolean online;
    /** Account status name included in the response. */
    private String status;
    /** Whether the participant is connected to the requesting account. */
    private boolean friend;

    /** Creates an empty DTO for serialization frameworks. */
    public ParticipantDto() {}

    /**
     * Creates a participant DTO with the selected profile and relationship values.
     * @param userId participant account identifier
     * @param displayName participant display name
     * @param avatarUrl optional avatar URL
     * @param online whether the participant is online
     * @param status account status name
     * @param friend whether the participant is a friend of the requesting account
     */
    public ParticipantDto(String userId, String displayName, String avatarUrl, boolean online, String status, boolean friend) {
        this.userId = userId;
        this.displayName = displayName;
        this.avatarUrl = avatarUrl;
        this.online = online;
        this.status = status;
        this.friend = friend;
    }

    /** @return participant account identifier */
    public String getUserId() { return userId; }
    /** @param userId participant account identifier */
    public void setUserId(String userId) { this.userId = userId; }

    /** @return participant display name */
    public String getDisplayName() { return displayName; }
    /** @param displayName participant display name */
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    /** @return optional avatar URL */
    public String getAvatarUrl() { return avatarUrl; }
    /** @param avatarUrl optional avatar URL */
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    /** @return whether the participant is online */
    public boolean isOnline() { return online; }
    /** @param online whether the participant is online */
    public void setOnline(boolean online) { this.online = online; }

    /** @return account status name */
    public String getStatus() { return status; }
    /** @param status account status name */
    public void setStatus(String status) { this.status = status; }

    /** @return whether the participant is a friend */
    public boolean isFriend() { return friend; }
    /** @param friend whether the participant is a friend */
    public void setFriend(boolean friend) { this.friend = friend; }
}
