package com.ec.chat_backend.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Verifies real-time event fan-out across two independent Backend processes.
 *
 * <p>The two processes share PostgreSQL and RabbitMQ but keep separate WebSocket
 * session registries and distinct broker instance identifiers.
 */
class RealtimeMultiInstanceEndToEndTests extends ApiTestBase {

    /** JSON mapper used by the HTTP and WebSocket test clients. */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** HTTP transport shared by the test's REST and WebSocket clients. */
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /** Type token used to deserialize API responses into JSON maps. */
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    /**
     * Confirms fan-out reaches both processes while each process sends only to local subscriptions.
     *
     * @throws Exception when an API request, WebSocket operation or delivery wait fails
     */
    @Test
    @EnabledIfEnvironmentVariable(named = "REALTIME_SECOND_BASE_URL", matches = "https?://.+")
    @Timeout(value = 240, unit = TimeUnit.SECONDS)
    void routesEventsAcrossProcessesAndKeepsSubscriptionsLocal() throws Exception {
        String secondBaseUrl = normalizeBaseUrl(
                System.getenv("REALTIME_SECOND_BASE_URL"));
        assertNotNull(secondBaseUrl, "REALTIME_SECOND_BASE_URL must identify the second Backend process");

        String password = "P@ssw0rd!";
        String userAEmail = TestUtils.randomEmail("realtime-process-a");
        String userBEmail = TestUtils.randomEmail("realtime-process-b");
        Map<String, Object> registeredA = TestUtils.registerUser(
                userAEmail, password, "Realtime Process A");
        Map<String, Object> registeredB = TestUtils.registerUser(
                userBEmail, password, "Realtime Process B");
        String userAId = (String) registeredA.get("userAccountId");
        String userBId = (String) registeredB.get("userAccountId");
        assertNotNull(userAId);
        assertNotNull(userBId);

        Map<String, Object> authenticationA = TestUtils.loginUser(userAEmail, password);
        Map<String, Object> authenticationB = TestUtils.loginUser(userBEmail, password);
        String accessTokenA = (String) authenticationA.get("accessToken");
        String accessTokenB = (String) authenticationB.get("accessToken");
        assertNotNull(accessTokenA);
        assertNotNull(accessTokenB);

        Map<String, Object> friendRequest = postJson(
                baseUrl,
                "/api/v1/social/friend-requests",
                accessTokenA,
                Map.of("receiverId", userBId, "message", "Realtime process verification"),
                201);
        String friendRequestId = (String) friendRequest.get("id");
        assertNotNull(friendRequestId);
        postWithoutBody(
                baseUrl,
                "/api/v1/social/friend-requests/" + friendRequestId + "/accept",
                accessTokenB,
                200);

        String conversationA = createGroupConversation(
                "process-a-" + UUID.randomUUID(), accessTokenA, userBId);
        String conversationB = createGroupConversation(
                "process-b-" + UUID.randomUUID(), accessTokenA, userBId);

        try (WebSocketConnection firstProcess = WebSocketConnection.connect(baseUrl, accessTokenA);
                WebSocketConnection secondProcess = WebSocketConnection.connect(secondBaseUrl, accessTokenB)) {
            firstProcess.subscribe(conversationA);
            secondProcess.subscribe(conversationA);
            awaitSubscriptionProcessing();

            String sharedMessageId = sendMessage(
                    baseUrl, accessTokenA, conversationA, "Shared fan-out event");
            JsonNode firstSharedEvent = firstProcess.awaitEvent();
            JsonNode secondSharedEvent = secondProcess.awaitEvent();
            assertEvent(firstSharedEvent, conversationA, sharedMessageId);
            assertEvent(secondSharedEvent, conversationA, sharedMessageId);
            firstProcess.assertNoEvent(Duration.ofSeconds(1));
            secondProcess.assertNoEvent(Duration.ofSeconds(1));

            secondProcess.unsubscribe(conversationA);
            secondProcess.subscribe(conversationB);
            awaitSubscriptionProcessing();

            String firstLocalMessageId = sendMessage(
                    baseUrl, accessTokenA, conversationA, "First process local event");
            JsonNode firstLocalEvent = firstProcess.awaitEvent();
            assertEvent(firstLocalEvent, conversationA, firstLocalMessageId);
            secondProcess.assertNoEvent(Duration.ofSeconds(1));

            String secondLocalMessageId = sendMessage(
                    secondBaseUrl, accessTokenB, conversationB, "Second process local event");
            JsonNode secondLocalEvent = secondProcess.awaitEvent();
            assertEvent(secondLocalEvent, conversationB, secondLocalMessageId);
            firstProcess.assertNoEvent(Duration.ofSeconds(1));

            firstProcess.assertNoEvent(Duration.ofSeconds(1));
            secondProcess.assertNoEvent(Duration.ofSeconds(1));
        }
    }

    /**
     * Creates a group conversation and adds the second verified friend.
     *
     * @param name unique conversation name
     * @param accessToken creator access token
     * @param memberId friend account identifier to add
     * @return created conversation identifier
     * @throws Exception when the conversation API returns an unexpected response
     */
    private static String createGroupConversation(
            String name,
            String accessToken,
            String memberId) throws Exception {
        Map<String, Object> conversation = postJson(
                baseUrl,
                "/api/v1/communication/conversations/group",
                accessToken,
                Map.of(
                        "name", name,
                        "description", "Multi-process Realtime verification",
                        "avatarUrl", "http://example.com/avatar.png",
                        "memberIds", List.of()),
                200);
        String conversationId = (String) conversation.get("id");
        assertNotNull(conversationId);
        postWithoutBody(
                baseUrl,
                "/api/v1/communication/conversations/" + conversationId + "/members/" + memberId,
                accessToken,
                200);
        return conversationId;
    }

    /**
     * Sends a message through the selected Backend process.
     *
     * @param targetBaseUrl Backend base URL
     * @param accessToken authenticated participant token
     * @param conversationId target conversation identifier
     * @param content message content
     * @return persisted message identifier
     * @throws Exception when the message API returns an unexpected response
     */
    private static String sendMessage(
            String targetBaseUrl,
            String accessToken,
            String conversationId,
            String content) throws Exception {
        Map<String, Object> response = postJson(
                targetBaseUrl,
                "/api/v1/communication/conversations/" + conversationId + "/messages",
                accessToken,
                Map.of(
                        "content", content,
                        "clientMessageId", UUID.randomUUID().toString()),
                200);
        String messageId = (String) response.get("id");
        assertNotNull(messageId);
        return messageId;
    }

    /**
     * Sends an authenticated JSON POST request and reads its response body.
     *
     * @param targetBaseUrl Backend base URL
     * @param path API path
     * @param accessToken authenticated participant token
     * @param body JSON request body
     * @param expectedStatus expected HTTP status
     * @return response object
     * @throws Exception when the request fails or the response cannot be parsed
     */
    private static Map<String, Object> postJson(
            String targetBaseUrl,
            String path,
            String accessToken,
            Object body,
            int expectedStatus) throws Exception {
        HttpResponse<String> response = sendPost(
                targetBaseUrl, path, accessToken, OBJECT_MAPPER.writeValueAsString(body));
        assertEquals(
                expectedStatus,
                response.statusCode(),
                "POST " + path + " returned HTTP " + response.statusCode() + ": " + response.body());
        return OBJECT_MAPPER.readValue(response.body(), MAP_TYPE);
    }

    /**
     * Sends an authenticated POST request without a JSON body.
     *
     * @param targetBaseUrl Backend base URL
     * @param path API path
     * @param accessToken authenticated participant token
     * @param expectedStatus expected HTTP status
     * @throws Exception when the request fails or returns an unexpected status
     */
    private static void postWithoutBody(
            String targetBaseUrl,
            String path,
            String accessToken,
            int expectedStatus) throws Exception {
        HttpResponse<String> response = sendPost(targetBaseUrl, path, accessToken, null);
        assertEquals(
                expectedStatus,
                response.statusCode(),
                "POST " + path + " returned HTTP " + response.statusCode() + ": " + response.body());
    }

    /**
     * Executes an authenticated POST request against either Backend process.
     *
     * @param targetBaseUrl Backend base URL
     * @param path API path
     * @param accessToken authenticated participant token
     * @param jsonBody serialized request body, or null for an empty body
     * @return HTTP response
     * @throws Exception when the HTTP request cannot be completed
     */
    private static HttpResponse<String> sendPost(
            String targetBaseUrl,
            String path,
            String accessToken,
            String jsonBody) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(normalizeBaseUrl(targetBaseUrl) + path))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + accessToken);
        if (jsonBody == null) {
            request.POST(HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody));
        }
        return HTTP_CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Verifies that an event belongs to the expected conversation and persisted message.
     *
     * @param event received WebSocket event
     * @param conversationId expected conversation identifier
     * @param messageId expected persisted message identifier
     */
    private static void assertEvent(JsonNode event, String conversationId, String messageId) {
        assertEquals("MESSAGE_CREATED", event.path("eventType").asText());
        assertEquals(conversationId, event.path("conversationId").asText());
        assertEquals(messageId, event.path("payload").path("id").asText());
    }

    /**
     * Allows both WebSocket server threads to process the latest subscription commands.
     *
     * @throws InterruptedException when the test thread is interrupted
     */
    private static void awaitSubscriptionProcessing() throws InterruptedException {
        Thread.sleep(1_000);
    }

    /**
     * Removes trailing slashes from a Backend base URL.
     *
     * @param value configured Backend base URL
     * @return normalized URL, or null when the input is null or blank
     */
    private static String normalizeBaseUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.replaceAll("/+$", "");
    }

    /**
     * Maintains one authenticated WebSocket connection and collects received event frames.
     */
    private static final class WebSocketConnection implements AutoCloseable {

        /** Open WebSocket transport. */
        private final WebSocket webSocket;

        /** Complete text messages received from the server. */
        private final BlockingQueue<String> incomingMessages;

        /** Transport failure reported by the WebSocket listener. */
        private final AtomicReference<Throwable> failure;

        /**
         * Creates a connection wrapper.
         *
         * @param webSocket open WebSocket transport
         * @param incomingMessages queue of complete server messages
         * @param failure asynchronous transport failure
         */
        private WebSocketConnection(
                WebSocket webSocket,
                BlockingQueue<String> incomingMessages,
                AtomicReference<Throwable> failure) {
            this.webSocket = webSocket;
            this.incomingMessages = incomingMessages;
            this.failure = failure;
        }

        /**
         * Opens an authenticated WebSocket connection to the selected Backend process.
         *
         * @param targetBaseUrl Backend base URL
         * @param accessToken authenticated participant token
         * @return connected WebSocket wrapper
         * @throws Exception when the HTTP upgrade handshake fails
         */
        private static WebSocketConnection connect(
                String targetBaseUrl,
                String accessToken) throws Exception {
            BlockingQueue<String> messages = new LinkedBlockingQueue<>();
            AtomicReference<Throwable> connectionFailure = new AtomicReference<>();
            StringBuilder fragments = new StringBuilder();
            WebSocket.Listener listener = new WebSocket.Listener() {
                @Override
                public void onOpen(WebSocket socket) {
                    socket.request(1);
                }

                @Override
                public java.util.concurrent.CompletionStage<?> onText(
                        WebSocket socket,
                        CharSequence data,
                        boolean last) {
                    synchronized (fragments) {
                        fragments.append(data);
                        if (last) {
                            messages.offer(fragments.toString());
                            fragments.setLength(0);
                        }
                    }
                    socket.request(1);
                    return null;
                }

                @Override
                public java.util.concurrent.CompletionStage<?> onClose(
                        WebSocket socket,
                        int statusCode,
                        String reason) {
                    connectionFailure.compareAndSet(
                            null,
                            new IllegalStateException(
                                    "WebSocket closed before the test completed: " + statusCode + " " + reason));
                    return null;
                }

                @Override
                public void onError(WebSocket socket, Throwable error) {
                    connectionFailure.set(error);
                }
            };

            URI baseUri = URI.create(normalizeBaseUrl(targetBaseUrl));
            String socketScheme = "https".equalsIgnoreCase(baseUri.getScheme()) ? "wss" : "ws";
            URI socketUri = URI.create(
                    socketScheme + "://" + baseUri.getRawAuthority() + "/ws/conversations");
            WebSocket socket = HTTP_CLIENT.newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + accessToken)
                    .buildAsync(socketUri, listener)
                    .get(15, TimeUnit.SECONDS);
            return new WebSocketConnection(socket, messages, connectionFailure);
        }

        /**
         * Registers this connection for a conversation.
         *
         * @param conversationId conversation identifier
         * @throws Exception when the command cannot be sent
         */
        private void subscribe(String conversationId) throws Exception {
            sendCommand("SUBSCRIBE", conversationId);
        }

        /**
         * Removes this connection's subscription to a conversation.
         *
         * @param conversationId conversation identifier
         * @throws Exception when the command cannot be sent
         */
        private void unsubscribe(String conversationId) throws Exception {
            sendCommand("UNSUBSCRIBE", conversationId);
        }

        /**
         * Sends a subscription command to the WebSocket server.
         *
         * @param type SUBSCRIBE or UNSUBSCRIBE
         * @param conversationId conversation identifier
         * @throws Exception when the command cannot be serialized or sent
         */
        private void sendCommand(String type, String conversationId) throws Exception {
            String command = OBJECT_MAPPER.writeValueAsString(
                    Map.of("type", type, "conversationId", conversationId));
            webSocket.sendText(command, true).get(5, TimeUnit.SECONDS);
        }

        /**
         * Waits for the next complete event frame.
         *
         * @return parsed JSON event
         * @throws Exception when no event arrives or the received JSON is invalid
         */
        private JsonNode awaitEvent() throws Exception {
            String serializedEvent = incomingMessages.poll(20, TimeUnit.SECONDS);
            if (serializedEvent == null) {
                Throwable cause = failure.get();
                if (cause != null) {
                    throw new AssertionError("WebSocket connection failed before event delivery", cause);
                }
                fail("Timed out waiting for a WebSocket event");
            }
            return OBJECT_MAPPER.readTree(serializedEvent);
        }

        /**
         * Confirms that no event is delivered during the supplied interval.
         *
         * @param duration observation interval
         * @throws InterruptedException when the test thread is interrupted
         */
        private void assertNoEvent(Duration duration) throws InterruptedException {
            String unexpectedEvent = incomingMessages.poll(duration.toMillis(), TimeUnit.MILLISECONDS);
            if (unexpectedEvent != null) {
                fail("Received an event outside this process's local subscription: " + unexpectedEvent);
            }
            Throwable cause = failure.get();
            if (cause != null) {
                fail("WebSocket connection failed while checking local delivery: " + cause);
            }
        }

        /**
         * Closes the WebSocket connection and releases its transport resources.
         */
        @Override
        public void close() {
            try {
                webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "multi-process verification complete")
                        .get(5, TimeUnit.SECONDS);
            } catch (Exception exception) {
                webSocket.abort();
            }
        }
    }
}
