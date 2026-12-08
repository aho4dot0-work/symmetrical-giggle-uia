package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimePayload;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import tools.jackson.databind.ObjectMapper;

/**
 * Tests broker event validation and delivery failure handling.
 */
class RealtimeBrokerEventListenerTest {

    /** JSON parser used to decode broker messages. */
    private ObjectMapper objectMapper;

    /** Local WebSocket event dispatcher. */
    private ConversationWebSocketHandler webSocketHandler;

    /** Broker listener under test. */
    private RealtimeBrokerEventListener listener;

    /**
     * Creates isolated parser and dispatcher dependencies.
     */
    @BeforeEach
    void setUp() {
        objectMapper = mock(ObjectMapper.class);
        webSocketHandler = mock(ConversationWebSocketHandler.class);
        listener = new RealtimeBrokerEventListener(objectMapper, webSocketHandler);
    }

    /**
     * Rejects malformed JSON without repeatedly requeueing a permanently invalid message.
     */
    @Test
    void malformedJsonIsRejectedWithoutRequeue() {
        when(objectMapper.readValue("invalid", MessageRealtimeEvent.class))
                .thenThrow(new IllegalArgumentException("invalid JSON"));

        assertThrows(
                AmqpRejectAndDontRequeueException.class,
                () -> listener.onRealtimeEvent("invalid"));

        verify(webSocketHandler, never()).onMessageEvent(
                org.mockito.ArgumentMatchers.any(MessageRealtimeEvent.class));
    }

    /**
     * Rejects a decoded payload whose required event envelope is incomplete.
     */
    @Test
    void incompleteEventEnvelopeIsRejectedWithoutDispatch() throws Exception {
        when(objectMapper.readValue("null", MessageRealtimeEvent.class)).thenReturn(null);

        assertThrows(
                AmqpRejectAndDontRequeueException.class,
                () -> listener.onRealtimeEvent("null"));

        verify(webSocketHandler, never()).onMessageEvent(
                org.mockito.ArgumentMatchers.any(MessageRealtimeEvent.class));
    }

    /**
     * Propagates dispatch failures so the RabbitMQ listener container can retry delivery.
     *
     * @throws Exception when the test mapper cannot deserialize the event
     */
    @Test
    void transientDispatchFailurePropagatesToBrokerContainer() throws Exception {
        MessageRealtimeEvent event = createEvent();
        when(objectMapper.readValue("event", MessageRealtimeEvent.class)).thenReturn(event);
        doThrow(new IllegalStateException("temporary database failure"))
                .when(webSocketHandler).onMessageEvent(event);

        assertThrows(
                IllegalStateException.class,
                () -> listener.onRealtimeEvent("event"));

        verify(webSocketHandler).onMessageEvent(event);
    }

    /**
     * Forwards a valid event to the local WebSocket dispatcher.
     *
     * @throws Exception when the test mapper cannot deserialize the event
     */
    @Test
    void validEventIsForwardedToWebSocketDispatcher() throws Exception {
        MessageRealtimeEvent event = createEvent();
        when(objectMapper.readValue("event", MessageRealtimeEvent.class)).thenReturn(event);

        listener.onRealtimeEvent("event");

        verify(webSocketHandler).onMessageEvent(event);
    }

    /**
     * Creates a valid version-one event for listener tests.
     *
     * @return event with a complete envelope and message payload
     */
    private MessageRealtimeEvent createEvent() {
        MessageRealtimePayload payload = new MessageRealtimePayload(
                "message-1",
                "conversation-1",
                "sender-1",
                "Hello",
                "client-message-1",
                "SENT",
                Instant.parse("2026-12-08T10:00:00Z"),
                null,
                null,
                null,
                null,
                null,
                0,
                List.of());
        return new MessageRealtimeEvent(
                "event-1",
                "MESSAGE_CREATED",
                Instant.parse("2026-12-08T10:00:00Z"),
                "conversation-1",
                1,
                payload);
    }
}
