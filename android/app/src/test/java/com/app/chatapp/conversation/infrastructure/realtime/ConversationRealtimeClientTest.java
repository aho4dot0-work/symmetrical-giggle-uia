package com.app.chatapp.conversation.infrastructure.realtime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import okhttp3.OkHttpClient;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Verifies authenticated WebSocket handshakes and automatic conversation reconnection.
 */
public class ConversationRealtimeClientTest {

    /** Local HTTP server that upgrades requests to WebSocket connections. */
    private MockWebServer server;

    /** Client instance shut down after each test. */
    private ConversationRealtimeClient realtimeClient;

    /**
     * Starts an isolated local server for transport-level tests.
     *
     * @throws IOException when the local server cannot bind to a port
     */
    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    /**
     * Stops the reconnect scheduler and local server after each test.
     *
     * @throws IOException when the local server cannot be stopped
     */
    @After
    public void tearDown() throws IOException {
        if (realtimeClient != null) {
            realtimeClient.shutdown();
        }
        server.shutdown();
    }

    /**
     * Reconnects after a server close, reads the latest token, and resubscribes.
     *
     * @throws Exception when a WebSocket handshake or callback times out
     */
    @Test
    public void reconnectUsesLatestAccessTokenAndResubscribes() throws Exception {
        AuthPreferences authPreferences = mock(AuthPreferences.class);
        when(authPreferences.getAccessToken()).thenReturn("access-token-1", "access-token-2");

        CountDownLatch firstConnected = new CountDownLatch(1);
        CountDownLatch secondConnected = new CountDownLatch(1);
        CountDownLatch firstSubscriptionReceived = new CountDownLatch(1);
        CountDownLatch secondSubscriptionReceived = new CountDownLatch(1);
        CountDownLatch secondServerClosed = new CountDownLatch(1);
        AtomicReference<WebSocket> firstServerSocket = new AtomicReference<>();
        AtomicReference<String> firstSubscription = new AtomicReference<>();
        AtomicReference<String> secondSubscription = new AtomicReference<>();

        server.enqueue(new MockResponse().withWebSocketUpgrade(new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                firstServerSocket.set(webSocket);
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                firstSubscription.set(text);
                firstSubscriptionReceived.countDown();
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                webSocket.close(code, reason);
            }
        }));
        server.enqueue(new MockResponse().withWebSocketUpgrade(new WebSocketListener() {
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                secondSubscription.set(text);
                secondSubscriptionReceived.countDown();
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                webSocket.close(code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                secondServerClosed.countDown();
            }
        }));

        realtimeClient = new ConversationRealtimeClient(
                new OkHttpClient(),
                authPreferences,
                server.url("/").toString());
        realtimeClient.connect("conversation-1", new ConversationRealtimeClient.Listener() {
            @Override
            public void onConnected() {
                if (firstConnected.getCount() == 1) {
                    firstConnected.countDown();
                } else {
                    secondConnected.countDown();
                }
            }

            @Override
            public void onEvent(String eventJson) {
            }

            @Override
            public void onDisconnected() {
            }

            @Override
            public void onFailure(Throwable error, int responseCode) {
            }
        });

        assertTrue("First WebSocket connection was not established",
                firstConnected.await(5, TimeUnit.SECONDS));
        RecordedRequest firstRequest = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull(firstRequest);
        assertEquals("/ws/conversations", firstRequest.getPath());
        assertEquals("Bearer access-token-1", firstRequest.getHeader("Authorization"));
        assertTrue("First subscription was not sent",
                firstSubscriptionReceived.await(5, TimeUnit.SECONDS));
        assertEquals(
                "{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}",
                firstSubscription.get());

        assertNotNull(firstServerSocket.get());
        assertTrue(firstServerSocket.get().close(1012, "server restart"));

        assertTrue("WebSocket client did not reconnect",
                secondConnected.await(5, TimeUnit.SECONDS));
        RecordedRequest secondRequest = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull(secondRequest);
        assertEquals("/ws/conversations", secondRequest.getPath());
        assertEquals("Bearer access-token-2", secondRequest.getHeader("Authorization"));
        assertTrue("Conversation was not resubscribed after reconnect",
                secondSubscriptionReceived.await(5, TimeUnit.SECONDS));
        assertEquals(
                "{\"type\":\"SUBSCRIBE\",\"conversationId\":\"conversation-1\"}",
                secondSubscription.get());

        realtimeClient.disconnect();
        assertTrue("Second WebSocket connection did not close cleanly",
                secondServerClosed.await(5, TimeUnit.SECONDS));
    }

    /**
     * Prevents a closed conversation screen from triggering another connection attempt.
     *
     * @throws Exception when the initial WebSocket handshake times out
     */
    @Test
    public void disconnectPreventsAutomaticReconnect() throws Exception {
        AuthPreferences authPreferences = mock(AuthPreferences.class);
        when(authPreferences.getAccessToken()).thenReturn("access-token");
        CountDownLatch connected = new CountDownLatch(1);

        CountDownLatch serverClosed = new CountDownLatch(1);
        server.enqueue(new MockResponse().withWebSocketUpgrade(new WebSocketListener() {
            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                webSocket.close(code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                serverClosed.countDown();
            }
        }));

        realtimeClient = new ConversationRealtimeClient(
                new OkHttpClient(),
                authPreferences,
                server.url("/").toString());
        realtimeClient.connect("conversation-2", new ConversationRealtimeClient.Listener() {
            @Override
            public void onConnected() {
                connected.countDown();
            }

            @Override
            public void onEvent(String eventJson) {
            }

            @Override
            public void onDisconnected() {
            }

            @Override
            public void onFailure(Throwable error, int responseCode) {
            }
        });

        assertTrue("Initial WebSocket connection was not established",
                connected.await(5, TimeUnit.SECONDS));
        assertNotNull(server.takeRequest(5, TimeUnit.SECONDS));

        realtimeClient.disconnect();
        assertTrue("WebSocket server did not observe the client close",
                serverClosed.await(5, TimeUnit.SECONDS));

        assertNull("A disconnected conversation unexpectedly reconnected",
                server.takeRequest(1500, TimeUnit.MILLISECONDS));
    }
}
