package com.ec.chat_backend.communication.messaging.application.event;

import com.ec.chat_backend.communication.messaging.domain.model.Message;
import java.time.Instant;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Creates immutable real-time message events and hands them to Spring's event system.
 *
 * <p>Consumers must use transaction-bound listeners so events are delivered only after
 * the message transaction commits successfully.
 */
@Component
public class MessageRealtimeEventPublisher {

    /** Spring application event publisher. */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Creates the publisher.
     *
     * @param applicationEventPublisher Spring event publication boundary
     */
    public MessageRealtimeEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Publishes a message-created event candidate within the current transaction.
     *
     * @param message newly persisted message
     */
    public void publishCreated(Message message) {
        publish("MESSAGE_CREATED", message);
    }

    /**
     * Publishes a message-updated event candidate within the current transaction.
     *
     * @param message updated message
     */
    public void publishUpdated(Message message) {
        publish("MESSAGE_UPDATED", message);
    }

    /**
     * Publishes a message-deleted event candidate within the current transaction.
     *
     * @param message soft-deleted message
     */
    public void publishDeleted(Message message) {
        publish("MESSAGE_DELETED", message);
    }

    /**
     * Creates the common versioned event envelope.
     *
     * @param eventType stable event type
     * @param message message aggregate after the requested operation
     */
    private void publish(String eventType, Message message) {
        MessageRealtimeEvent event = new MessageRealtimeEvent(
                UUID.randomUUID().toString(),
                eventType,
                Instant.now(),
                message.getConversationId(),
                1,
                MessageRealtimePayload.from(message));
        applicationEventPublisher.publishEvent(event);
    }
}
