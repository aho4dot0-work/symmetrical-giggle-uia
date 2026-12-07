package com.ec.chat_backend.communication.messaging.presentation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API response containing attachment identity, media information, and retrieval metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentDto {
    /** Attachment identifier. */
    private String id;
    /** Attachment category name. */
    private String type;
    /** MIME media type. */
    private String mediaType;
    /** Attachment retrieval URL. */
    private String url;
    /** Optional thumbnail URL. */
    private String thumbnailUrl;
    /** Display file name. */
    private String fileName;
    /** Attachment size in bytes, when known. */
    private Long fileSize;
}
