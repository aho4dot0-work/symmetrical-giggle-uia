package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for outbox retry and publication state transitions.
 */
class RealtimeOutboxEventEntityTest {

    /**
     * Retains a failed event for retry and clears failure metadata after publication.
     */
    @Test
    void failedPublicationCanBeRetriedAndMarkedPublished() {
        Instant createdAt = Instant.parse("2026-12-08T10:00:00Z");
        Instant retryAt = createdAt.plusSeconds(30);
        RealtimeOutboxEventEntity event = new RealtimeOutboxEventEntity(
                "event-1",
                "MESSAGE_CREATED",
                "conversation-1",
                "{\"eventId\":\"event-1\"}",
                createdAt);

        event.markFailed(new IllegalStateException("broker unavailable"), retryAt);

        assertEquals(1, event.getAttempts());
        assertEquals(retryAt, event.getAvailableAt());
        assertEquals("broker unavailable", event.getLastError());
        assertNull(event.getPublishedAt());

        event.markPublished();

        assertNotNull(event.getPublishedAt());
        assertNull(event.getLastError());
        assertEquals(1, event.getAttempts());
    }

    /**
     * Truncates a broker exception message to the database column limit.
     */
    @Test
    void failureMessageIsBoundedToColumnLength() {
        RealtimeOutboxEventEntity event = new RealtimeOutboxEventEntity(
                "event-2",
                "MESSAGE_UPDATED",
                "conversation-1",
                "{}",
                Instant.now());

        event.markFailed(
                new IllegalStateException("x".repeat(1500)),
                Instant.now().plusSeconds(1));

        assertEquals(1000, event.getLastError().length());
    }
}
