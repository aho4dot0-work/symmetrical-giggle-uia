package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;

import com.ec.chat_backend.communication.messaging.application.service.PendingAttachmentService;
import com.ec.chat_backend.communication.messaging.domain.model.AttachmentType;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.PendingAttachmentEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.PendingAttachmentJpaRepository;
import com.ec.chat_backend.communication.messaging.presentation.AttachmentRequest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for pending attachment ownership and message-claim validation.
 */
class PendingAttachmentServiceTest {

    /** Mock persistence repository for pending uploads. */
    private PendingAttachmentJpaRepository repository;

    /** Service under test. */
    private PendingAttachmentService service;

    /**
     * Initializes the service with an isolated repository mock.
     */
    @BeforeEach
    void setUp() {
        repository = mock(PendingAttachmentJpaRepository.class);
        service = new PendingAttachmentService(repository, Duration.ofHours(24));
    }

    /**
     * Persists the authenticated owner and applies the configured pending-upload retention.
     */
    @Test
    void registerUploadPersistsOwnerAndExpiration() {
        when(repository.save(any(PendingAttachmentEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PendingAttachmentEntity saved = service.registerUpload(
                "authenticated-user",
                "server-attachment-id",
                AttachmentType.FILE,
                "application/pdf",
                "/api/v1/communication/attachments/files/report.pdf",
                "report.pdf",
                4096L);

        ArgumentCaptor<PendingAttachmentEntity> captor =
                ArgumentCaptor.forClass(PendingAttachmentEntity.class);
        verify(repository).save(captor.capture());
        PendingAttachmentEntity persisted = captor.getValue();

        assertEquals("authenticated-user", persisted.getOwnerId());
        assertEquals("server-attachment-id", persisted.getId());
        assertEquals(AttachmentType.FILE, persisted.getType());
        assertEquals("application/pdf", persisted.getMediaType());
        assertEquals("/api/v1/communication/attachments/files/report.pdf", persisted.getUrl());
        assertEquals("report.pdf", persisted.getFileName());
        assertEquals(4096L, persisted.getFileSize());
        assertNotNull(persisted.getCreatedAt());
        assertEquals(persisted.getCreatedAt().plus(Duration.ofHours(24)), persisted.getExpiresAt());
        assertEquals(persisted.getId(), saved.getId());
    }

    /**
     * Rejects a missing authenticated owner before persisting an upload.
     */
    @Test
    void registerUploadRejectsMissingOwner() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerUpload(
                        " ",
                        "attachment-1",
                        AttachmentType.FILE,
                        "text/plain",
                        "/file",
                        "file.txt",
                        12L));

        verify(repository, never()).save(any(PendingAttachmentEntity.class));
    }

    /**
     * Uses persisted upload metadata instead of values supplied in the message request.
     */
    @Test
    void claimForMessageReturnsPersistedMetadataAndConsumesPendingRecord() {
        PendingAttachmentEntity pending = createPending("attachment-1", "sender-1");
        when(repository.findOwnedUnexpiredForUpdate(
                anyCollection(), anyString(), any(Instant.class)))
                .thenReturn(List.of(pending));

        AttachmentRequest untrustedRequest = new AttachmentRequest(
                "attachment-1",
                "STICKER",
                "application/x-untrusted",
                "/attacker/controlled/url",
                null,
                "forged.txt",
                999L);

        var attachments = service.claimForMessage("sender-1", List.of(untrustedRequest));

        assertEquals(1, attachments.size());
        assertEquals("attachment-1", attachments.get(0).getId());
        assertEquals(AttachmentType.FILE, attachments.get(0).getType());
        assertEquals("text/plain", attachments.get(0).getMediaType());
        assertEquals("/api/v1/communication/attachments/files/server-file.txt", attachments.get(0).getUrl());
        assertEquals("server-file.txt", attachments.get(0).getFileName());
        assertEquals(12L, attachments.get(0).getFileSize());
        verify(repository).deleteAll(List.of(pending));
    }

    /**
     * Rejects an attachment that is not owned by the authenticated sender.
     */
    @Test
    void claimForMessageRejectsUploadsNotOwnedBySender() {
        when(repository.findOwnedUnexpiredForUpdate(
                anyCollection(), anyString(), any(Instant.class)))
                .thenReturn(List.of());

        AttachmentRequest request = new AttachmentRequest(
                "attachment-1", "FILE", "text/plain", "/some/url", null, "file.txt", 12L);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.claimForMessage("different-sender", List.of(request)));

        verify(repository, never()).deleteAll(anyCollection());
    }

    /**
     * Rejects duplicate attachment identifiers before querying persistence.
     */
    @Test
    void claimForMessageRejectsDuplicateIdentifiers() {
        AttachmentRequest first = new AttachmentRequest(
                "attachment-1", "FILE", "text/plain", "/url", null, "file.txt", 12L);
        AttachmentRequest second = new AttachmentRequest(
                "attachment-1", "FILE", "text/plain", "/url", null, "file.txt", 12L);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.claimForMessage("sender-1", List.of(first, second)));

        verify(repository, never()).findOwnedUnexpiredForUpdate(
                anyCollection(), anyString(), any(Instant.class));
    }

    /**
     * Creates a persisted pending-upload fixture.
     *
     * @param id attachment identifier
     * @param ownerId authenticated uploader identifier
     * @return pending attachment fixture
     */
    private PendingAttachmentEntity createPending(String id, String ownerId) {
        PendingAttachmentEntity pending = new PendingAttachmentEntity();
        pending.setId(id);
        pending.setOwnerId(ownerId);
        pending.setType(AttachmentType.FILE);
        pending.setMediaType("text/plain");
        pending.setUrl("/api/v1/communication/attachments/files/server-file.txt");
        pending.setFileName("server-file.txt");
        pending.setFileSize(12L);
        pending.setCreatedAt(Instant.now());
        pending.setExpiresAt(Instant.now().plus(Duration.ofHours(24)));
        return pending;
    }
}
