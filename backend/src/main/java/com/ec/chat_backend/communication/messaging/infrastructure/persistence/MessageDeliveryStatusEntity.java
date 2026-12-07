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

@Entity
@Table(name = "message_delivery_status")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageDeliveryStatusEntity {
    @Id
    private String id;

    @Column(name = "message_id", nullable = false, length = 32)
    private String messageId;

    @Column(name = "user_id", nullable = false, length = 32)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MessageStatus status;

    @Column(name = "delivered_at", columnDefinition = "TIMESTAMPTZ")
    private Instant deliveredAt;

    @Column(name = "read_at", columnDefinition = "TIMESTAMPTZ")
    private Instant readAt;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;
}
