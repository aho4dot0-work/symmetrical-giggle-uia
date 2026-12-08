package com.app.chatapp.conversation.domain.model;

import java.util.List;

/**
 * Represents message data used by the conversation feature.
 */
public class Message {
    /**
     * stable identifier.
     */
    private final String id;
    /**
     * message body text.
     */
    private final String content;
    /**
     * identifier of the message author.
     */
    private final String senderId;
    /**
     * client-generated idempotency identifier.
     */
    private final String clientMessageId;
    /**
     * message creation timestamp.
     */
    private final long createdAt;
    /**
     * message delivery state.
     */
    private final String status; // SENDING, SENT, DELIVERED, READ, FAILED
    /**
     * last edit timestamp, or null when unchanged.
     */
    private final Long editedAt;
    /**
     * deletion timestamp, or null while active.
     */
    private final Long deletedAt;
    /**
     * identifier of the message being replied to.
     */
    private final String replyToId;
    /**
     * quoted message, when present.
     */
    private final Message replyTo;
    /**
     * attachments associated with the message.
     */
    private final List<Attachment> attachments;
    /**
     * reactions associated with the message.
     */
    private final List<Reaction> reactions;
    /**
     * current attachment upload percentage.
     */
    private int uploadProgress = 0;
    /**
     * whether attachment upload is active.
     */
    private boolean isUploading = false;
    /**
     * last attachment upload failure, if any.
     */
    private Throwable uploadError = null;

    /**
     * Creates a message model using the supplied values.
     *
     * @param id stable model identifier
     *
     * @param content message body
     *
     * @param senderId message author identifier
     *
     * @param createdAt creation timestamp
     *
     * @param status membership or delivery status
     */
    public Message(String id, String content, String senderId, long createdAt, String status) {
        this(id, content, senderId, null, createdAt, status, null, null, null, null, null, null);
    }

    /**
     * Creates a message model using the supplied values.
     *
     * @param id stable model identifier
     *
     * @param content message body
     *
     * @param senderId message author identifier
     *
     * @param clientMessageId client idempotency identifier
     *
     * @param createdAt creation timestamp
     *
     * @param status membership or delivery status
     *
     * @param editedAt edit timestamp
     *
     * @param deletedAt deletion timestamp
     */
    public Message(String id, String content, String senderId, String clientMessageId, long createdAt, String status, Long editedAt, Long deletedAt) {
        this(id, content, senderId, clientMessageId, createdAt, status, editedAt, deletedAt, null, null, null, null);
    }

    /**
     * Creates a message model using the supplied values.
     *
     * @param id stable model identifier
     *
     * @param content message body
     *
     * @param senderId message author identifier
     *
     * @param clientMessageId client idempotency identifier
     *
     * @param createdAt creation timestamp
     *
     * @param status membership or delivery status
     *
     * @param editedAt edit timestamp
     *
     * @param deletedAt deletion timestamp
     *
     * @param attachments message attachments
     */
    public Message(String id, String content, String senderId, String clientMessageId, long createdAt, String status, Long editedAt, Long deletedAt, List<Attachment> attachments) {
        this(id, content, senderId, clientMessageId, createdAt, status, editedAt, deletedAt, null, null, attachments, null);
    }

    /**
     * Creates a message model using the supplied values.
     *
     * @param id stable model identifier
     *
     * @param content message body
     *
     * @param senderId message author identifier
     *
     * @param clientMessageId client idempotency identifier
     *
     * @param createdAt creation timestamp
     *
     * @param status membership or delivery status
     *
     * @param editedAt edit timestamp
     *
     * @param deletedAt deletion timestamp
     *
     * @param replyToId replied-to message identifier
     *
     * @param replyTo quoted message
     *
     * @param attachments message attachments
     *
     * @param reactions message reactions
     */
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

    /**
     * Creates a message model using the supplied values.
     *
     * @param id stable model identifier
     *
     * @param content message body
     *
     * @param senderId message author identifier
     *
     * @param clientMessageId client idempotency identifier
     *
     * @param createdAt creation timestamp
     *
     * @param status membership or delivery status
     *
     * @param editedAt edit timestamp
     *
     * @param deletedAt deletion timestamp
     *
     * @param replyToId replied-to message identifier
     *
     * @param replyTo quoted message
     *
     * @param attachments message attachments
     *
     * @param reactions message reactions
     *
     * @param uploadProgress attachment upload percentage
     *
     * @param isUploading whether attachment upload is active
     *
     * @param uploadError last attachment upload error
     */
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

    /**
     * Returns stable identifier.
     *
     * @return stable identifier.
     */
    public String getId() { return id; }
    /**
     * Returns message body text.
     *
     * @return message body text.
     */
    public String getContent() { return content; }
    /**
     * Returns identifier of the message author.
     *
     * @return identifier of the message author.
     */
    public String getSenderId() { return senderId; }
    /**
     * Returns client-generated idempotency identifier.
     *
     * @return client-generated idempotency identifier.
     */
    public String getClientMessageId() { return clientMessageId; }
    /**
     * Returns message creation timestamp.
     *
     * @return message creation timestamp.
     */
    public long getCreatedAt() { return createdAt; }
    /**
     * Returns participant membership status.
     *
     * @return participant membership status.
     */
    public String getStatus() { return status; }
    /**
     * Returns last edit timestamp, or null when unchanged.
     *
     * @return last edit timestamp, or null when unchanged.
     */
    public Long getEditedAt() { return editedAt; }
    /**
     * Returns deletion timestamp, or null while active.
     *
     * @return deletion timestamp, or null while active.
     */
    public Long getDeletedAt() { return deletedAt; }
    /**
     * Returns edited value.
     *
     * @return edited value.
     */
    public boolean isEdited() { return editedAt != null; }
    /**
     * Returns deleted value.
     *
     * @return deleted value.
     */
    public boolean isDeleted() { return deletedAt != null; }
    /**
     * Returns identifier of the message being replied to.
     *
     * @return identifier of the message being replied to.
     */
    public String getReplyToId() { return replyToId; }
    /**
     * Returns quoted message, when present.
     *
     * @return quoted message, when present.
     */
    public Message getReplyTo() { return replyTo; }
    /**
     * Returns attachments associated with the message.
     *
     * @return attachments associated with the message.
     */
    public List<Attachment> getAttachments() { return attachments; }
    /**
     * Returns reactions associated with the message.
     *
     * @return reactions associated with the message.
     */
    public List<Reaction> getReactions() { return reactions; }
    /**
     * Returns current attachment upload percentage.
     *
     * @return current attachment upload percentage.
     */
    public int getUploadProgress() { return uploadProgress; }
    /**
     * Updates the uploadProgress value.
     *
     * @param progress new upload progress percentage.
     */
    public void setUploadProgress(int progress) { this.uploadProgress = progress; }
    /**
     * Returns whether upload remains active.
     *
     * @return whether upload remains active.
     */
    public boolean isUploading() { return isUploading; }
    /**
     * Updates the uploading value.
     *
     * @param uploading whether upload remains active.
     */
    public void setUploading(boolean uploading) { isUploading = uploading; }
    /**
     * Returns last attachment upload failure, if any.
     *
     * @return last attachment upload failure, if any.
     */
    public Throwable getUploadError() { return uploadError; }
    /**
     * Updates the uploadError value.
     *
     * @param error error value.
     */
    public void setUploadError(Throwable error) { this.uploadError = error; }
}
