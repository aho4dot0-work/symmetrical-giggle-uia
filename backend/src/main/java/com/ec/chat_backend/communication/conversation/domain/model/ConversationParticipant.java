package com.ec.chat_backend.communication.conversation.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain record describing an account's membership and role in a conversation.
 *
 * <p>A null {@code leftAt} timestamp indicates that the membership is active.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationParticipant {
    /** Unique identifier of this participant membership record. */
    private String id;
    /** Identifier of the conversation containing the membership. */
    private String conversationId;
    /** Identifier of the participating account. */
    private String userId;
    /** Role granted to the participant in the conversation. */
    private ParticipantRole role;
    /** Time at which the participant joined the conversation. */
    private Instant joinedAt;
    /** Time at which the participant left, or null while membership is active. */
    private Instant leftAt;

    /**
     * Creates a membership record with a generated identifier and join timestamp.
     * @param conversationId identifier of the conversation
     * @param userId identifier of the participating account
     * @param role role assigned to the participant
     */
    public ConversationParticipant(String conversationId, String userId, ParticipantRole role) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.conversationId = conversationId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = Instant.now();
    }

    /** @return {@code true} when the participant has not left the conversation */
    public boolean isActive() {
        return this.leftAt == null;
    }

    /** Marks the membership as inactive using the current time. */
    public void leave() {
        this.leftAt = Instant.now();
    }

    /** Reactivates the membership by clearing its leave timestamp. */
    public void rejoin() {
        this.leftAt = null;
    }
}
