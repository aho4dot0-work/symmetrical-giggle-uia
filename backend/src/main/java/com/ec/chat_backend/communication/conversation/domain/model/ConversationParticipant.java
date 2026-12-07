package com.ec.chat_backend.communication.conversation.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationParticipant {
    private String id;
    private String conversationId;
    private String userId;
    private ParticipantRole role;
    private Instant joinedAt;
    private Instant leftAt;

    public ConversationParticipant(String conversationId, String userId, ParticipantRole role) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.conversationId = conversationId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = Instant.now();
    }

    public boolean isActive() {
        return this.leftAt == null;
    }

    public void leave() {
        this.leftAt = Instant.now();
    }

    public void rejoin() {
        this.leftAt = null;
    }
}
