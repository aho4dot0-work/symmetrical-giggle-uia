package com.ec.chat_backend.engagement.notification.infrastructure.persistence;

import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Map;
import lombok.*;

/**
 * JPA entity mapped to the {@code notifications} table.
 *
 * <p>Notification metadata is stored as a collection of key/value rows.
 */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEntity {
    @Id
    /** Primary key of the notification row. */
    private String id;

    @Column(nullable = false)
    /** Identifier of the account that receives the notification. */
    private String recipientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    /** Persisted notification category. */
    private NotificationType type;

    @Column(nullable = false)
    /** Short notification title. */
    private String title;

    @Column(nullable = false, length = 1000)
    /** Human-readable notification description. */
    private String description;

    /** Optional icon identifier or URL. */
    private String icon;

    @Column(nullable = false)
    /** Creation timestamp used for notification ordering. */
    private Instant createdAt;

    @Column(nullable = false)
    /** Whether the recipient has marked the notification as read. */
    private boolean isRead;

    @ElementCollection
    @CollectionTable(name = "notification_metadata", joinColumns = @JoinColumn(name = "notification_id"))
    @MapKeyColumn(name = "meta_key")
    @Column(name = "meta_value")
    /** Optional key/value metadata stored in the notification_metadata collection table. */
    private Map<String, String> metadata;
}
