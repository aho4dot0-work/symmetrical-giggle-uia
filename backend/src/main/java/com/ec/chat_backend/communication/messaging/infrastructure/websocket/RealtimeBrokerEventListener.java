package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
     * @param serializedEvent serialized versioned message event
     */
    @RabbitListener(queues = "#{@realtimeEventsQueue.name}")
    public void onRealtimeEvent(String serializedEvent) {
        try {
            webSocketHandler.onMessageEvent(
                    objectMapper.readValue(serializedEvent, MessageRealtimeEvent.class));
        } catch (RuntimeException exception) {
            log.error("Discarding an invalid real-time broker event", exception);
        }
    }
}
