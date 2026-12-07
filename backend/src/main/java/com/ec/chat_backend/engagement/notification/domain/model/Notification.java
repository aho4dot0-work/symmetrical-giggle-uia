package com.ec.chat_backend.engagement.notification.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Notification {
    private String id;
    private String recipientId;
    private NotificationType type;
    private String title;
    private String description;
    private String icon;
    private Instant createdAt;
    private boolean read;
    private java.util.Map<String, String> metadata;
}
