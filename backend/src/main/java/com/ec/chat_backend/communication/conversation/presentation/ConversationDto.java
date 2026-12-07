package com.ec.chat_backend.communication.conversation.presentation;

import com.ec.chat_backend.communication.messaging.presentation.MessageDto;
import java.time.Instant;
import java.util.List;

/**
 * API response containing conversation metadata and optional activity summaries.
 */
public class ConversationDto {
    /** Conversation identifier. */
    private String id;
    /** Conversation category name. */
    private String type;
    /** Optional conversation display name. */
    private String name;
    /** Optional conversation description. */
    private String description;
    /** Optional avatar URL. */
    private String avatarUrl;
    /** Optional wallpaper URL. */
    private String wallpaperUrl;
    /** Identifier of the account that created the conversation. */
    private String createdById;
    /** Conversation creation timestamp. */
    private Instant createdAt;
    /** Timestamp of the latest tracked conversation update. */
    private Instant updatedAt;
    /** Number of participant records in the conversation. */
    private int participantCount;
    /** Latest message summary, when the conversation contains a message. */
    private MessageDto lastMessage;
    /** Number of unread messages for the requesting account. */
    private int unreadCount;
    /** Participant profile summaries included in the response. */
    private List<ParticipantDto> participants;

    /** Creates an empty DTO for serialization frameworks. */
    public ConversationDto() {}

    /**
     * Creates a conversation DTO with its core metadata.
     * @param id conversation identifier
     * @param type conversation category name
     * @param name optional display name
     * @param description optional description
     * @param avatarUrl optional avatar URL
     * @param createdById creator account identifier
     * @param createdAt creation timestamp
     * @param updatedAt latest tracked update timestamp
     * @param participantCount number of participant records
     */
    public ConversationDto(String id, String type, String name, String description, String avatarUrl, String createdById, Instant createdAt, Instant updatedAt, int participantCount) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.description = description;
        this.avatarUrl = avatarUrl;
        this.createdById = createdById;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.participantCount = participantCount;
    }

    /** @return conversation identifier */
    public String getId() { return id; }
    /** @param id conversation identifier */
    public void setId(String id) { this.id = id; }

    /** @return conversation category name */
    public String getType() { return type; }
    /** @param type conversation category name */
    public void setType(String type) { this.type = type; }

    /** @return optional display name */
    public String getName() { return name; }
    /** @param name optional display name */
    public void setName(String name) { this.name = name; }

    /** @return optional conversation description */
    public String getDescription() { return description; }
    /** @param description optional conversation description */
    public void setDescription(String description) { this.description = description; }

    /** @return optional avatar URL */
    public String getAvatarUrl() { return avatarUrl; }
    /** @param avatarUrl optional avatar URL */
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    /** @return optional wallpaper URL */
    public String getWallpaperUrl() { return wallpaperUrl; }
    /** @param wallpaperUrl optional wallpaper URL */
    public void setWallpaperUrl(String wallpaperUrl) { this.wallpaperUrl = wallpaperUrl; }

    /** @return creator account identifier */
    public String getCreatedById() { return createdById; }
    /** @param createdById creator account identifier */
    public void setCreatedById(String createdById) { this.createdById = createdById; }

    /** @return creation timestamp */
    public Instant getCreatedAt() { return createdAt; }
    /** @param createdAt creation timestamp */
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    /** @return latest tracked update timestamp */
    public Instant getUpdatedAt() { return updatedAt; }
    /** @param updatedAt latest tracked update timestamp */
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    /** @return number of participant records */
    public int getParticipantCount() { return participantCount; }
    /** @param participantCount number of participant records */
    public void setParticipantCount(int participantCount) { this.participantCount = participantCount; }

    /** @return latest message summary */
    public MessageDto getLastMessage() { return lastMessage; }
    /** @param lastMessage latest message summary */
    public void setLastMessage(MessageDto lastMessage) { this.lastMessage = lastMessage; }

    /** @return unread message count */
    public int getUnreadCount() { return unreadCount; }
    /** @param unreadCount unread message count */
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }

    /** @return participant profile summaries */
    public List<ParticipantDto> getParticipants() { return participants; }
    /** @param participants participant profile summaries */
    public void setParticipants(List<ParticipantDto> participants) { this.participants = participants; }
}
