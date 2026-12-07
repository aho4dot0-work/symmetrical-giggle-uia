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

/**
 * Domain aggregate representing a direct, group, or workspace conversation.
 *
 * <p>The aggregate tracks conversation metadata and the participant records used
 * to evaluate membership and active participation.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    /** Unique identifier of the conversation. */
    private String id;
    /** Conversation category, such as direct, group, or workspace. */
    private ConversationType type;
    private ConversationType type; // DIRECT or GROUP
    /** Optional display name, primarily used for named group conversations. */
    private String name;
    /** Optional conversation description. */
    private String description;
    /** Optional URL of the conversation avatar. */
    private String avatarUrl;
    /** Optional URL of the conversation wallpaper. */
    private String wallpaperUrl;
    /** Identifier of the account that created the conversation. */
    private String createdById;
    /** Time at which the conversation was created. */
    private Instant createdAt;
    /** Time of the most recent conversation activity tracked by the aggregate. */
    private Instant updatedAt;
    /** Participant membership records associated with the conversation. */
    private List<ConversationParticipant> participants;

    /**
     * Creates a conversation with generated identity and creation timestamps.
     * @param type category of the conversation
     * @param name optional display name
     * @param description optional description
     * @param avatarUrl optional conversation avatar URL
     * @param createdById identifier of the account creating the conversation
     */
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

    /**
     * Adds a participant record, initializing the collection when necessary.
     * @param participant participant membership record to add
     */
    public void addParticipant(ConversationParticipant participant) {
        if (this.participants == null) {
            this.participants = new ArrayList<>();
        }
        this.participants.add(participant);
    }

    /**
     * Removes every participant record matching the supplied account identifier.
     * @param userId identifier of the account to remove
     */
    public void removeParticipant(String userId) {
        if (this.participants != null) {
            this.participants.removeIf(p -> p.getUserId().equals(userId));
        }
    }

    /**
     * Checks whether the account has any participant record in this conversation.
     * @param userId account identifier to find
     * @return {@code true} when a matching participant record exists
     */
    public boolean hasParticipant(String userId) {
        if (this.participants == null) {
            return false;
        }
        return this.participants.stream().anyMatch(p -> p.getUserId().equals(userId));
    }

    /**
     * Checks whether the account has an active participant record.
     * @param userId account identifier to check
     * @return {@code true} when the account is currently an active participant
     */
    public boolean isCurrentlyParticipant(String userId) {
        if (this.participants == null) {
            return false;
        }
        return this.participants.stream().anyMatch(p -> p.getUserId().equals(userId) && p.isActive());
    }

    /**
     * Finds the first participant record for the supplied account identifier.
     * @param userId account identifier to find
     * @return matching participant, or {@code null} when no record exists
     */
    public ConversationParticipant findParticipant(String userId) {
        if (this.participants == null) {
            return null;
        }
        return this.participants.stream()
                .filter(p -> p.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns the number of participant records currently held by the aggregate.
     * @return participant record count, or zero when the collection is null
     */
    public int getParticipantCount() {
        return this.participants == null ? 0 : this.participants.size();
    }
}
