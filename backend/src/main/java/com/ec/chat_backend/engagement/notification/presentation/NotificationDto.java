package com.ec.chat_backend.engagement.notification.presentation;

import lombok.Builder;
import lombok.Getter;
import java.util.Map;

/**
 * API representation of a notification returned to an authenticated client.
 */
@Getter
@Builder
public class NotificationDto {
    /** Notification identifier. */
    private String id;
    /** Notification category name. */
    private String type;
    /** Short notification title. */
    private String title;
    /** Human-readable notification description. */
    private String description;
    /** Optional icon identifier or URL. */
    private String icon;
    /** ISO-8601 creation timestamp. */
    private String createdAt;
    /** Whether the recipient has marked the notification as read. */
    private boolean read;
    /** Optional notification metadata for client-side context and navigation. */
    private Map<String, String> metadata;
}
