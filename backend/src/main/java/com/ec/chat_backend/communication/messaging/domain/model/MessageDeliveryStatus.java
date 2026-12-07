package com.ec.chat_backend.communication.messaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDeliveryStatus {
    private String id;
    private String messageId;
    private String userId;
    private MessageStatus status;
    private Instant deliveredAt;
    private Instant readAt;
    private Instant createdAt;

    public MessageDeliveryStatus(String messageId, String userId) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.messageId = messageId;
        this.userId = userId;
        this.status = MessageStatus.SENT;
        this.createdAt = Instant.now();
    }

    public void markAsDelivered() {
        if (this.status == MessageStatus.SENT) {
            this.status = MessageStatus.DELIVERED;
            this.deliveredAt = Instant.now();
        }
    }

    public void markAsRead() {
        this.status = MessageStatus.READ;
        this.readAt = Instant.now();
    }
}
