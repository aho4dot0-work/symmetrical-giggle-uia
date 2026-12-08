package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import com.ec.chat_backend.communication.messaging.domain.model.AttachmentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Persistence record for an uploaded attachment that has not yet been attached to a message.
 *
 * <p>The record binds the uploaded file metadata to its authenticated owner and limits
 * its lifetime until the attachment is consumed by a message or expires.
 */
@Entity
@Table(name = "pending_attachments")
@Getter
@Setter
@NoArgsConstructor
public class PendingAttachmentEntity {

    /** Server-generated attachment identifier returned to the uploading client. */
    @Id
    private String id;

    /** Account identifier of the authenticated uploader. */
    @Column(name = "owner_id", nullable = false, length = 32)
    private String ownerId;

    /** Attachment category persisted by enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private AttachmentType type;

    /** Detected MIME media type. */
    @Column(name = "media_type", length = 100)
    private String mediaType;

    /** Server-generated retrieval URL. */
    @Column(name = "url", nullable = false, unique = true, columnDefinition = "TEXT")
    private String url;

    /** Sanitized display file name. */
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    /** Uploaded file size in bytes. */
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    /** Time at which the upload was registered. */
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;

    /** Time after which the pending upload can no longer be attached to a message. */
    @Column(name = "expires_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant expiresAt;
}
