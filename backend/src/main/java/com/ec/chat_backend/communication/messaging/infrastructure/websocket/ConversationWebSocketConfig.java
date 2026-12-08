package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Registers the authenticated raw WebSocket endpoint for conversation events.
 *
 * <p>The normal stateless Spring Security resource-server filter chain protects the
 * HTTP upgrade request. Clients must provide the same {@code Authorization: Bearer}
 * access token used by the REST API. Browser origins are restricted to the explicitly
 * configured CORS origin allow-list; native clients that omit an Origin header are
 * supported.
 */
@Configuration
@EnableWebSocket
public class ConversationWebSocketConfig implements WebSocketConfigurer {

    /** Handler that authenticates subscriptions and distributes committed message events. */
    private final ConversationWebSocketHandler conversationWebSocketHandler;

    /** Explicitly trusted browser origins. */
    private final String allowedOrigins;

    /**
     * Creates the endpoint configuration.
     *
     * @param conversationWebSocketHandler authenticated conversation event handler
     * @param allowedOrigins comma-separated trusted browser origins
     */
    public ConversationWebSocketConfig(
            ConversationWebSocketHandler conversationWebSocketHandler,
            @Value("${app.cors.allowed-origins:}") String allowedOrigins) {
        this.conversationWebSocketHandler = conversationWebSocketHandler;
        this.allowedOrigins = allowedOrigins;
    }

    /**
     * Registers the conversation event endpoint and its browser-origin policy.
     *
     * @param registry Spring WebSocket handler registry
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
        registry.addHandler(conversationWebSocketHandler, "/ws/conversations")
                .setAllowedOrigins(origins.toArray(String[]::new));
    }
}
