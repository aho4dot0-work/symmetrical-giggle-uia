package com.ec.chat_backend.communication.messaging.application.service;

import com.ec.chat_backend.communication.messaging.domain.model.Attachment;
import com.ec.chat_backend.communication.messaging.domain.model.AttachmentType;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.PendingAttachmentEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.PendingAttachmentJpaRepository;
import com.ec.chat_backend.communication.messaging.presentation.AttachmentRequest;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages ownership and lifecycle transitions for uploaded attachments awaiting message submission.
 *
 * <p>Only an authenticated uploader can attach a pending upload to a message. Attachment
 * metadata is loaded from persistence rather than trusted from the message request.
 */
@Service
public class PendingAttachmentService {

    /** Repository used to persist and lock pending upload records. */
    private final PendingAttachmentJpaRepository pendingAttachmentRepository;

    /** Maximum lifetime of an upload that has not yet been attached to a message. */
    private final Duration retention;

    /**
     * Creates the pending attachment service with its persistence dependency and retention policy.
     *
     * @param pendingAttachmentRepository repository for pending attachment records
     * @param retention maximum lifetime of an unconsumed upload
     */
    public PendingAttachmentService(
            PendingAttachmentJpaRepository pendingAttachmentRepository,
            @Value("${app.storage.orphan-retention:PT24H}") Duration retention) {
        if (retention.isNegative() || retention.isZero()) {
            throw new IllegalArgumentException("Pending attachment retention must be positive");
        }
        this.pendingAttachmentRepository = pendingAttachmentRepository;
        this.retention = retention;
    }

    /**
     * Registers a completed upload as pending and binds it to the authenticated uploader.
     *
     * @param ownerId authenticated uploader account identifier
     * @param id server-generated attachment identifier
     * @param type attachment category
     * @param mediaType detected MIME media type
     * @param url server-generated retrieval URL
     * @param fileName sanitized display file name
     * @param fileSize uploaded file size in bytes
     * @return persisted pending attachment metadata
     */
    @Transactional
    public PendingAttachmentEntity registerUpload(
            String ownerId,
            String id,
            AttachmentType type,
            String mediaType,
            String url,
            String fileName,
            long fileSize) {
        if (ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("An authenticated uploader is required");
        }

        Instant now = Instant.now();
        PendingAttachmentEntity pending = new PendingAttachmentEntity();
        pending.setId(id);
        pending.setOwnerId(ownerId);
        pending.setType(type);
        pending.setMediaType(mediaType);
        pending.setUrl(url);
        pending.setFileName(fileName);
        pending.setFileSize(fileSize);
        pending.setCreatedAt(now);
        pending.setExpiresAt(now.plus(retention));
        return pendingAttachmentRepository.save(pending);
    }

    /**
     * Claims pending uploads for a message and returns their persisted metadata.
     *
     * <p>All requested identifiers must be unique, owned by the sender, and unexpired.
     * The rows are locked and deleted in the caller's transaction so a failed message
     * submission rolls the claim back together with message persistence.
     *
     * @param ownerId authenticated sender account identifier
     * @param requests attachment references supplied with the message
     * @return domain attachments created exclusively from persisted upload metadata
     * @throws IllegalArgumentException if any upload is missing, expired, duplicated, or not owned by the sender
     */
    @Transactional
    public List<Attachment> claimForMessage(String ownerId, List<AttachmentRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }

        List<String> attachmentIds = requests.stream()
                .map(AttachmentRequest::getId)
                .toList();
        Set<String> uniqueIds = new HashSet<>(attachmentIds);
        if (uniqueIds.size() != attachmentIds.size()
                || attachmentIds.stream().anyMatch(id -> id == null || id.isBlank())) {
            throw new IllegalArgumentException("Attachment identifiers must be present and unique");
        }

        List<PendingAttachmentEntity> pendingAttachments =
                pendingAttachmentRepository.findOwnedUnexpiredForUpdate(
                        uniqueIds, ownerId, Instant.now());
        if (pendingAttachments.size() != uniqueIds.size()) {
            throw new IllegalArgumentException(
                    "One or more attachments are unavailable, expired, or not owned by the sender");
        }

        List<Attachment> claimedAttachments = pendingAttachments.stream()
                .map(this::toDomain)
                .toList();
        pendingAttachmentRepository.deleteAll(pendingAttachments);
        return claimedAttachments;
    }

    /**
     * Converts trusted persisted upload metadata into the message domain model.
     *
     * @param pending persisted pending attachment
     * @return domain attachment
     */
    private Attachment toDomain(PendingAttachmentEntity pending) {
        return Attachment.builder()
                .id(pending.getId())
                .type(pending.getType())
                .mediaType(pending.getMediaType())
                .url(pending.getUrl())
                .fileName(pending.getFileName())
                .fileSize(pending.getFileSize())
                .createdAt(pending.getCreatedAt())
                .build();
    }
}
