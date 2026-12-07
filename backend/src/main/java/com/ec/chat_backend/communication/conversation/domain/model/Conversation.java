package com.ec.chat_backend.communication.conversation.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    private String id;
    private ConversationType type; // DIRECT or GROUP
    private String name;
    private String description;
    private String avatarUrl;
    private String wallpaperUrl;
    private String createdById;
    private Instant createdAt;
    private Instant updatedAt;
    private List<ConversationParticipant> participants;

    public Conversation(ConversationType type, String name, String description, String avatarUrl, String createdById) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.type = type;
        this.name = name;
        this.description = description;
        this.avatarUrl = avatarUrl;
        this.createdById = createdById;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.participants = new ArrayList<>();
    }

    public void addParticipant(ConversationParticipant participant) {
        if (this.participants == null) {
            this.participants = new ArrayList<>();
        }
        this.participants.add(participant);
    }

    public void removeParticipant(String userId) {
        if (this.participants != null) {
            this.participants.removeIf(p -> p.getUserId().equals(userId));
        }
    }

    public boolean hasParticipant(String userId) {
        if (this.participants == null) {
            return false;
        }
        return this.participants.stream().anyMatch(p -> p.getUserId().equals(userId));
    }

    public boolean isCurrentlyParticipant(String userId) {
        if (this.participants == null) {
            return false;
        }
        return this.participants.stream().anyMatch(p -> p.getUserId().equals(userId) && p.isActive());
    }

    public ConversationParticipant findParticipant(String userId) {
        if (this.participants == null) {
            return null;
        }
        return this.participants.stream()
                .filter(p -> p.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }

    public int getParticipantCount() {
        return this.participants == null ? 0 : this.participants.size();
    }
}
