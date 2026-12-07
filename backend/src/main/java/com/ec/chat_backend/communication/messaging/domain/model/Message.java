package com.ec.chat_backend.communication.messaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    private String id;
    private String conversationId;
    private String senderId;
    private String content;
    private String clientMessageId;
    private MessageStatus status;
    private Instant createdAt;
    private Instant editedAt;
    private String editedBy;
    private Instant deletedAt;
    private String deletedBy;
    private String replyToId;
    private Integer version;
    @Builder.Default
    private List<Attachment> attachments = new ArrayList<>();
    @Builder.Default
    private List<MessageReaction> reactions = new ArrayList<>();

    public Message(String conversationId, String senderId, String content, String clientMessageId) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.clientMessageId = clientMessageId;
        this.status = MessageStatus.SENT;
        this.createdAt = Instant.now();
        this.version = 0;
        this.attachments = new ArrayList<>();
    }

    public void edit(String newContent, String editorId) {
        if (this.isDeleted()) {
            throw new IllegalStateException("Cannot edit a deleted message");
        }
        this.content = newContent;
        this.editedAt = Instant.now();
        this.editedBy = editorId;
        this.version = (this.version != null ? this.version : 0) + 1;
    }

    public void delete(String deleterId, String reason) {
        this.deletedAt = Instant.now();
        this.deletedBy = deleterId;
        this.version = (this.version != null ? this.version : 0) + 1;
    }

    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    public void markAsDelivered() {
        if (this.status == MessageStatus.SENT) {
            this.status = MessageStatus.DELIVERED;
        }
    }

    public void markAsRead() {
        this.status = MessageStatus.READ;
    }
}
