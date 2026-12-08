package com.ec.chat_backend.communication.messaging.application.event;

import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.RealtimeOutboxJpaRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Creates immutable real-time message events and persists them in the transactional outbox.
 *
 * <p>Outbox persistence joins the message mutation transaction. A message and its
 * corresponding event therefore commit or roll back together, avoiding the loss
 * window created by publishing directly from an in-memory application event.
 */
@Component
public class MessageRealtimeEventPublisher {

    /** JSON serializer for the versioned event envelope. */
    private final ObjectMapper objectMapper;

    /** Durable event store participating in the message transaction. */
    private final RealtimeOutboxJpaRepository outboxRepository;

    /**
     * Creates the publisher with serialization and outbox persistence dependencies.
     *
     * @param objectMapper configured Jackson mapper
     * @param outboxRepository durable outbox repository
     */
    public MessageRealtimeEventPublisher(
            ObjectMapper objectMapper,
            RealtimeOutboxJpaRepository outboxRepository) {
        this.objectMapper = objectMapper;
        this.outboxRepository = outboxRepository;
    }

    /**
     * Persists a message-created event candidate in the current transaction.
     *
     * @param message newly persisted message
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void publishCreated(Message message) {
        publish("MESSAGE_CREATED", message);
    }

    /**
     * Persists a message-updated event candidate in the current transaction.
     *
     * @param message updated message
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void publishUpdated(Message message) {
        publish("MESSAGE_UPDATED", message);
    }

    /**
     * Persists a message-deleted event candidate in the current transaction.
     *
     * @param message soft-deleted message
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void publishDeleted(Message message) {
        publish("MESSAGE_DELETED", message);
    }

    /**
     * Serializes the common versioned event envelope and inserts its outbox record.
     *
     * @param eventType stable event type
     * @param message message aggregate after the requested operation
     */
    private void publish(String eventType, Message message) {
        Instant occurredAt = Instant.now();
        MessageRealtimeEvent event = new MessageRealtimeEvent(
                UUID.randomUUID().toString(),
                eventType,
                occurredAt,
                message.getConversationId(),
                1,
                MessageRealtimePayload.from(message));
        try {
            outboxRepository.save(new RealtimeOutboxEventEntity(
                    event.eventId(),
                    event.eventType(),
                    event.conversationId(),
                    objectMapper.writeValueAsString(event),
                    occurredAt));
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "Could not persist the real-time event in the transactional outbox",
                    exception);
        }
    }
}
