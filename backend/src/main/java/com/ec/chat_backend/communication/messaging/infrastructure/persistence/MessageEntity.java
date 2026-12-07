package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import com.ec.chat_backend.communication.messaging.domain.model.MessageStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.JoinColumn;

/**
 * JPA entity mapped to the {@code messages} table.
 *
 * <p>Attachments and reactions are persisted as child collections with cascading
 * lifecycle operations.
 */
@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageEntity {
    /** Primary key of the message row. */
    @Id
    private String id;

    /** Identifier of the containing conversation. */
    @Column(name = "conversation_id", nullable = false, length = 32)
    private String conversationId;

    /** Identifier of the account that sent the message. */
    @Column(name = "sender_id", nullable = false, length = 32)
    private String senderId;

    /** Text content stored for the message. */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /** Client-generated idempotency key scoped to the sender. */
    @Column(name = "client_message_id", nullable = false, length = 255)
    private String clientMessageId;

    /** Aggregate message state persisted by enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MessageStatus status;

    /** Message creation timestamp. */
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;

    /** Most recent edit timestamp, when edited. */
    @Column(name = "edited_at", columnDefinition = "TIMESTAMPTZ")
    private Instant editedAt;

    /** Account identifier of the most recent editor. */
    @Column(name = "edited_by", length = 32)
    private String editedBy;

    /** Soft-deletion timestamp, when deleted. */
    @Column(name = "deleted_at", columnDefinition = "TIMESTAMPTZ")
    private Instant deletedAt;

    /** Account identifier that soft-deleted the message. */
    @Column(name = "deleted_by", length = 32)
    private String deletedBy;

    /** Identifier of the message being replied to, when present. */
    @Column(name = "reply_to_id", length = 32)
    private String replyToId;

    /** Optimistic version value maintained by the message aggregate. */
    @Column(name = "version")
    private Integer version;

    /** Attachment rows owned by this message. */
    @OneToMany(mappedBy = "message", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AttachmentEntity> attachments;

    /** Reaction rows owned by this message. */
    @OneToMany(mappedBy = "message", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MessageReactionEntity> reactions;
}
