package com.ec.chat_backend.communication.messaging.presentation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload describing an attachment to associate with a message.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentRequest {
    /** Optional client-supplied attachment identifier. */
    private String id;
    /** Attachment category name, converted to {@code AttachmentType} by the service. */
    private String type;
    /** MIME media type reported for the attachment. */
    private String mediaType;
    /** Retrieval URL for the attachment. */
    private String url;
    /** Optional preview image URL. */
    private String thumbnailUrl;
    /** Display file name. */
    private String fileName;
    /** Attachment size in bytes, when known. */
    private Long fileSize;
}
