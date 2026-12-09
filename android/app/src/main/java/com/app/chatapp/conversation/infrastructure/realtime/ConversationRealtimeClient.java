package com.app.chatapp.conversation.infrastructure.realtime;

import com.app.chatapp.BuildConfig;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/**
 * Owns the authenticated WebSocket connection for one active conversation.
 *
 * <p>The client subscribes after every successful handshake and reconnects with bounded
 * exponential backoff while the conversation remains active. The access token is read
 * for every connection attempt so a token refreshed by the REST authenticator is used
 * on the next handshake.
 */
public final class ConversationRealtimeClient {

    /** Maximum delay between automatic reconnect attempts. */
    private static final long MAX_RECONNECT_DELAY_SECONDS = 30L;

    /** Initial delay between automatic reconnect attempts. */
    private static final long INITIAL_RECONNECT_DELAY_SECONDS = 1L;

    /** JSON command sent after a successful handshake. */
    private static final String SUBSCRIBE_TEMPLATE =
            "{\"type\":\"SUBSCRIBE\",\"conversationId\":\"%s\"}";

    /** Shared OkHttp client configured with the application's network policy. */
    private final OkHttpClient okHttpClient;

    /** Token storage used to authenticate each handshake. */
    private final AuthPreferences authPreferences;

    /** API base URL used to derive the WebSocket endpoint. */
    private final String apiBaseUrl;

    /** Serial scheduler for reconnect attempts. */
    private final ScheduledExecutorService reconnectExecutor =
            Executors.newSingleThreadScheduledExecutor();

    /** Listener receiving connection and event callbacks. */
    private volatile Listener listener;

    /** Active WebSocket transport, if connected or connecting. */
    private WebSocket webSocket;

    /** Scheduled reconnect task, if one is pending. */
    private ScheduledFuture<?> reconnectTask;

    /** Conversation currently subscribed by this client. */
    private String conversationId;

    /** Number of consecutive failed connection attempts. */
    private int reconnectAttempt;

    /** Whether the caller still wants this connection to remain active. */
    private volatile boolean active;

    /**
     * Creates the real-time client.
     *
     * @param okHttpClient application OkHttp client
     * @param authPreferences access-token storage
     */
    public ConversationRealtimeClient(
            OkHttpClient okHttpClient,
            AuthPreferences authPreferences) {
        this(okHttpClient, authPreferences, BuildConfig.API_BASE_URL);
    }

    /**
     * Creates the client with an explicit API base URL for isolated transport tests.
     *
     * @param okHttpClient application OkHttp client
     * @param authPreferences access-token storage
     * @param apiBaseUrl HTTP API base URL
     */
    ConversationRealtimeClient(
            OkHttpClient okHttpClient,
            AuthPreferences authPreferences,
            String apiBaseUrl) {
        this.okHttpClient = okHttpClient;
        this.authPreferences = authPreferences;
        this.apiBaseUrl = apiBaseUrl;
    }

    /**
     * Opens a connection and subscribes to the requested conversation.
     *
     * @param conversationId conversation to subscribe to
     * @param listener connection and event listener
     */
    public synchronized void connect(String conversationId, Listener listener) {
        disconnect();
        if (conversationId == null || conversationId.trim().isEmpty()) {
            return;
        }
        this.conversationId = conversationId;
        this.listener = listener;
        this.active = true;
        this.reconnectAttempt = 0;
        connectInternal();
    }

    /**
     * Closes the connection and prevents automatic reconnection.
     */
    public synchronized void disconnect() {
        active = false;
        if (reconnectTask != null) {
            reconnectTask.cancel(false);
            reconnectTask = null;
        }
        if (webSocket != null) {
            webSocket.close(1000, "Conversation screen stopped");
            webSocket = null;
        }
        conversationId = null;
        listener = null;
        reconnectAttempt = 0;
    }

    /**
     * Shuts down the reconnect scheduler when the owning component is destroyed.
     */
    public synchronized void shutdown() {
        disconnect();
        reconnectExecutor.shutdownNow();
    }

    /**
     * Creates an authenticated WebSocket request and starts the transport.
     */
    private synchronized void connectInternal() {
        if (!active || conversationId == null) {
            return;
        }

        String accessToken = authPreferences.getAccessToken();
        if (accessToken == null || accessToken.trim().isEmpty()) {
            notifyFailure(new IllegalStateException("No access token available for real-time messaging"), 401);
            scheduleReconnect();
            return;
        }

        HttpUrl baseUrl = HttpUrl.parse(apiBaseUrl);
        if (baseUrl == null) {
            notifyFailure(new IllegalStateException("Invalid API base URL"), -1);
            return;
        }

        // OkHttp represents WebSocket upgrade requests with their HTTP(S) URL.
        // newWebSocket performs the protocol upgrade after the HTTP request is built.
        HttpUrl socketUrl = baseUrl.newBuilder()
                .encodedPath("/ws/conversations")
                .query(null)
                .fragment(null)
                .build();

        Request request = new Request.Builder()
                .url(socketUrl)
                .header("Authorization", "Bearer " + accessToken)
                .header("Sec-WebSocket-Protocol", "vdspace.messages.v1")
                .build();

        webSocket = okHttpClient.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket socket, Response response) {
                synchronized (ConversationRealtimeClient.this) {
                    if (!active || socket != webSocket) {
                        socket.close(1000, "Stale connection");
                        return;
                    }
                    reconnectAttempt = 0;
                    socket.send(String.format(SUBSCRIBE_TEMPLATE, escapeJson(conversationId)));
                }
                Listener current = listener;
                if (current != null) {
                    current.onConnected();
                }
            }

            @Override
            public void onMessage(WebSocket socket, String text) {
                Listener current = listener;
                if (current != null && active) {
                    current.onEvent(text);
                }
            }

            @Override
            public void onClosing(WebSocket socket, int code, String reason) {
                socket.close(code, reason);
            }

            @Override
            public void onClosed(WebSocket socket, int code, String reason) {
                synchronized (ConversationRealtimeClient.this) {
                    if (socket != webSocket) {
                        return;
                    }
                    webSocket = null;
                    if (active) {
                        notifyDisconnected();
                        scheduleReconnect();
                    }
                }
            }

            @Override
            public void onFailure(WebSocket socket, Throwable error, Response response) {
                synchronized (ConversationRealtimeClient.this) {
                    if (socket != webSocket) {
                        return;
                    }
                    webSocket = null;
                    if (active) {
                        notifyFailure(error, response == null ? -1 : response.code());
                        scheduleReconnect();
                    }
                }
            }
        });
    }

    /**
     * Schedules the next connection attempt using capped exponential backoff.
     */
    private synchronized void scheduleReconnect() {
        if (!active || reconnectExecutor.isShutdown()
                || (reconnectTask != null && !reconnectTask.isDone())) {
            return;
        }
        long delay = Math.min(
                MAX_RECONNECT_DELAY_SECONDS,
                INITIAL_RECONNECT_DELAY_SECONDS << Math.min(reconnectAttempt, 5));
        reconnectAttempt++;
        reconnectTask = reconnectExecutor.schedule(this::connectInternal, delay, TimeUnit.SECONDS);
    }

    /**
     * Notifies the listener that the transport has disconnected.
     */
    private void notifyDisconnected() {
        Listener current = listener;
        if (current != null) {
            current.onDisconnected();
        }
    }

    /**
     * Notifies the listener of a transport failure.
     *
     * @param error connection failure
     */
    private void notifyFailure(Throwable error, int responseCode) {
        Listener current = listener;
        if (current != null) {
            current.onFailure(error, responseCode);
        }
    }

    /**
     * Escapes a conversation identifier for the small JSON subscription command.
     *
     * @param value raw conversation identifier
     * @return JSON string content
     */
    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /**
     * Receives WebSocket lifecycle callbacks and serialized versioned message events.
     */
    public interface Listener {

        /** Called after the subscription command is sent on an established socket. */
        void onConnected();

        /** Called for each server-sent event envelope. */
        void onEvent(String eventJson);

        /** Called when an established socket closes unexpectedly. */
        void onDisconnected();

        /** Called when a connection attempt fails. */
        void onFailure(Throwable error, int responseCode);
    }
}
