package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.messaging.infrastructure.repository.MessageJpaRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.PendingAttachmentJpaRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.storage.OrphanedAttachmentCleanupService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for retention-based cleanup of unreferenced attachment files.
 */
class OrphanedAttachmentCleanupServiceTest {

    /** Isolated attachment storage directory for each test. */
    @TempDir
    Path temporaryDirectory;

    /** Mock repository providing persisted attachment references. */
    private MessageJpaRepository messageRepository;

    /** Mock repository providing unexpired pending upload references. */
    private PendingAttachmentJpaRepository pendingAttachmentRepository;

    /** Cleanup component under test. */
    private OrphanedAttachmentCleanupService cleanupService;

    /**
     * Initializes the cleanup service with a one-day retention period.
     *
     * @throws Exception if the temporary storage directory cannot be initialized
     */
    @BeforeEach
    void setUp() throws Exception {
        messageRepository = mock(MessageJpaRepository.class);
        pendingAttachmentRepository = mock(PendingAttachmentJpaRepository.class);
        when(pendingAttachmentRepository.findUnexpiredUrls(org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of());
        cleanupService = new OrphanedAttachmentCleanupService(
                temporaryDirectory,
                Duration.ofHours(24),
                messageRepository,
                pendingAttachmentRepository);
    }

    /**
     * Deletes expired unreferenced uploads while retaining referenced and recently uploaded files.
     *
     * @throws Exception if test files cannot be created or inspected
     */
    @Test
    void cleanupDeletesOnlyExpiredUnreferencedGeneratedFiles() throws Exception {
        String referencedName = generatedName("referenced.txt");
        String expiredOrphanName = generatedName("orphan.txt");
        String recentOrphanName = generatedName("recent.txt");
        Path referencedFile = Files.writeString(temporaryDirectory.resolve(referencedName), "keep");
        Path expiredOrphanFile = Files.writeString(
                temporaryDirectory.resolve(expiredOrphanName), "delete");
        Path recentOrphanFile = Files.writeString(
                temporaryDirectory.resolve(recentOrphanName), "keep");
        Path unrelatedFile = Files.writeString(temporaryDirectory.resolve("notes.txt"), "keep");

        FileTime expiredTimestamp = FileTime.from(Instant.now().minus(Duration.ofDays(2)));
        Files.setLastModifiedTime(expiredOrphanFile, expiredTimestamp);

        when(messageRepository.findAllAttachmentUrls()).thenReturn(List.of(
                "/api/v1/communication/attachments/files/" + referencedName));

        cleanupService.cleanupExpiredOrphans();

        assertTrue(Files.exists(referencedFile));
        assertFalse(Files.exists(expiredOrphanFile));
        assertTrue(Files.exists(recentOrphanFile));
        assertTrue(Files.exists(unrelatedFile));
    }

    /**
     * Retains expired-by-filesystem-age uploads while their pending database records remain active.
     *
     * @throws Exception if the test attachment cannot be created or inspected
     */
    @Test
    void cleanupRetainsFilesReferencedByUnexpiredPendingUploads() throws Exception {
        String pendingName = generatedName("pending.txt");
        Path pendingFile = Files.writeString(temporaryDirectory.resolve(pendingName), "pending");
        Files.setLastModifiedTime(
                pendingFile,
                FileTime.from(Instant.now().minus(Duration.ofDays(2))));
        when(messageRepository.findAllAttachmentUrls()).thenReturn(List.of());
        when(pendingAttachmentRepository.findUnexpiredUrls(org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of(
                        "/api/v1/communication/attachments/files/" + pendingName));

        cleanupService.cleanupExpiredOrphans();

        assertTrue(Files.exists(pendingFile));
    }

    /**
     * Retains a symbolic link even when its name resembles a generated attachment.
     *
     * @throws Exception if test files or the symbolic link cannot be created
     */
    @Test
    void cleanupDoesNotFollowOrDeleteSymbolicLinks() throws Exception {
        Path target = Files.writeString(temporaryDirectory.resolve("target.txt"), "target");
        Path symbolicLink = temporaryDirectory.resolve(generatedName("linked.txt"));
        Files.createSymbolicLink(symbolicLink, target.getFileName());
        Files.setLastModifiedTime(
                symbolicLink,
                FileTime.from(Instant.now().minus(Duration.ofDays(2))));

        when(messageRepository.findAllAttachmentUrls()).thenReturn(List.of());

        cleanupService.cleanupExpiredOrphans();

        assertTrue(Files.exists(symbolicLink, java.nio.file.LinkOption.NOFOLLOW_LINKS));
        assertTrue(Files.exists(target));
    }

    /**
     * Creates a storage name using the same UUID-prefix convention as the upload endpoint.
     *
     * @param displayName display name appended to the generated identifier
     * @return generated attachment storage name
     */
    private String generatedName(String displayName) {
        return UUID.randomUUID() + "_" + displayName;
    }
}
