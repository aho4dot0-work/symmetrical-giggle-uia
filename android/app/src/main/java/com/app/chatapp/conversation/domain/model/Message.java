package com.app.chatapp.conversation.domain.model;

import java.util.List;

public class Message {
    private final String id;
    private final String content;
    private final String senderId;
    private final String clientMessageId;
    private final long createdAt;
    private final String status; // SENDING, SENT, DELIVERED, READ, FAILED
    private final Long editedAt;
    private final Long deletedAt;
    private final String replyToId;
    private final Message replyTo;
    private final List<Attachment> attachments;
    private final List<Reaction> reactions;
    private int uploadProgress = 0;
    private boolean isUploading = false;
    private Throwable uploadError = null;

    public Message(String id, String content, String senderId, long createdAt, String status) {
        this(id, content, senderId, null, createdAt, status, null, null, null, null, null, null);
    }

    public Message(String id, String content, String senderId, String clientMessageId, long createdAt, String status, Long editedAt, Long deletedAt) {
        this(id, content, senderId, clientMessageId, createdAt, status, editedAt, deletedAt, null, null, null, null);
    }

    public Message(String id, String content, String senderId, String clientMessageId, long createdAt, String status, Long editedAt, Long deletedAt, List<Attachment> attachments) {
        this(id, content, senderId, clientMessageId, createdAt, status, editedAt, deletedAt, null, null, attachments, null);
    }

    public Message(String id, String content, String senderId, String clientMessageId, long createdAt, String status, Long editedAt, Long deletedAt, String replyToId, Message replyTo, List<Attachment> attachments, List<Reaction> reactions) {
        this.id = id;
        this.content = content;
        this.senderId = senderId;
        this.clientMessageId = clientMessageId;
        this.createdAt = createdAt;
        this.status = status;
        this.editedAt = editedAt;
        this.deletedAt = deletedAt;
        this.replyToId = replyToId;
        this.replyTo = replyTo;
        this.attachments = attachments;
        this.reactions = reactions;
    }

    public Message(String id, String content, String senderId, String clientMessageId, long createdAt, String status, Long editedAt, Long deletedAt, String replyToId, Message replyTo, List<Attachment> attachments, List<Reaction> reactions, int uploadProgress, boolean isUploading, Throwable uploadError) {
        this.id = id;
        this.content = content;
        this.senderId = senderId;
        this.clientMessageId = clientMessageId;
        this.createdAt = createdAt;
        this.status = status;
        this.editedAt = editedAt;
        this.deletedAt = deletedAt;
        this.replyToId = replyToId;
        this.replyTo = replyTo;
        this.attachments = attachments;
        this.reactions = reactions;
        this.uploadProgress = uploadProgress;
        this.isUploading = isUploading;
        this.uploadError = uploadError;
    }

    public String getId() { return id; }
    public String getContent() { return content; }
    public String getSenderId() { return senderId; }
    public String getClientMessageId() { return clientMessageId; }
    public long getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public Long getEditedAt() { return editedAt; }
    public Long getDeletedAt() { return deletedAt; }
    public boolean isEdited() { return editedAt != null; }
    public boolean isDeleted() { return deletedAt != null; }
    public String getReplyToId() { return replyToId; }
    public Message getReplyTo() { return replyTo; }
    public List<Attachment> getAttachments() { return attachments; }
    public List<Reaction> getReactions() { return reactions; }
    public int getUploadProgress() { return uploadProgress; }
    public void setUploadProgress(int progress) { this.uploadProgress = progress; }
    public boolean isUploading() { return isUploading; }
    public void setUploading(boolean uploading) { isUploading = uploading; }
    public Throwable getUploadError() { return uploadError; }
    public void setUploadError(Throwable error) { this.uploadError = error; }
}
