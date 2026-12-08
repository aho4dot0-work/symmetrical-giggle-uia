package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.security.Principal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Maintains authenticated WebSocket subscriptions for conversation message events.
 *
 * <p>Clients send JSON commands with {@code type} equal to {@code SUBSCRIBE} or
 * {@code UNSUBSCRIBE} and a {@code conversationId}. Subscription authorization is
 * evaluated against the authenticated session principal, never a client-supplied user ID.
 * Membership is checked again before each delivery so revoked participants stop receiving
 * subsequent events.
 */
@Component
public class ConversationWebSocketHandler extends TextWebSocketHandler {

    /** Attribute key for the session's subscribed conversation identifiers. */
    private static final String SUBSCRIPTIONS_ATTRIBUTE = "conversationSubscriptions";

    /** Generic protocol error returned for malformed or unauthorized commands. */
    private static final String ERROR_MESSAGE =
            "{\"type\":\"ERROR\",\"code\":\"SUBSCRIPTION_NOT_ALLOWED\"}";

    /** JSON serializer and parser for the WebSocket protocol. */
    private final ObjectMapper objectMapper;

    /** Authorization boundary for conversation membership checks. */
    private final MessageAuthorizationService authorizationService;

    /** Conversation-to-session index used for event fan-out. */
    private final ConcurrentMap<String, Set<WebSocketSession>> subscribers =
            new ConcurrentHashMap<>();

    /**
     * Creates the handler with JSON and authorization dependencies.
     *
     * @param objectMapper configured Jackson mapper
     * @param authorizationService active conversation membership authorization
     */
    public ConversationWebSocketHandler(
            ObjectMapper objectMapper,
            MessageAuthorizationService authorizationService) {
        this.objectMapper = objectMapper;
        this.authorizationService = authorizationService;
    }

    /**
     * Initializes the subscription set for a newly established authenticated session.
     *
     * @param session established WebSocket session
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        session.getAttributes().put(SUBSCRIPTIONS_ATTRIBUTE, ConcurrentHashMap.<String>newKeySet());
    }

    /**
     * Processes a subscribe or unsubscribe command.
     *
     * @param session authenticated WebSocket session
     * @param message incoming JSON command
     * @throws Exception when the WebSocket transport fails
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode command;
        try {
            command = objectMapper.readTree(message.getPayload());
        } catch (RuntimeException exception) {
            sendProtocolError(session);
            return;
        }
        if (command == null || !command.isObject()) {
            sendProtocolError(session);
            return;
        }

        String commandType = command.path("type").asText("");
        String conversationId = command.path("conversationId").asText("");
        if (conversationId.isBlank()
                || (!"SUBSCRIBE".equals(commandType) && !"UNSUBSCRIBE".equals(commandType))) {
            sendProtocolError(session);
            return;
        }

        Set<String> subscriptions = subscriptions(session);
        if ("UNSUBSCRIBE".equals(commandType)) {
            subscriptions.remove(conversationId);
            removeSubscriber(conversationId, session);
            return;
        }

        Principal principal = session.getPrincipal();
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            sendProtocolError(session);
            return;
        }

        try {
            authorizationService.requireActiveParticipant(conversationId, principal.getName());
            subscriptions.add(conversationId);
            subscribers.computeIfAbsent(conversationId, ignored -> ConcurrentHashMap.newKeySet())
                    .add(session);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            sendProtocolError(session);
        }
    }

    /**
     * Removes a closed session from every conversation subscription.
     *
     * @param session closed WebSocket session
     * @param status transport close status
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Set<String> subscriptions = subscriptions(session);
        for (String conversationId : subscriptions) {
            removeSubscriber(conversationId, session);
        }
        subscriptions.clear();
    }

    /**
     * Delivers a message event only after its originating transaction commits.
     *
     * <p>Membership is revalidated immediately before delivery. A participant who has
     * lost access is removed from the conversation subscription.
     *
     * @param event committed message lifecycle event
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMessageEvent(MessageRealtimeEvent event) {
        Set<WebSocketSession> conversationSubscribers = subscribers.get(event.conversationId());
        if (conversationSubscribers == null || conversationSubscribers.isEmpty()) {
            return;
        }

        String serializedEvent;
        try {
            serializedEvent = objectMapper.writeValueAsString(event);
        } catch (RuntimeException exception) {
            return;
        }

        for (WebSocketSession session : conversationSubscribers) {
            Principal principal = session.getPrincipal();
            if (!session.isOpen()
                    || principal == null
                    || principal.getName() == null
                    || principal.getName().isBlank()) {
                removeSubscriber(event.conversationId(), session);
                continue;
            }
            try {
                authorizationService.requireActiveParticipant(
                        event.conversationId(), principal.getName());
                synchronized (session) {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(serializedEvent));
                    }
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                removeSubscriber(event.conversationId(), session);
                try {
                    session.close(CloseStatus.POLICY_VIOLATION);
                } catch (IOException ignored) {
                    // The session is already unusable; the registry entry has been removed.
                }
            } catch (IOException exception) {
                removeSubscriber(event.conversationId(), session);
                try {
                    session.close(CloseStatus.SERVER_ERROR);
                } catch (IOException ignored) {
                    // The session is already unusable; the registry entry has been removed.
                }
            }
        }
    }

    /**
     * Returns the conversation subscription set attached to a session.
     *
     * @param session WebSocket session
     * @return mutable concurrent subscription set
     */
    @SuppressWarnings("unchecked")
    private Set<String> subscriptions(WebSocketSession session) {
        return (Set<String>) session.getAttributes().computeIfAbsent(
                SUBSCRIPTIONS_ATTRIBUTE,
                ignored -> ConcurrentHashMap.<String>newKeySet());
    }

    /**
     * Removes one session from a conversation and deletes empty registry entries.
     *
     * @param conversationId conversation identifier
     * @param session session to remove
     */
    private void removeSubscriber(String conversationId, WebSocketSession session) {
        subscribers.computeIfPresent(conversationId, (ignored, sessions) -> {
            sessions.remove(session);
            return sessions.isEmpty() ? null : sessions;
        });
    }

    /**
     * Sends a generic protocol error without revealing whether a conversation exists.
     *
     * @param session target WebSocket session
     */
    private void sendProtocolError(WebSocketSession session) {
        if (!session.isOpen()) {
            return;
        }
        try {
            synchronized (session) {
                session.sendMessage(new TextMessage(ERROR_MESSAGE));
            }
        } catch (IOException ignored) {
            // A failed response cannot be recovered on this WebSocket session.
        }
    }
}
