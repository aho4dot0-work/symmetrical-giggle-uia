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

@Entity
@Table(name = "conversation_participants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConversationParticipantEntity {
    @Id
    private String id;

    @Column(name = "conversation_id", nullable = false, length = 32)
    private String conversationId;

    @Column(name = "user_id", nullable = false, length = 32)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private ParticipantRole role;

    @Column(name = "joined_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant joinedAt;

    @Column(name = "left_at", columnDefinition = "TIMESTAMPTZ")
    private Instant leftAt;
}
