package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code message_reactions} table.
 *
 * <p>The message and user identifiers form the composite primary key.
 */
@Entity
@Table(name = "message_reactions")
@IdClass(MessageReactionEntity.MessageReactionId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageReactionEntity {

    /** Identifier of the reacted-to message and first part of the composite key. */
    @Id
    @Column(name = "message_id", length = 32)
    private String messageId;

    /** Identifier of the reacting account and second part of the composite key. */
    @Id
    @Column(name = "user_id", length = 32)
    private String userId;

    /** Reaction token or emoji value. */
    @Column(name = "reaction", nullable = false)
    private String reaction;

    /** Timestamp at which the reaction was recorded. */
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;

    /** Read-only relation to the message referenced by the composite key. */
    @ManyToOne
    @JoinColumn(name = "message_id", insertable = false, updatable = false)
    private MessageEntity message;

    /**
     * Serializable composite identifier for a message-reaction row.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class MessageReactionId implements Serializable {
        /** Message identifier component of the composite key. */
        private String messageId;
        /** Reacting account identifier component of the composite key. */
        private String userId;
    }
}
