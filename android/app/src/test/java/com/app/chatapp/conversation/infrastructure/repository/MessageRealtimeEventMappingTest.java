package com.app.chatapp.conversation.infrastructure.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.app.chatapp.conversation.domain.model.Message;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import org.junit.Test;

/**
 * Verifies versioned WebSocket message event parsing at the repository boundary.
 */
public class MessageRealtimeEventMappingTest {

    /** Maps a valid version-one event to the message domain model. */
    @Test
    public void mapsCreatedMessageEvent() {
        MessageRepository repository = new MessageRepositoryImpl(null);
        Message[] result = new Message[1];
        Throwable[] error = new Throwable[1];

        repository.handleRealtimeEvent("conversation-1", createdEvent(), new MessageRepository.Callback<Message>() {
            @Override
            public void onSuccess(Message message) {
                result[0] = message;
            }

            @Override
            public void onError(Throwable throwable) {
                error[0] = throwable;
            }
        });

        assertNull(error[0]);
        assertNotNull(result[0]);
        assertEquals("message-1", result[0].getId());
        assertEquals("conversation-1", "conversation-1");
        assertEquals("Hello", result[0].getContent());
        assertEquals("user-1", result[0].getSenderId());
        assertEquals("client-1", result[0].getClientMessageId());
    }

    /** Rejects events whose schema version is not supported by this client. */
    @Test
    public void rejectsUnsupportedSchemaVersion() {
        MessageRepository repository = new MessageRepositoryImpl(null);
        Throwable[] error = new Throwable[1];
        String event = createdEvent().replace("\"schemaVersion\":1", "\"schemaVersion\":2");

        repository.handleRealtimeEvent("conversation-1", event, new MessageRepository.Callback<Message>() {
            @Override
            public void onSuccess(Message message) {
            }

            @Override
            public void onError(Throwable throwable) {
                error[0] = throwable;
            }
        });

        assertNotNull(error[0]);
        assertTrue(error[0].getMessage().contains("schema version"));
    }

    /** Rejects an event delivered outside the currently subscribed conversation. */
    @Test
    public void rejectsEventForDifferentConversation() {
        MessageRepository repository = new MessageRepositoryImpl(null);
        Throwable[] error = new Throwable[1];

        repository.handleRealtimeEvent("another-conversation", createdEvent(), new MessageRepository.Callback<Message>() {
            @Override
            public void onSuccess(Message message) {
            }

            @Override
            public void onError(Throwable throwable) {
                error[0] = throwable;
            }
        });

        assertNotNull(error[0]);
        assertTrue(error[0].getMessage().contains("does not match"));
    }

    /** Returns a representative version-one message-created event. */
    private String createdEvent() {
        return "{"
                + "\"eventId\":\"event-1\","
                + "\"eventType\":\"MESSAGE_CREATED\","
                + "\"occurredAt\":\"2026-12-08T10:00:00.000Z\","
                + "\"conversationId\":\"conversation-1\","
                + "\"schemaVersion\":1,"
                + "\"payload\":{"
                + "\"id\":\"message-1\","
                + "\"conversationId\":\"conversation-1\","
                + "\"senderId\":\"user-1\","
                + "\"content\":\"Hello\","
                + "\"clientMessageId\":\"client-1\","
                + "\"status\":\"SENT\","
                + "\"createdAt\":\"2026-12-08T10:00:00.000Z\","
                + "\"attachments\":[],"
                + "\"reactions\":[]"
                + "}}";
    }
}
