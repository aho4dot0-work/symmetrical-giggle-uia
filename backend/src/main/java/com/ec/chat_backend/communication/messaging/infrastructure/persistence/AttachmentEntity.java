package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import com.ec.chat_backend.communication.messaging.domain.model.AttachmentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

/**
 * JPA entity mapped to the {@code message_attachments} table.
 */
@Entity
@Table(name = "message_attachments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentEntity {
    /** Primary key of the attachment row. */
    @Id
    private String id;

    /** Message aggregate that owns this attachment. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    private MessageEntity message;

    /** Attachment category persisted by enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private AttachmentType type;

    /** Optional MIME media type. */
    @Column(name = "media_type", length = 100)
    private String mediaType;

    /** Required storage or retrieval URL for the attachment. */
    @Column(name = "url", nullable = false, columnDefinition = "TEXT")
    private String url;

    /** Optional preview-image URL. */
    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    /** Optional display file name. */
    @Column(name = "file_name", length = 255)
    private String fileName;

    /** Optional file size in bytes. */
    @Column(name = "file_size")
    private Long fileSize;

    /** Timestamp at which the attachment row was created. */
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;

    /**
     * Returns the identifier of the owning message without exposing the entity relation.
     * @return owning message identifier, or null when no message is associated
     */
    public String getMessageId() {
        return message != null ? message.getId() : null;
    }
}
