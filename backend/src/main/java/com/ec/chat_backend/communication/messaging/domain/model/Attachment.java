package com.ec.chat_backend.communication.messaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attachment {
    private String id;
    private String messageId;
    private AttachmentType type;
    private String mediaType;
    private String url;
    private String thumbnailUrl;
    private String fileName;
    private Long fileSize;
    private Instant createdAt;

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

    public Attachment(AttachmentType type, String mediaType, String url, String thumbnailUrl, String fileName, Long fileSize) {
        this(null, type, mediaType, url, thumbnailUrl, fileName, fileSize);
    }
}
