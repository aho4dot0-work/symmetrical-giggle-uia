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

@Entity
@Table(name = "message_reactions")
@IdClass(MessageReactionEntity.MessageReactionId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageReactionEntity {

    @Id
    @Column(name = "message_id", length = 32)
    private String messageId;

    @Id
    @Column(name = "user_id", length = 32)
    private String userId;

    @Column(name = "reaction", nullable = false)
    private String reaction;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;

    @ManyToOne
    @JoinColumn(name = "message_id", insertable = false, updatable = false)
    private MessageEntity message;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class MessageReactionId implements Serializable {
        private String messageId;
        private String userId;
    }
}
