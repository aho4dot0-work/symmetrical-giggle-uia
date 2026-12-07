package com.ec.chat_backend.communication.messaging.presentation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.List;

/**
 * API response representing a message and its optional reply, attachment, and reaction data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    /** Message identifier. */
    private String id;
    /** Identifier of the containing conversation. */
    private String conversationId;
    /** Identifier of the account that sent the message. */
    private String senderId;
    /** Message text, or the deletion placeholder for a soft-deleted message. */
    private String content;
    /** Client-generated idempotency key. */
    private String clientMessageId;
    /** Aggregate message status name. */
    private String status;
    /** Message creation timestamp. */
    private Instant createdAt;
    /** Most recent edit timestamp, when edited. */
    private Instant editedAt;
    /** Identifier of the most recent editor. */
    private String editedBy;
    /** Soft-deletion timestamp, when deleted. */
    private Instant deletedAt;
    /** Identifier of the account that deleted the message. */
    private String deletedBy;
    /** Identifier of the message being replied to. */
    private String replyToId;
    /** Optional nested representation of the replied-to message. */
    private MessageDto replyTo;
    /** Attachments associated with the message. */
    private List<AttachmentDto> attachments;
    /** Reactions associated with the message. */
    private List<ReactionDto> reactions;
}
