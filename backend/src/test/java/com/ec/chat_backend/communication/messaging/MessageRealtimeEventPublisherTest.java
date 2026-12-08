package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEventPublisher;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.RealtimeOutboxJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;

/**
 * Unit tests for durable message lifecycle event creation.
 */
class MessageRealtimeEventPublisherTest {

    /** Mock persistence boundary for the transactional outbox. */
    private RealtimeOutboxJpaRepository outboxRepository;

    /** Publisher under test. */
    private MessageRealtimeEventPublisher publisher;

    /** JSON mapper used by the production event serializer. */
    private ObjectMapper objectMapper;

    /**
     * Creates an isolated publisher fixture.
     */
    @BeforeEach
    void setUp() {
        outboxRepository = mock(RealtimeOutboxJpaRepository.class);
        objectMapper = mock(ObjectMapper.class);
        when(objectMapper.writeValueAsString(any())).thenReturn("{\\\"eventId\\\":\\\"event-1\\\"}");
        publisher = new MessageRealtimeEventPublisher(objectMapper, outboxRepository);
    }

    /**
     * Persists a versioned event envelope with a stable identifier and conversation scope.
     *
     * @throws Exception when the stored JSON cannot be deserialized
     */
    @Test
    void publishCreatedPersistsSerializedEventInOutbox() throws Exception {
        Message message = new Message(
                "conversation-1",
                "user-1",
                "Hello",
                "client-message-1");

        publisher.publishCreated(message);

        ArgumentCaptor<RealtimeOutboxEventEntity> captor =
                ArgumentCaptor.forClass(RealtimeOutboxEventEntity.class);
        verify(outboxRepository).save(captor.capture());

        RealtimeOutboxEventEntity stored = captor.getValue();
        assertNotNull(stored.getEventId());
        assertEquals("MESSAGE_CREATED", stored.getEventType());
        assertEquals("conversation-1", stored.getConversationId());
        assertEquals(0, stored.getAttempts());
        assertNull(stored.getPublishedAt());

        ArgumentCaptor<MessageRealtimeEvent> eventCaptor =
                ArgumentCaptor.forClass(MessageRealtimeEvent.class);
        verify(objectMapper).writeValueAsString(eventCaptor.capture());
        MessageRealtimeEvent event = eventCaptor.getValue();
        assertEquals(stored.getEventId(), event.eventId());
        assertEquals("MESSAGE_CREATED", event.eventType());
        assertEquals("conversation-1", event.conversationId());
        assertNotNull(event.payload().id());
        assertEquals("{\\\"eventId\\\":\\\"event-1\\\"}", stored.getPayload());
    }
}
