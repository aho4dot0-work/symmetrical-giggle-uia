package com.ec.chat_backend.communication.messaging.infrastructure.storage;

import com.ec.chat_backend.communication.messaging.infrastructure.repository.MessageJpaRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.PendingAttachmentJpaRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Removes expired local attachment files that are not referenced by persisted messages.
 *
 * <p>A retention window protects files uploaded shortly before a message is submitted.
 * Only files using the backend-generated UUID-based storage naming convention are
 * eligible for deletion. Symbolic links and unrelated files are never followed or removed.
 */
@Component
public class OrphanedAttachmentCleanupService {

    /** Logger used to report cleanup failures without stopping subsequent file processing. */
    private static final Logger LOGGER =
            LoggerFactory.getLogger(OrphanedAttachmentCleanupService.class);

    /** URL prefix emitted by the attachment upload endpoint. */
    private static final String ATTACHMENT_URL_PREFIX =
            "/api/v1/communication/attachments/files/";

    /** Repository used to identify attachment files still referenced by messages. */
    private final MessageJpaRepository messageRepository;

    /** Repository used to preserve active pending uploads and expire stale upload records. */
    private final PendingAttachmentJpaRepository pendingAttachmentRepository;

    /** Absolute normalized directory containing uploaded attachment files. */
    private final Path attachmentDirectory;

    /** Minimum age required before an unreferenced file can be deleted. */
    private final Duration orphanRetention;

    /**
     * Creates the cleanup component with the configured local storage directory and retention.
     *
     * @param attachmentDirectory configured attachment storage directory
     * @param orphanRetention minimum age of an unreferenced file before deletion
     * @param messageRepository repository used to load persisted attachment references
     * @throws IOException if the storage directory cannot be created
     */
    public OrphanedAttachmentCleanupService(
            @Value("${app.storage.attachment-directory:uploads/attachments}") Path attachmentDirectory,
            @Value("${app.storage.orphan-retention:PT24H}") Duration orphanRetention,
            MessageJpaRepository messageRepository,
            PendingAttachmentJpaRepository pendingAttachmentRepository) throws IOException {
        if (orphanRetention.isNegative() || orphanRetention.isZero()) {
            throw new IllegalArgumentException("Attachment orphan retention must be positive");
        }
        this.attachmentDirectory = attachmentDirectory.toAbsolutePath().normalize();
        this.orphanRetention = orphanRetention;
        this.messageRepository = messageRepository;
        this.pendingAttachmentRepository = pendingAttachmentRepository;
        Files.createDirectories(this.attachmentDirectory);
    }

    /**
     * Periodically deletes old local files that are no longer referenced by any message.
     *
     * <p>All attachment URLs are loaded before filesystem changes begin. If the database
     * query fails, this invocation aborts without deleting files.
     */
    @Scheduled(cron = "${app.storage.attachment-cleanup-cron:0 0 * * * *}")
    public void cleanupExpiredOrphans() {
        Instant now = Instant.now();
        Set<String> referencedFileNames = new java.util.HashSet<>();
        referencedFileNames.addAll(messageRepository.findAllAttachmentUrls().stream()
                .map(this::extractStorageName)
                .filter(name -> !name.isBlank())
                .toList());
        referencedFileNames.addAll(pendingAttachmentRepository.findUnexpiredUrls(now).stream()
                .map(this::extractStorageName)
                .filter(name -> !name.isBlank())
                .toList());

        Instant expirationCutoff = now.minus(orphanRetention);
        try (var files = Files.list(attachmentDirectory)) {
            files.filter(this::isEligibleStorageFile)
                    .filter(path -> !referencedFileNames.contains(path.getFileName().toString()))
                    .filter(path -> isOlderThan(path, expirationCutoff))
                    .forEach(this::deleteSafely);
        } catch (IOException exception) {
            LOGGER.error("Unable to scan attachment storage directory {}", attachmentDirectory, exception);
            return;
        }

        pendingAttachmentRepository.deleteByExpiresAtBefore(now);
    }

    /**
     * Extracts a local storage name only from URLs emitted by this backend.
     *
     * @param attachmentUrl persisted attachment URL
     * @return validated storage name, or an empty string for external or invalid URLs
     */
    private String extractStorageName(String attachmentUrl) {
        if (attachmentUrl == null || !attachmentUrl.startsWith(ATTACHMENT_URL_PREFIX)) {
            return "";
        }

        String fileName = attachmentUrl.substring(ATTACHMENT_URL_PREFIX.length());
        return isGeneratedStorageName(fileName) ? fileName : "";
    }

    /**
     * Determines whether a path is a regular, non-symbolic-link backend attachment file.
     *
     * @param path candidate path in the attachment directory
     * @return true when the path follows the generated storage naming convention
     */
    private boolean isEligibleStorageFile(Path path) {
        return Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)
                && isGeneratedStorageName(path.getFileName().toString());
    }

    /**
     * Validates the UUID prefix and separator used by generated attachment storage names.
     *
     * @param fileName candidate storage name
     * @return true when the name contains a canonical UUID followed by an underscore and a name
     */
    private boolean isGeneratedStorageName(String fileName) {
        if (fileName == null || fileName.length() <= 37 || fileName.charAt(36) != '_'
                || fileName.contains("/") || fileName.indexOf((char) 92) >= 0) {
            return false;
        }
        try {
            return UUID.fromString(fileName.substring(0, 36)).toString()
                    .equalsIgnoreCase(fileName.substring(0, 36));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    /**
     * Checks the last-modified timestamp without following symbolic links.
     *
     * @param path candidate attachment file
     * @param cutoff oldest allowed modification timestamp
     * @return true when the file is older than the retention cutoff
     */
    private boolean isOlderThan(Path path, Instant cutoff) {
        try {
            return Files.getLastModifiedTime(path, LinkOption.NOFOLLOW_LINKS)
                    .toInstant()
                    .isBefore(cutoff);
        } catch (IOException exception) {
            LOGGER.warn("Unable to inspect attachment file {}", path, exception);
            return false;
        }
    }

    /**
     * Deletes one expired file while allowing the remaining cleanup candidates to proceed.
     *
     * @param path expired unreferenced attachment file
     */
    private void deleteSafely(Path path) {
        try {
            Files.deleteIfExists(path);
            LOGGER.info("Removed expired orphaned attachment {}", path.getFileName());
        } catch (IOException exception) {
            LOGGER.warn("Unable to remove orphaned attachment {}", path, exception);
        }
    }
}
