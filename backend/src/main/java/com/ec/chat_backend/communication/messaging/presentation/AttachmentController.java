package com.ec.chat_backend.communication.messaging.presentation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import com.ec.chat_backend.communication.messaging.application.service.PendingAttachmentService;
import com.ec.chat_backend.communication.messaging.domain.model.AttachmentType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/**
 * Exposes endpoints for uploading and retrieving message attachments.
 *
 * <p>Files are stored under a configured directory using server-generated names.
 * Client-provided file names are retained only as display metadata and are never
 * used to construct storage paths.
 */
@RestController
@RequestMapping("/api/v1/communication/attachments")
public class AttachmentController {

    /** Absolute normalized directory in which attachment files are stored. */
    private final Path uploadDirectory;

    /** Authorization policy used to verify attachment ownership and conversation membership. */
    private final MessageAuthorizationService authorizationService;

    /** Application service that records upload ownership and expiration metadata. */
    private final PendingAttachmentService pendingAttachmentService;

    /**
     * Creates the attachment controller and ensures that its storage directory exists.
     *
     * @param uploadDirectory configured attachment storage directory
     * @param authorizationService policy used to authorize attachment downloads
     * @param pendingAttachmentService service used to register upload ownership
     * @throws IOException if the storage directory cannot be created
     */
    public AttachmentController(
            @Value("${app.storage.attachment-directory:uploads/attachments}") Path uploadDirectory,
            MessageAuthorizationService authorizationService,
            PendingAttachmentService pendingAttachmentService) throws IOException {
        this.uploadDirectory = uploadDirectory.toAbsolutePath().normalize();
        this.authorizationService = authorizationService;
        this.pendingAttachmentService = pendingAttachmentService;
        Files.createDirectories(this.uploadDirectory);
    }

    /**
     * Stores an uploaded attachment under a server-generated storage name.
     *
     * @param jwt authenticated uploader whose subject becomes the pending attachment owner
     * @param file multipart file supplied by the client
     * @return attachment metadata and retrieval URL
     * @throws IOException if the upload stream cannot be read or the file cannot be stored
     * @throws ResponseStatusException if the uploaded file is empty or has no usable file name
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentDto> uploadAttachment(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attachment must not be empty");
        }

        String displayFileName = sanitizeDisplayFileName(file.getOriginalFilename());
        if (displayFileName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attachment file name is required");
        }

        String storageName = UUID.randomUUID() + "_" + displayFileName;
        String attachmentId = UUID.randomUUID().toString().replace("-", "");
        Path destination = resolveStoragePath(storageName);

        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, destination);
        }

        String detectedMediaType = Files.probeContentType(destination);
        String mediaType = detectedMediaType != null
                ? detectedMediaType
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        String url = "/api/v1/communication/attachments/files/" + storageName;

        try {
            pendingAttachmentService.registerUpload(
                    jwt.getSubject(),
                    attachmentId,
                    AttachmentType.FILE,
                    mediaType,
                    url,
                    displayFileName,
                    file.getSize());
        } catch (RuntimeException exception) {
            Files.deleteIfExists(destination);
            throw exception;
        }

        AttachmentDto response = AttachmentDto.builder()
                .id(attachmentId)
                .type(AttachmentType.FILE.name())
                .mediaType(mediaType)
                .url(url)
                .fileName(displayFileName)
                .fileSize(file.getSize())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an attachment using its server-generated storage name.
     *
     * <p>The storage name is validated and resolved against the normalized storage
     * directory before any file operation is performed.
     *
     * @param fileName server-generated attachment storage name
     * @return attachment bytes, or HTTP 404 when the file does not exist
     * @throws IOException if the file cannot be read or inspected
     * @throws ResponseStatusException if the supplied name is not a valid storage name
     */
    @GetMapping("/files/{fileName}")
    public ResponseEntity<byte[]> getAttachment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String fileName) throws IOException {
        Path attachmentPath = resolveStoragePath(fileName);
        String attachmentUrl = "/api/v1/communication/attachments/files/" + fileName;
        authorizationService.requireAttachmentAccess(attachmentUrl, jwt.getSubject());
        if (!Files.isRegularFile(attachmentPath)) {
            return ResponseEntity.notFound().build();
        }

        String mediaType = Files.probeContentType(attachmentPath);
        MediaType contentType = MediaType.parseMediaType(
                mediaType != null ? mediaType : MediaType.APPLICATION_OCTET_STREAM_VALUE);
        String displayFileName = fileName.substring(fileName.indexOf('_') + 1);
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(displayFileName)
                .build();

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(Files.readAllBytes(attachmentPath));
    }

    /**
     * Resolves a storage name and verifies that it remains inside the attachment directory.
     *
     * @param fileName server-generated storage name
     * @return normalized path to the attachment
     * @throws ResponseStatusException if the name is invalid or escapes the storage directory
     */
    private Path resolveStoragePath(String fileName) {
        if (fileName == null || fileName.length() <= 37 || fileName.charAt(36) != '_'
                || fileName.contains("/") || fileName.indexOf((char) 92) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid attachment identifier");
        }

        try {
            UUID.fromString(fileName.substring(0, 36));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid attachment identifier");
        }

        Path resolvedPath = uploadDirectory.resolve(fileName).normalize();
        if (!resolvedPath.startsWith(uploadDirectory)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid attachment path");
        }
        return resolvedPath;
    }

    /**
     * Removes client-supplied directory components and control characters from a display name.
     *
     * @param originalFileName client-supplied file name
     * @return safe display name without directory components or control characters
     */
    private String sanitizeDisplayFileName(String originalFileName) {
        if (originalFileName == null) {
            return "";
        }

        String normalizedName = originalFileName.replace((char) 92, '/');
        int lastSeparator = normalizedName.lastIndexOf('/');
        String displayName = normalizedName.substring(lastSeparator + 1);
        StringBuilder safeName = new StringBuilder(displayName.length());
        for (int index = 0; index < displayName.length(); index++) {
            char character = displayName.charAt(index);
            if (!Character.isISOControl(character)) {
                safeName.append(character);
            }
        }
        return safeName.toString().trim();
    }
}
