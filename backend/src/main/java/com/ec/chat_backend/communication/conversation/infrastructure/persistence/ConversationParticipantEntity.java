package com.ec.chat_backend.communication.conversation.infrastructure.persistence;

import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code conversation_participants} membership table.
 */
@Entity
@Table(name = "conversation_participants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConversationParticipantEntity {
    /** Primary key of the membership row. */
    @Id
    private String id;

    /** Identifier of the conversation containing the participant. */
    @Column(name = "conversation_id", nullable = false, length = 32)
    private String conversationId;

    /** Identifier of the participating account. */
    @Column(name = "user_id", nullable = false, length = 32)
    private String userId;

    /** Participant role persisted by enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private ParticipantRole role;

    /** Timestamp at which the participant joined the conversation. */
    @Column(name = "joined_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant joinedAt;

    /** Timestamp at which the participant left, or null while active. */
    @Column(name = "left_at", columnDefinition = "TIMESTAMPTZ")
    private Instant leftAt;
}
