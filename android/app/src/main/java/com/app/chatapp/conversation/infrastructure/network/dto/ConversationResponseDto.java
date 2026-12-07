package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ConversationResponseDto {
    @SerializedName("id")
    private String id;
    
    @SerializedName("type")
    private String type;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("avatarUrl")
    private String avatarUrl;

    @SerializedName("wallpaperUrl")
    private String wallpaperUrl;
    
    @SerializedName("createdById")
    private String createdById;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    @SerializedName("updatedAt")
    private String updatedAt;
    
    @SerializedName("participantCount")
    private int participantCount;
    
    @SerializedName("lastMessage")
    private MessageResponseDto lastMessage;
    
    @SerializedName("unreadCount")
    private int unreadCount;
    
    @SerializedName("participants")
    private List<ParticipantResponseDto> participants;

    public String getId() { return id; }
    public String getType() { return type; }
    public String getName() { return name; }
    public String getTitle() { return name; } // Alias for title
    public String getDescription() { return description; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getWallpaperUrl() { return wallpaperUrl; }
    public String getCreatedById() { return createdById; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public int getParticipantCount() { return participantCount; }
    public MessageResponseDto getLastMessage() { return lastMessage; }
    public int getUnreadCount() { return unreadCount; }
    public List<ParticipantResponseDto> getParticipants() { return participants; }

    public String getLastMessageStatus() {
        return lastMessage != null ? lastMessage.getStatus() : null;
    }

    public boolean isOnline() {
        // This is typically derived from participants in the repository
        return false;
    }
}
