package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import com.ec.chat_backend.communication.messaging.domain.model.MessageStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code message_delivery_status} table.
 */
@Entity
@Table(name = "message_delivery_status")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageDeliveryStatusEntity {
    /** Primary key of the delivery-status row. */
    @Id
    private String id;

    /** Identifier of the message whose delivery is tracked. */
    @Column(name = "message_id", nullable = false, length = 32)
    private String messageId;

    /** Identifier of the recipient whose state is tracked. */
    @Column(name = "user_id", nullable = false, length = 32)
    private String userId;

    /** Recipient-specific message state persisted by enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MessageStatus status;

    /** Delivery acknowledgement timestamp, when available. */
    @Column(name = "delivered_at", columnDefinition = "TIMESTAMPTZ")
    private Instant deliveredAt;

    /** Read acknowledgement timestamp, when available. */
    @Column(name = "read_at", columnDefinition = "TIMESTAMPTZ")
    private Instant readAt;

    /** Timestamp at which this tracking row was created. */
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;
}
