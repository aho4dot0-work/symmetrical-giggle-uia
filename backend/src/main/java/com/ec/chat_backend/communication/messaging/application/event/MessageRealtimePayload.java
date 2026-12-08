package com.ec.chat_backend.communication.messaging.application.event;

import com.ec.chat_backend.communication.messaging.domain.model.Attachment;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import java.time.Instant;
import java.util.List;

/**
 * Stable transport representation of a message for real-time clients.
 *
 * <p>This contract deliberately exposes selected message fields rather than serializing
 * the domain aggregate or persistence implementation directly.
 *
 * @param id message identifier
 * @param conversationId containing conversation identifier
 * @param senderId sending account identifier
 * @param content message content
 * @param clientMessageId client-generated idempotency key
 * @param status aggregate delivery status
 * @param createdAt message creation timestamp
 * @param editedAt most recent edit timestamp
 * @param editedBy account that most recently edited the message
 * @param deletedAt soft-deletion timestamp
 * @param deletedBy account that deleted the message
 * @param replyToId replied-to message identifier
 * @param version aggregate version
 * @param attachments attachment representations
 */
public record MessageRealtimePayload(
        String id,
        String conversationId,
        String senderId,
        String content,
        String clientMessageId,
        String status,
        Instant createdAt,
        Instant editedAt,
        String editedBy,
        Instant deletedAt,
        String deletedBy,
        String replyToId,
        Integer version,
        List<AttachmentPayload> attachments) {

    /**
     * Maps a message aggregate into the public real-time transport contract.
     *
     * @param message persisted message aggregate
     * @return immutable payload safe for WebSocket serialization
     */
    public static MessageRealtimePayload from(Message message) {
        List<AttachmentPayload> attachmentPayloads = message.getAttachments() == null
                ? List.of()
                : message.getAttachments().stream().map(AttachmentPayload::from).toList();
        return new MessageRealtimePayload(
                message.getId(),
                message.getConversationId(),
                message.getSenderId(),
                message.isDeleted() ? "This message was deleted" : message.getContent(),
                message.getClientMessageId(),
                message.getStatus() == null ? null : message.getStatus().name(),
                message.getCreatedAt(),
                message.getEditedAt(),
                message.getEditedBy(),
                message.getDeletedAt(),
                message.getDeletedBy(),
                message.getReplyToId(),
                message.getVersion(),
                attachmentPayloads);
    }

    /**
     * Public transport representation of one message attachment.
     *
     * @param id attachment identifier
     * @param type attachment category
     * @param mediaType MIME media type
     * @param url attachment retrieval URL
     * @param thumbnailUrl optional preview URL
     * @param fileName display file name
     * @param fileSize attachment size in bytes
     */
    public record AttachmentPayload(
            String id,
            String type,
            String mediaType,
            String url,
            String thumbnailUrl,
            String fileName,
            Long fileSize) {

        /**
         * Maps a domain attachment to its transport representation.
         *
         * @param attachment domain attachment
         * @return immutable attachment payload
         */
        public static AttachmentPayload from(Attachment attachment) {
            return new AttachmentPayload(
                    attachment.getId(),
                    attachment.getType() == null ? null : attachment.getType().name(),
                    attachment.getMediaType(),
                    attachment.getUrl(),
                    attachment.getThumbnailUrl(),
                    attachment.getFileName(),
                    attachment.getFileSize());
        }
    }
}
