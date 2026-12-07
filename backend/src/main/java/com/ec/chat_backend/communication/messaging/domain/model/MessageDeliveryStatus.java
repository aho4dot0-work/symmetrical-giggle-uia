package com.ec.chat_backend.communication.messaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

/**
 * Tracks delivery and read state for one message-recipient pair.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDeliveryStatus {
    /** Unique identifier of this delivery-status record. */
    private String id;
    /** Identifier of the message being tracked. */
    private String messageId;
    /** Identifier of the recipient whose delivery state is tracked. */
    private String userId;
    /** Current delivery state for this recipient. */
    private MessageStatus status;
    /** Time at which delivery was acknowledged, or null before delivery. */
    private Instant deliveredAt;
    /** Time at which the recipient read the message, or null before reading. */
    private Instant readAt;
    /** Time at which this delivery-status record was created. */
    private Instant createdAt;

    /**
     * Creates a recipient delivery record in the initial sent state.
     * @param messageId identifier of the message
     * @param userId identifier of the recipient
     */
    public MessageDeliveryStatus(String messageId, String userId) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.messageId = messageId;
        this.userId = userId;
        this.status = MessageStatus.SENT;
        this.createdAt = Instant.now();
    }

    /**
     * Marks the message as delivered and records the first delivery timestamp.
     * <p>Only a record currently in the sent state is advanced.
     */
    public void markAsDelivered() {
        if (this.status == MessageStatus.SENT) {
            this.status = MessageStatus.DELIVERED;
            this.deliveredAt = Instant.now();
        }
    }

    /** Marks the message as read and records the read timestamp. */
    public void markAsRead() {
        this.status = MessageStatus.READ;
        this.readAt = Instant.now();
    }
}
