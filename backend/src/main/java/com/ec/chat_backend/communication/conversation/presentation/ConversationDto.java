package com.ec.chat_backend.communication.conversation.presentation;

import com.ec.chat_backend.communication.messaging.presentation.MessageDto;
import java.time.Instant;
import java.util.List;

public class ConversationDto {
    private String id;
    private String type;
    private String name;
    private String description;
    private String avatarUrl;
    private String wallpaperUrl;
    private String createdById;
    private Instant createdAt;
    private Instant updatedAt;
    private int participantCount;
    private MessageDto lastMessage;
    private int unreadCount;
    private List<ParticipantDto> participants;

    public ConversationDto() {}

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

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getWallpaperUrl() { return wallpaperUrl; }
    public void setWallpaperUrl(String wallpaperUrl) { this.wallpaperUrl = wallpaperUrl; }

    public String getCreatedById() { return createdById; }
    public void setCreatedById(String createdById) { this.createdById = createdById; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public int getParticipantCount() { return participantCount; }
    public void setParticipantCount(int participantCount) { this.participantCount = participantCount; }

    public MessageDto getLastMessage() { return lastMessage; }
    public void setLastMessage(MessageDto lastMessage) { this.lastMessage = lastMessage; }

    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }

    public List<ParticipantDto> getParticipants() { return participants; }
    public void setParticipants(List<ParticipantDto> participants) { this.participants = participants; }
}
