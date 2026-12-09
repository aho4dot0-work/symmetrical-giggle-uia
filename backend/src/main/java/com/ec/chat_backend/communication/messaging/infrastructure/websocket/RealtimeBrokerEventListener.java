package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Receives fan-out events from the queue dedicated to this Backend instance.
 *
 * <p>The listener is created only when broker integration is enabled. Keeping
 * this adapter separate from the WebSocket handler prevents disabled test or
 * local contexts from resolving a queue bean that is intentionally absent.
 */
@Component
@ConditionalOnProperty(prefix = "app.realtime.broker", name = "enabled", havingValue = "true")
public class RealtimeBrokerEventListener {

    /** Logger for malformed broker messages. */
    private static final Logger log = LoggerFactory.getLogger(RealtimeBrokerEventListener.class);

    /** JSON parser for the versioned event envelope. */
    private final ObjectMapper objectMapper;

    /** Local WebSocket session dispatcher. */
    private final ConversationWebSocketHandler webSocketHandler;

    /**
     * Creates the broker listener.
     *
     * @param objectMapper configured JSON mapper
     * @param webSocketHandler local session event dispatcher
     */
    public RealtimeBrokerEventListener(
            ObjectMapper objectMapper,
            ConversationWebSocketHandler webSocketHandler) {
        this.objectMapper = objectMapper;
        this.webSocketHandler = webSocketHandler;
    }

    /**
     * Parses a broker message and dispatches it to this instance's authorized sessions.
     *
     * <p>Malformed event payloads are rejected without requeue because retrying an
     * invalid envelope cannot make it valid. Runtime failures from event dispatch
     * propagate to the listener container so transient authorization or delivery
     * failures can be retried by RabbitMQ instead of silently losing the event.
     *
     * @param serializedEvent serialized versioned message event
     * @throws AmqpRejectAndDontRequeueException when the event payload is malformed or uses an unsupported schema version
     */
    @RabbitListener(queues = "#{@realtimeEventsQueue.name}")
    public void onRealtimeEvent(String serializedEvent) {
        MessageRealtimeEvent event;
        try {
            event = objectMapper.readValue(serializedEvent, MessageRealtimeEvent.class);
        } catch (RuntimeException exception) {
            log.error("Rejecting an invalid real-time broker event", exception);
            throw new AmqpRejectAndDontRequeueException(
                    "The real-time broker event contains invalid JSON", exception);
        }

        if (event == null
                || event.eventId() == null
                || event.eventId().isBlank()
                || !("MESSAGE_CREATED".equals(event.eventType())
                        || "MESSAGE_UPDATED".equals(event.eventType())
                        || "MESSAGE_DELETED".equals(event.eventType()))
                || event.occurredAt() == null
                || event.conversationId() == null
                || event.conversationId().isBlank()
                || event.schemaVersion() != 1
                || event.payload() == null
                || event.payload().id() == null
                || event.payload().id().isBlank()
                || event.payload().conversationId() == null
                || !event.conversationId().equals(event.payload().conversationId())
                || event.payload().version() == null
                || event.payload().version() < 0) {
            throw new AmqpRejectAndDontRequeueException(
                    "The real-time broker event has an invalid envelope");
        }

        webSocketHandler.onMessageEvent(event);
    }
}
