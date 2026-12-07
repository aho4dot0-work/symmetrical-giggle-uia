package com.ec.chat_backend.engagement.notification.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain representation of a notification delivered to a user account.
 *
 * <p>Metadata carries application-defined navigation or context values for the client.
 */
@Getter
@Setter
@Builder
public class Notification {
    /** Unique identifier of the notification. */
    private String id;
    /** Identifier of the account that receives the notification. */
    private String recipientId;
    /** Domain event category represented by this notification. */
    private NotificationType type;
    /** Short title displayed to the recipient. */
    private String title;
    /** Human-readable notification description. */
    private String description;
    /** Optional icon identifier or URL used by the client. */
    private String icon;
    /** Time at which the notification was created. */
    private Instant createdAt;
    /** Whether the recipient has marked the notification as read. */
    private boolean read;
    /** Optional string metadata associated with the notification. */
    private java.util.Map<String, String> metadata;
}
