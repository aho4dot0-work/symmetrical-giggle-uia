package com.ec.chat_backend.communication.messaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain value describing a file or media attachment associated with a message.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attachment {
    /** Unique identifier of the attachment. */
    private String id;
    /** Identifier of the message that owns the attachment. */
    private String messageId;
    /** Application-level attachment category. */
    private AttachmentType type;
    /** MIME media type reported for the attachment. */
    private String mediaType;
    /** Location from which the attachment can be retrieved. */
    private String url;
    /** Optional preview image location. */
    private String thumbnailUrl;
    /** Original or display file name. */
    private String fileName;
    /** Attachment size in bytes when known. */
    private Long fileSize;
    /** Time at which the attachment domain object was created. */
    private Instant createdAt;

    /**
     * Creates an attachment, generating an identifier when one is not supplied.
     * @param id optional attachment identifier
     * @param type attachment category
     * @param mediaType MIME media type
     * @param url attachment location
     * @param thumbnailUrl optional thumbnail location
     * @param fileName display file name
     * @param fileSize attachment size in bytes, when known
     */
    public Attachment(String id, AttachmentType type, String mediaType, String url, String thumbnailUrl, String fileName, Long fileSize) {
        this.id = id != null ? id : UUID.randomUUID().toString().replace("-", "");
        this.type = type;
        this.mediaType = mediaType;
        this.url = url;
        this.thumbnailUrl = thumbnailUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.createdAt = Instant.now();
    }

    /**
     * Creates an attachment with a generated identifier.
     * @param type attachment category
     * @param mediaType MIME media type
     * @param url attachment location
     * @param thumbnailUrl optional thumbnail location
     * @param fileName display file name
     * @param fileSize attachment size in bytes, when known
     */
    public Attachment(AttachmentType type, String mediaType, String url, String thumbnailUrl, String fileName, Long fileSize) {
        this(null, type, mediaType, url, thumbnailUrl, fileName, fileSize);
    }
}
