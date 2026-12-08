package com.ec.chat_backend.communication.messaging.application.event;

import java.time.Instant;

/**
 * Versioned event envelope delivered to authorized conversation subscribers.
 *
 * @param eventId globally unique event identifier for client-side deduplication
 * @param eventType stable event type such as MESSAGE_CREATED or MESSAGE_UPDATED
 * @param occurredAt event creation timestamp
 * @param conversationId conversation whose subscribers may receive the event
 * @param schemaVersion payload schema version
 * @param payload public message transport representation
 */
public record MessageRealtimeEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        String conversationId,
        int schemaVersion,
        MessageRealtimePayload payload) {
}
