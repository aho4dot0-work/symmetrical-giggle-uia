package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Deserializes the message representation returned by the conversation REST API.
 */
public class MessageResponseDto {
    /** Server-assigned message identifier. */
    @SerializedName("id")
    private String id;
    /** Message body text. */
    @SerializedName("content")
    private String content;
    /** Identifier of the message author. */
    @SerializedName("senderId")
    private String senderId;
    /** Client-generated idempotency identifier. */
    @SerializedName("clientMessageId")
    private String clientMessageId;
    /** Message creation timestamp in ISO-8601 format. */
    @SerializedName("createdAt")
    private String createdAt;
    /** Current message delivery state. */
    @SerializedName("status")
    private String status;
    /** Last edit timestamp in ISO-8601 format, when edited. */
    @SerializedName("editedAt")
    private String editedAt;
    /** Deletion timestamp in ISO-8601 format, when deleted. */
    @SerializedName("deletedAt")
    private String deletedAt;
    /** Identifier of the message being replied to. */
    @SerializedName("replyToId")
    private String replyToId;
    /** Nested representation of the quoted message. */
    @SerializedName("replyTo")
    private MessageResponseDto replyTo;
    /** Attachments associated with the message. */
    @SerializedName("attachments")
    private List<AttachmentResponseDto> attachments;
    /** Reactions associated with the message. */
    @SerializedName("reactions")
    private List<ReactionResponseDto> reactions;

    /** Returns the server-assigned message identifier. */
    public String getId() { return id; }
    /** Returns the message body text. */
    public String getContent() { return content; }
    /** Returns the message author's identifier. */
    public String getSenderId() { return senderId; }
    /** Returns the client idempotency identifier. */
    public String getClientMessageId() { return clientMessageId; }
    /** Returns the creation timestamp. */
    public String getCreatedAt() { return createdAt; }
    /** Returns the message delivery state. */
    public String getStatus() { return status; }
    /** Returns the edit timestamp, if present. */
    public String getEditedAt() { return editedAt; }
    /** Returns the deletion timestamp, if present. */
    public String getDeletedAt() { return deletedAt; }
    /** Returns the replied-to message identifier. */
    public String getReplyToId() { return replyToId; }
    /** Returns the quoted message representation, if present. */
    public MessageResponseDto getReplyTo() { return replyTo; }
    /** Returns the message attachments. */
    public List<AttachmentResponseDto> getAttachments() { return attachments; }
    /** Returns the message reactions. */
    public List<ReactionResponseDto> getReactions() { return reactions; }
}
