package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimePayload;
import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * Unit tests for authenticated conversation WebSocket subscriptions and event fan-out.
 */
class ConversationWebSocketHandlerTest {

    /** Conversation identifier used by subscription fixtures. */
    private static final String CONVERSATION_ID = "conversation-1";

    /** Authenticated principal name used by session fixtures. */
    private static final String USER_ID = "user-1";

    /** Authorization boundary mocked by the handler tests. */
    private MessageAuthorizationService authorizationService;

    /** WebSocket handler under test. */
    private ConversationWebSocketHandler handler;

    /** Session attributes retained for the lifetime of the test session. */
    private Map<String, Object> sessionAttributes;

    /** Mock WebSocket session with an authenticated principal. */
    private WebSocketSession session;

    /**
     * Creates a fresh handler and authenticated session fixture.
     */
    @BeforeEach
    void setUp() {
        authorizationService = mock(MessageAuthorizationService.class);
        handler = new ConversationWebSocketHandler(new ObjectMapper(), authorizationService);
        sessionAttributes = new HashMap<>();
        session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn("session-1");
        when(session.getPrincipal()).thenReturn(() -> USER_ID);
        when(session.getAttributes()).thenReturn(sessionAttributes);
        when(session.isOpen()).thenReturn(true);
        handler.afterConnectionEstablished(session);
    }

    /**
     * Registers a session only after active conversation membership is verified.
     *
     * @throws Exception if WebSocket command processing fails
     */
    @Test
    void subscribeAuthorizesPrincipalBeforeRegisteringSession() throws Exception {
        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));

        verify(authorizationService).requireActiveParticipant(CONVERSATION_ID, USER_ID);
        handler.onMessageEvent(createEvent());
        verify(session).sendMessage(any(TextMessage.class));
    }

    /**
     * Rejects a subscription when the authenticated account is not an active member.
     *
     * @throws Exception if WebSocket command processing fails
     */
    @Test
    void subscribeRejectsUnauthorizedConversation() throws Exception {
        when(authorizationService.requireActiveParticipant(CONVERSATION_ID, USER_ID))
                .thenThrow(new IllegalStateException("membership required"));

        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));

        verify(session).sendMessage(any(TextMessage.class));
        handler.onMessageEvent(createEvent());
        verify(session, never()).sendMessage(
                org.mockito.ArgumentMatchers.argThat(message ->
                        message instanceof TextMessage text
                                && text.getPayload().contains("MESSAGE_CREATED")));
    }

    /**
     * Removes a session subscription when the client unsubscribes.
     *
     * @throws Exception if WebSocket command processing fails
     */
    @Test
    void unsubscribeStopsSubsequentEventDelivery() throws Exception {
        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));
        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"UNSUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));

        handler.onMessageEvent(createEvent());

        verify(session, never()).sendMessage(
                org.mockito.ArgumentMatchers.argThat(message ->
                        message instanceof TextMessage text
                                && text.getPayload().contains("MESSAGE_CREATED")));
    }

    /**
     * Responds with a generic protocol error when the command is malformed JSON.
     *
     * @throws Exception if WebSocket command processing fails
     */
    @Test
    void rejectsMalformedJsonCommand() throws Exception {
        handler.handleTextMessage(session, new TextMessage("{"));

        verify(session).sendMessage(any(TextMessage.class));
        verify(authorizationService, never()).requireActiveParticipant(any(), any());
    }

    /**
     * Rejects valid JSON values that are not command objects.
     *
     * @throws Exception if WebSocket command processing fails
     */
    @Test
    void rejectsNonObjectJsonCommand() throws Exception {
        handler.handleTextMessage(session, new TextMessage("null"));

        verify(session).sendMessage(any(TextMessage.class));
        verify(authorizationService, never()).requireActiveParticipant(any(), any());
    }

    /**
     * Rejects subscription attempts without an authenticated session principal.
     *
     * @throws Exception if WebSocket command processing fails
     */
    @Test
    void rejectsSubscriptionWithoutPrincipal() throws Exception {
        when(session.getPrincipal()).thenReturn(null);

        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));

        verify(session).sendMessage(any(TextMessage.class));
        verify(authorizationService, never()).requireActiveParticipant(any(), any());
    }

    /**
     * Removes and closes a subscriber whose conversation membership was revoked.
     *
     * @throws Exception if WebSocket command processing fails
     */
    @Test
    void revokedMembershipStopsEventDeliveryAndClosesSession() throws Exception {
        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));
        when(authorizationService.requireActiveParticipant(CONVERSATION_ID, USER_ID))
                .thenThrow(new IllegalStateException("membership revoked"));

        handler.onMessageEvent(createEvent());

        verify(session).close(org.springframework.web.socket.CloseStatus.POLICY_VIOLATION);
        verify(session, never()).sendMessage(
                org.mockito.ArgumentMatchers.argThat(message ->
                        message instanceof TextMessage text
                                && text.getPayload().contains("MESSAGE_CREATED")));
    }

    /**
     * Does not deliver events to a session whose authenticated principal disappeared.
     */
    @Test
    void missingPrincipalStopsEventDelivery() throws Exception {
        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));
        when(session.getPrincipal()).thenReturn(null);

        handler.onMessageEvent(createEvent());

        verify(session, never()).sendMessage(any(TextMessage.class));
    }

    /**
     * Stops delivery when a session has a blank authenticated principal name.
     */
    @Test
    void blankPrincipalNameStopsEventDelivery() throws Exception {
        handler.handleTextMessage(
                session,
                new TextMessage("{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}"));
        when(session.getPrincipal()).thenReturn(() -> " ");

        handler.onMessageEvent(createEvent());

        verify(authorizationService, never()).requireActiveParticipant(CONVERSATION_ID, " ");
        verify(session, never()).sendMessage(any(TextMessage.class));
    }

    /**
     * Creates a version-one message event for the fixture conversation.
     *
     * @return immutable message event
     */
    private MessageRealtimeEvent createEvent() {
        MessageRealtimePayload payload = new MessageRealtimePayload(
                "message-1",
                CONVERSATION_ID,
                USER_ID,
                "Hello",
                "client-message-1",
                "SENT",
                Instant.now(),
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
                Instant.now(),
                CONVERSATION_ID,
                1,
                payload);
    }
}
