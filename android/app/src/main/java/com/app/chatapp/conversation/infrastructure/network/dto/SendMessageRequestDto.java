package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SendMessageRequestDto {
    @SerializedName("content")
    private String content;

    @SerializedName("clientMessageId")
    private String clientMessageId;

    @SerializedName("replyToId")
    private String replyToId;

    @SerializedName("attachments")
    private List<AttachmentRequestDto> attachments;

    public SendMessageRequestDto(String content, String clientMessageId) {
        this(content, clientMessageId, null, null);
    }

    public SendMessageRequestDto(String content, String clientMessageId, String replyToId) {
        this(content, clientMessageId, replyToId, null);
    }

    public SendMessageRequestDto(String content, String clientMessageId, List<AttachmentRequestDto> attachments) {
        this(content, clientMessageId, null, attachments);
    }

    public SendMessageRequestDto(String content, String clientMessageId, String replyToId, List<AttachmentRequestDto> attachments) {
        this.content = content;
        this.clientMessageId = clientMessageId;
        this.replyToId = replyToId;
        this.attachments = attachments;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getClientMessageId() {
        return clientMessageId;
    }

    public void setClientMessageId(String clientMessageId) {
        this.clientMessageId = clientMessageId;
    }

    public String getReplyToId() {
        return replyToId;
    }

    public void setReplyToId(String replyToId) {
        this.replyToId = replyToId;
    }

    public List<AttachmentRequestDto> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AttachmentRequestDto> attachments) {
        this.attachments = attachments;
    }
}
