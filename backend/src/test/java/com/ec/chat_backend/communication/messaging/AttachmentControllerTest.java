package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import com.ec.chat_backend.communication.messaging.application.service.PendingAttachmentService;
import com.ec.chat_backend.communication.messaging.domain.model.AttachmentType;
import com.ec.chat_backend.communication.messaging.presentation.AttachmentController;
import com.ec.chat_backend.communication.messaging.presentation.AttachmentDto;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for attachment storage and retrieval security.
 */
class AttachmentControllerTest {

    /** Temporary directory isolated from the developer's local attachment storage. */
    @TempDir
    Path temporaryDirectory;

    /** Controller instance configured to use the temporary directory. */
    private AttachmentController controller;

    /** Mock authorization policy for attachment retrieval. */
    private MessageAuthorizationService authorizationService;

    /** Mock application service that records pending upload ownership. */
    private PendingAttachmentService pendingAttachmentService;

    /** Authenticated principal used by download tests. */
    private Jwt jwt;

    /**
     * Creates a controller backed by the test's temporary directory.
     *
     * @throws Exception if the temporary storage directory cannot be initialized
     */
    @BeforeEach
    void setUp() throws Exception {
        authorizationService = mock(MessageAuthorizationService.class);
        pendingAttachmentService = mock(PendingAttachmentService.class);
        jwt = Jwt.withTokenValue("test-token").header("alg", "none").subject("user-1").build();
        when(authorizationService.requireAttachmentAccess(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.eq("user-1")))
                .thenReturn("conversation-1");
        controller = new AttachmentController(
                temporaryDirectory, authorizationService, pendingAttachmentService);
    }

    /**
     * Verifies that client directory components are removed before storage.
     *
     * @throws Exception if file storage or inspection fails
     */
    @Test
    void uploadStoresFileUsingGeneratedNameAndSanitizedDisplayName() throws Exception {
        byte[] payload = "attachment-content".getBytes();
        MockMultipartFile upload = new MockMultipartFile(
                "file", "../../private.txt", "text/plain", payload);

        var response = controller.uploadAttachment(jwt, upload);
        AttachmentDto attachment = response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        org.mockito.Mockito.verify(pendingAttachmentService).registerUpload(
                org.mockito.ArgumentMatchers.eq("user-1"),
                org.mockito.ArgumentMatchers.eq(attachment.getId()),
                org.mockito.ArgumentMatchers.eq(AttachmentType.FILE),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.eq(attachment.getUrl()),
                org.mockito.ArgumentMatchers.eq("private.txt"),
                org.mockito.ArgumentMatchers.eq((long) payload.length));
        assertTrue(attachment.getFileName().equals("private.txt"));
        assertTrue(attachment.getUrl().endsWith("_private.txt"));

        String storageName = attachment.getUrl()
                .substring(attachment.getUrl().lastIndexOf('/') + 1);
        UUID.fromString(storageName.substring(0, 36));
        assertArrayEquals(payload, Files.readAllBytes(temporaryDirectory.resolve(storageName)));
        assertEquals(1, Files.list(temporaryDirectory).count());
    }

    /**
     * Verifies that path traversal identifiers are rejected before filesystem access.
     */
    @Test
    void getAttachmentRejectsPathTraversal() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getAttachment(jwt, "../application.yaml"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    /**
     * Verifies that a valid generated storage name returns the stored bytes.
     *
     * @throws Exception if file storage or retrieval fails
     */
    @Test
    void getAttachmentReturnsStoredContent() throws Exception {
        byte[] payload = "attachment-content".getBytes();
        var upload = new MockMultipartFile("file", "document.txt", "text/plain", payload);
        AttachmentDto attachment = controller.uploadAttachment(jwt, upload).getBody();
        String storageName = attachment.getUrl()
                .substring(attachment.getUrl().lastIndexOf('/') + 1);

        var response = controller.getAttachment(jwt, storageName);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(payload, response.getBody());
    }

    /**
     * Verifies that attachment retrieval is denied when the actor lacks conversation membership.
     *
     * @throws Exception if the test attachment cannot be stored
     */
    @Test
    void getAttachmentRejectsUnauthorizedConversationMember() throws Exception {
        MockMultipartFile upload = new MockMultipartFile(
                "file", "private.txt", "text/plain", "private-content".getBytes());
        AttachmentDto attachment = controller.uploadAttachment(jwt, upload).getBody();
        String storageName = attachment.getUrl()
                .substring(attachment.getUrl().lastIndexOf('/') + 1);
        org.mockito.Mockito.doThrow(new IllegalStateException("Active conversation membership is required"))
                .when(authorizationService)
                .requireAttachmentAccess(
                        "/api/v1/communication/attachments/files/" + storageName,
                        "user-1");

        assertThrows(
                IllegalStateException.class,
                () -> controller.getAttachment(jwt, storageName));
    }

    /**
     * Verifies that empty files are rejected.
     */
    @Test
    void uploadRejectsEmptyFile() {
        MockMultipartFile upload = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.uploadAttachment(jwt, upload));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
