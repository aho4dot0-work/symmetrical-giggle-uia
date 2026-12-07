package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MessageResponseDto {
    @SerializedName("id")
    private String id;
    @SerializedName("content")
    private String content;
    @SerializedName("senderId")
    private String senderId;
    @SerializedName("clientMessageId")
    private String clientMessageId;
    @SerializedName("createdAt")
    private String createdAt;
    @SerializedName("status")
    private String status;
    @SerializedName("editedAt")
    private String editedAt;
    @SerializedName("deletedAt")
    private String deletedAt;
    @SerializedName("replyToId")
    private String replyToId;
    @SerializedName("replyTo")
    private MessageResponseDto replyTo;
    @SerializedName("attachments")
    private List<AttachmentResponseDto> attachments;
    @SerializedName("reactions")
    private List<ReactionResponseDto> reactions;

    public String getId() { return id; }
    public String getContent() { return content; }
    public String getSenderId() { return senderId; }
    public String getClientMessageId() { return clientMessageId; }
    public String getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public String getEditedAt() { return editedAt; }
    public String getDeletedAt() { return deletedAt; }
    public String getReplyToId() { return replyToId; }
    public MessageResponseDto getReplyTo() { return replyTo; }
    public List<AttachmentResponseDto> getAttachments() { return attachments; }
    public List<ReactionResponseDto> getReactions() { return reactions; }
}
