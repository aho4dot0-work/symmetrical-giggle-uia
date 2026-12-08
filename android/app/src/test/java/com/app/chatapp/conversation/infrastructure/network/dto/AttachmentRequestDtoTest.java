package com.app.chatapp.conversation.infrastructure.network.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import java.util.List;
import org.junit.Test;

/**
 * Unit tests for the attachment request wire contract.
 */
public class AttachmentRequestDtoTest {

    /** Gson instance matching the application's Retrofit JSON serializer. */
    private final Gson gson = new Gson();

    /**
     * Preserves the server-issued attachment identifier and serializes attachment metadata.
     */
    @Test
    public void serializesServerIssuedAttachmentIdentifierAndMetadata() {
        AttachmentRequestDto attachment = new AttachmentRequestDto(
                "server-issued-attachment-id",
                "FILE",
                "application/pdf",
                "/api/v1/communication/attachments/files/document.pdf",
                null,
                "document.pdf",
                2048L);

        JsonObject json = JsonParser.parseString(gson.toJson(attachment)).getAsJsonObject();

        assertEquals("server-issued-attachment-id", json.get("id").getAsString());
        assertEquals("FILE", json.get("type").getAsString());
        assertEquals("application/pdf", json.get("mediaType").getAsString());
        assertEquals(
                "/api/v1/communication/attachments/files/document.pdf",
                json.get("url").getAsString());
        assertEquals("document.pdf", json.get("fileName").getAsString());
        assertEquals(2048L, json.get("fileSize").getAsLong());
        assertFalse(json.has("thumbnailUrl"));
    }

    /**
     * Serializes the attachment identifier unchanged inside a message request.
     */
    @Test
    public void serializesPendingAttachmentReferenceInsideMessageRequest() {
        String serverIssuedId = "pending-upload-123";
        AttachmentRequestDto attachment = new AttachmentRequestDto(
                serverIssuedId,
                "FILE",
                "text/plain",
                "/api/v1/communication/attachments/files/notes.txt",
                null,
                "notes.txt",
                64L);
        SendMessageRequestDto request = new SendMessageRequestDto(
                "Please review this file.",
                "client-message-123",
                List.of(attachment));

        JsonObject json = JsonParser.parseString(gson.toJson(request)).getAsJsonObject();
        JsonObject serializedAttachment = json.getAsJsonArray("attachments")
                .get(0)
                .getAsJsonObject();

        assertEquals("Please review this file.", json.get("content").getAsString());
        assertEquals("client-message-123", json.get("clientMessageId").getAsString());
        assertEquals(serverIssuedId, serializedAttachment.get("id").getAsString());
        assertTrue(serializedAttachment.has("type"));
    }
}
