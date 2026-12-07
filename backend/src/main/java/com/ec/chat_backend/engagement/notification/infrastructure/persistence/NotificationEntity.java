package com.ec.chat_backend.engagement.notification.infrastructure.persistence;

import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Map;
import lombok.*;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEntity {
    @Id
    private String id;

    @Column(nullable = false)
    private String recipientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    private String icon;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean isRead;

    @ElementCollection
    @CollectionTable(name = "notification_metadata", joinColumns = @JoinColumn(name = "notification_id"))
    @MapKeyColumn(name = "meta_key")
    @Column(name = "meta_value")
    private Map<String, String> metadata;
}
