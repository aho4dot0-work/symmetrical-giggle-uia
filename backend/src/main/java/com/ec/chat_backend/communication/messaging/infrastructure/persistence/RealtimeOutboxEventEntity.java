package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Durable record of a message lifecycle event awaiting broker publication.
 *
 * <p>The entity is inserted in the same database transaction as the message
 * mutation. Publication is retried independently until the broker accepts it.
 */
@Entity
@Table(name = "realtime_outbox_events")
public class RealtimeOutboxEventEntity {

    /** Stable event identifier shared with WebSocket consumers for deduplication. */
    @Id
    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    /** Versioned message lifecycle event type. */
    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    /** Conversation whose subscribers should receive the event. */
    @Column(name = "conversation_id", nullable = false, length = 32)
    private String conversationId;

    /** Serialized immutable event envelope. */
    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    /** Time when the event was first persisted. */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Earliest time at which a failed event may be retried. */
    @Column(name = "available_at", nullable = false)
    private Instant availableAt;

    /** Time when the broker accepted publication, or null while pending. */
    @Column(name = "published_at")
    private Instant publishedAt;

    /** Number of failed publication attempts. */
    @Column(name = "attempts", nullable = false)
    private int attempts;

    /** Last broker error, truncated to the database column limit. */
    @Column(name = "last_error", length = 1000)
    private String lastError;

    /** Required by JPA. */
    protected RealtimeOutboxEventEntity() {
    }

    /**
     * Creates a pending outbox record.
     *
     * @param eventId stable event identifier
     * @param eventType message lifecycle event type
     * @param conversationId target conversation identifier
     * @param payload serialized event envelope
     * @param createdAt event persistence time
     */
    public RealtimeOutboxEventEntity(
            String eventId,
            String eventType,
            String conversationId,
            String payload,
            Instant createdAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.conversationId = conversationId;
        this.payload = payload;
        this.createdAt = createdAt;
        this.availableAt = createdAt;
        this.attempts = 0;
    }

    /** Marks the event as published after broker acknowledgement. */
    public void markPublished() {
        this.publishedAt = Instant.now();
        this.lastError = null;
    }

    /**
     * Schedules a retry after a failed broker publication.
     *
     * @param failure publication failure to retain for diagnostics
     * @param retryAt earliest next attempt time
     */
    public void markFailed(Throwable failure, Instant retryAt) {
        this.attempts++;
        this.availableAt = retryAt;
        String message = failure.getMessage();
        this.lastError = message == null
                ? failure.getClass().getSimpleName()
                : message.substring(0, Math.min(message.length(), 1000));
    }

    /** @return stable event identifier */
    public String getEventId() { return eventId; }

    /** @return message lifecycle event type */
    public String getEventType() { return eventType; }

    /** @return target conversation identifier */
    public String getConversationId() { return conversationId; }

    /** @return serialized event envelope */
    public String getPayload() { return payload; }

    /** @return event creation time */
    public Instant getCreatedAt() { return createdAt; }

    /** @return earliest eligible publication time */
    public Instant getAvailableAt() { return availableAt; }

    /** @return publication time, or null while pending */
    public Instant getPublishedAt() { return publishedAt; }

    /** @return number of failed publication attempts */
    public int getAttempts() { return attempts; }

    /** @return last publication failure, if any */
    public String getLastError() { return lastError; }
}
