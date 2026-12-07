package com.ec.chat_backend.communication.messaging.domain.model;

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
 * Domain aggregate representing a message sent within a conversation.
 *
 * <p>The aggregate tracks edit and deletion metadata, reply linkage, delivery state,
 * attachments, and reactions.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    /** Unique identifier of the message. */
    private String id;
    /** Identifier of the conversation containing the message. */
    private String conversationId;
    /** Identifier of the account that sent the message. */
    private String senderId;
    /** Text content of the message; may be empty for attachment-only messages. */
    private String content;
    /** Client-generated identifier used to make message submission idempotent. */
    private String clientMessageId;
    /** Aggregate delivery state of the message. */
    private MessageStatus status;
    /** Time at which the message was created. */
    private Instant createdAt;
    /** Time of the most recent edit, or null when never edited. */
    private Instant editedAt;
    /** Identifier of the account that most recently edited the message. */
    private String editedBy;
    /** Time at which the message was marked as deleted, or null while active. */
    private Instant deletedAt;
    /** Identifier of the account that marked the message as deleted. */
    private String deletedBy;
    /** Identifier of the message being replied to, when present. */
    private String replyToId;
    /** Version counter incremented by edit and delete operations. */
    private Integer version;
    /** Attachments associated with the message. */
    @Builder.Default
    private List<Attachment> attachments = new ArrayList<>();
    @Builder.Default
    private List<Attachment> attachments = new ArrayList<>();
    /** Reactions associated with the message. */
    @Builder.Default
    private List<MessageReaction> reactions = new ArrayList<>();
    @Builder.Default
    private List<MessageReaction> reactions = new ArrayList<>();

    /**
     * Creates a new message with a generated identifier and initial sent state.
     * @param conversationId identifier of the target conversation
     * @param senderId identifier of the sending account
     * @param content message text, which may be empty for attachment-only messages
     * @param clientMessageId client-generated idempotency identifier
     */
    public Message(String conversationId, String senderId, String content, String clientMessageId) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.clientMessageId = clientMessageId;
        this.status = MessageStatus.SENT;
        this.createdAt = Instant.now();
        this.version = 0;
        this.attachments = new ArrayList<>();
    }

    /**
     * Replaces the message content and records the editor and edit timestamp.
     * @param newContent replacement message content
     * @param editorId account identifier of the editor
     * @throws IllegalStateException when the message has already been deleted
     */
    public void edit(String newContent, String editorId) {
        if (this.isDeleted()) {
            throw new IllegalStateException("Cannot edit a deleted message");
        }
        this.content = newContent;
        this.editedAt = Instant.now();
        this.editedBy = editorId;
        this.version = (this.version != null ? this.version : 0) + 1;
    }

    /**
     * Marks the message as deleted and records the deleting account and timestamp.
     * @param deleterId account identifier of the user deleting the message
     * @param reason deletion reason supplied by the caller
     */
    public void delete(String deleterId, String reason) {
        this.deletedAt = Instant.now();
        this.deletedBy = deleterId;
        this.version = (this.version != null ? this.version : 0) + 1;
    }

    /** @return {@code true} when a deletion timestamp has been recorded */
    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    /** Advances the aggregate status from sent to delivered when applicable. */
    public void markAsDelivered() {
        if (this.status == MessageStatus.SENT) {
            this.status = MessageStatus.DELIVERED;
        }
    }

    /** Sets the aggregate status to read. */
    public void markAsRead() {
        this.status = MessageStatus.READ;
    }
}
