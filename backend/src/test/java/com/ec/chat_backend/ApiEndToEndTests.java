package com.ec.chat_backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import com.ec.chat_backend.identity.user.application.service.UserAccountApplicationService;
import com.ec.chat_backend.config.JwtProperties;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.util.Date;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.RealtimeOutboxJpaRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.storage.RealtimeOutboxDispatcher;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEventPublisher;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Instant;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.flyway.enabled=true",
    "spring.flyway.validate-on-migrate=false",
    "spring.testcontainers.enabled=true",
    "spring.datasource.url=jdbc:tc:postgresql:16.14:///testdb",
    "api.error.include-details=true",
    "security.jwt.secret=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF"
})
@ActiveProfiles("test")
@Import(com.ec.chat_backend.identity.integration.TestEmailConfiguration.class)
class ApiEndToEndTests {

    @Autowired
    private UserAccountApplicationService userAccountApplicationService;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private RealtimeOutboxJpaRepository realtimeOutboxRepository;

    @Autowired
    private MessageRealtimeEventPublisher realtimeEventPublisher;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @LocalServerPort
    private int port;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private TestRestTemplateCompat restTemplate;

    @BeforeEach
    void initClient() {
        this.restTemplate = new TestRestTemplateCompat("http://localhost:" + port, objectMapper);
    }

    /**
     * Verifies that the WebSocket HTTP upgrade requires a valid, unexpired access token.
     *
     * @throws Exception when account registration or WebSocket handshake fails unexpectedly
     */
    @Test
    void webSocketHandshakeRequiresValidAccessToken() throws Exception {
        UserSession user = registerAndLogin(
                "WebSocket User",
                "websocket-" + UUID.randomUUID() + "@example.com",
                "P@ssw0rd!",
                "websocket-device");

        URI endpoint = URI.create("ws://localhost:" + port + "/ws/conversations");
        WebSocket.Listener listener = new WebSocket.Listener() {
            @Override
            public void onOpen(WebSocket webSocket) {
                webSocket.request(1);
            }
        };

        WebSocket authenticatedSocket = HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .header("Authorization", "Bearer " + user.accessToken)
                .buildAsync(endpoint, listener)
                .get(10, TimeUnit.SECONDS);
        assertNotNull(authenticatedSocket);
        authenticatedSocket.sendClose(WebSocket.NORMAL_CLOSURE, "handshake test")
                .get(5, TimeUnit.SECONDS);

        assertWebSocketHandshakeRejected(endpoint, null);
        assertWebSocketHandshakeRejected(endpoint, "not-a-valid-jwt");
        assertWebSocketHandshakeRejected(endpoint, createExpiredAccessToken(user.userId));
    }

    /**
     * Confirms that an unauthenticated or invalid WebSocket upgrade is rejected with HTTP 401.
     *
     * @param endpoint WebSocket endpoint under test
     * @param accessToken bearer token, or null when the Authorization header is absent
     * @throws Exception when the handshake response cannot be read
     */
    private void assertWebSocketHandshakeRejected(URI endpoint, String accessToken) throws Exception {
        WebSocket.Builder builder = HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5));
        if (accessToken != null) {
            builder.header("Authorization", "Bearer " + accessToken);
        }

        ExecutionException failure = assertThrows(
                ExecutionException.class,
                () -> builder.buildAsync(endpoint, new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket webSocket) {
                        webSocket.request(1);
                    }
                }).get(10, TimeUnit.SECONDS));
        assertInstanceOf(WebSocketHandshakeException.class, failure.getCause());
        WebSocketHandshakeException handshakeFailure =
                (WebSocketHandshakeException) failure.getCause();
        assertEquals(401, handshakeFailure.getResponse().statusCode());
    }

    /**
     * Creates a correctly signed access token whose expiration time is in the past.
     *
     * @param subject authenticated account identifier
     * @return compact HS256 JWT with an expired timestamp
     * @throws JOSEException when the test token cannot be signed
     */
    private String createExpiredAccessToken(String subject) throws JOSEException {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(subject)
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(now.minusSeconds(120)))
                .expirationTime(Date.from(now.minusSeconds(60)))
                .build();
        SignedJWT token = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.HS256).type(JOSEObjectType.JWT).build(),
                claims);
        token.sign(new MACSigner(jwtProperties.secretKey().getBytes(StandardCharsets.UTF_8)));
        return token.serialize();
    }

    /**
     * Removes only published outbox records older than seven days from PostgreSQL.
     */
    @Test
    void realtimeOutboxRetentionDeletesExpiredPublishedRecordsOnly() {
        Instant now = Instant.now();
        String expiredId = UUID.randomUUID().toString();
        String recentId = UUID.randomUUID().toString();
        String pendingId = UUID.randomUUID().toString();

        RealtimeOutboxEventEntity expiredPublished = new RealtimeOutboxEventEntity(
                expiredId,
                "MESSAGE_CREATED",
                "conversation-retention",
                "{}",
                now.minus(Duration.ofDays(8)));
        expiredPublished.markPublished();
        ReflectionTestUtils.setField(
                expiredPublished,
                "publishedAt",
                now.minus(Duration.ofDays(8)));

        RealtimeOutboxEventEntity recentPublished = new RealtimeOutboxEventEntity(
                recentId,
                "MESSAGE_CREATED",
                "conversation-retention",
                "{}",
                now.minus(Duration.ofDays(1)));
        recentPublished.markPublished();

        RealtimeOutboxEventEntity pending = new RealtimeOutboxEventEntity(
                pendingId,
                "MESSAGE_CREATED",
                "conversation-retention",
                "{}",
                now.minus(Duration.ofDays(8)));

        realtimeOutboxRepository.saveAllAndFlush(
                List.of(expiredPublished, recentPublished, pending));

        RealtimeOutboxDispatcher dispatcher = new RealtimeOutboxDispatcher(
                realtimeOutboxRepository,
                mock(RabbitTemplate.class),
                "message.lifecycle");
        new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> dispatcher.cleanupPublishedEvents());

        assertFalse(realtimeOutboxRepository.existsById(expiredId));
        assertTrue(realtimeOutboxRepository.existsById(recentId));
        assertTrue(realtimeOutboxRepository.existsById(pendingId));
    }

    /**
     * Confirms that an outbox event participates in and rolls back with its owning transaction.
     */
    @Test
    void realtimeOutboxEventRollsBackWithOwningTransaction() {
        long countBefore = realtimeOutboxRepository.count();
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        assertThrows(IllegalStateException.class, () -> transactionTemplate.execute(status -> {
            realtimeEventPublisher.publishCreated(new Message(
                    "conversation-rollback",
                    "sender-rollback",
                    "This event must be rolled back",
                    "client-rollback"));
            throw new IllegalStateException("force transaction rollback");
        }));

        assertEquals(countBefore, realtimeOutboxRepository.count());
    }

    @Test
    void endToEndMvpFlowRunsSuccessfully() {
        String userAEmail = "userA-" + UUID.randomUUID() + "@example.com";
        String userBEmail = "userB-" + UUID.randomUUID() + "@example.com";
        String password = "P@ssw0rd!";

        UserSession userA = registerAndLogin("User A", userAEmail, password, "device-a");
        UserSession userB = registerAndLogin("User B", userBEmail, password, "device-b");

        assertNotNull(userA.accessToken);
        assertNotNull(userB.accessToken);

        // Refresh token flow
        AuthResponse refreshedA = refreshToken(userA.refreshToken);
        assertNotNull(refreshedA.accessToken);
        assertNotEquals(userA.accessToken, refreshedA.accessToken);

        // Session listing and revocation
        Map<String, Object> sessions = listSessions(userA.accessToken);
        assertTrue(((Number) sessions.get("totalElements")).intValue() >= 1);
        List<Map<String, Object>> items = (List<Map<String, Object>>) sessions.get("items");
        assertFalse(items.isEmpty());

        // Social flow: search, friend request, accept, list friends
        List<Map<String, Object>> searchResults = searchUsers(userA.accessToken, "User B");
        assertTrue(searchResults.stream().anyMatch(item -> userBEmail.equalsIgnoreCase((String) item.get("primaryEmail"))));

        String userBId = searchResults.stream().filter(item -> userBEmail.equalsIgnoreCase((String) item.get("primaryEmail"))).findFirst().map(item -> (String) item.get("id")).orElseThrow();

        String requestId = sendFriendRequest(userA.accessToken, userBId, "Hello, please connect.");
        assertNotNull(requestId);
        List<Map<String, Object>> incoming = listFriendRequests(userB.accessToken, "incoming");
        assertTrue(incoming.stream().anyMatch(item -> requestId.equals(item.get("id"))));

        acceptFriendRequest(userB.accessToken, requestId);
        List<Map<String, Object>> friendsForA = listFriends(userA.accessToken);
        assertTrue(friendsForA.stream().anyMatch(item -> userBId.equals(item.get("userBId")) || userBId.equals(item.get("userAId"))));

        // Blocking and muting flows
        String blockId = blockUser(userA.accessToken, userBId, "spam");
        assertNotNull(blockId);
        unblockUser(userA.accessToken, userBId);

        String muteId = muteUser(userA.accessToken, userBId, "busy", Instant.now().plusSeconds(3600));
        assertNotNull(muteId);
        unmuteUser(userA.accessToken, userBId);

        // Conversation and presence flows
        String directConversationId = createDirectConversation(userA.accessToken, userBId);
        assertNotNull(directConversationId);
        Map<String, Object> directConversation = getConversation(userA.accessToken, directConversationId);
        assertEquals(directConversationId, directConversation.get("id"));

        String groupConversationId = createGroupConversation(userA.accessToken, "Test Group", "Demo group", "http://example.com/avatar.png", List.of());
        assertNotNull(groupConversationId);
        addMemberToConversation(userA.accessToken, groupConversationId, userBId);
        Map<String, Object> groupConversation = getConversation(userA.accessToken, groupConversationId);
        assertEquals(groupConversationId, groupConversation.get("id"));

        List<Map<String, Object>> listConversationsForA = listConversations(userA.accessToken, null);
        assertTrue(listConversationsForA.stream().anyMatch(item -> groupConversationId.equals(item.get("id"))));

        // Presence updates
        Map<String, Object> online = updatePresence(userA.accessToken, "/api/v1/communication/presence/online", null);
        assertEquals("ONLINE", online.get("status"));
        Map<String, Object> away = updatePresence(userA.accessToken, "/api/v1/communication/presence/away", null);
        assertEquals("AWAY", away.get("status"));
        Map<String, Object> updated = updatePresence(userA.accessToken, "/api/v1/communication/presence/update", Map.of("status", "OFFLINE"));
        assertEquals("OFFLINE", updated.get("status"));
        Map<String, Object> presence = getPresence(userB.accessToken, userA.userId);
        assertEquals("OFFLINE", presence.get("status"));
        heartbeat(userA.accessToken);

        // Messaging flows
        long outboxCountBeforeSend = realtimeOutboxRepository.count();
        String messageId = sendMessage(userA.accessToken, groupConversationId, "Hello B", "client-msg-1");
        assertNotNull(messageId);
        long outboxCountAfterCreate = realtimeOutboxRepository.count();
        assertEquals(outboxCountBeforeSend + 1, outboxCountAfterCreate);

        String sameMessageId = sendMessage(userA.accessToken, groupConversationId, "Hello B", "client-msg-1");
        assertEquals(messageId, sameMessageId);
        assertEquals(outboxCountAfterCreate, realtimeOutboxRepository.count(),
                "An idempotent retry must not create another outbox event");

        List<Map<String, Object>> messages = getMessages(userB.accessToken, groupConversationId);
        assertTrue(messages.stream().anyMatch(msg -> messageId.equals(msg.get("id"))));

        editMessage(userA.accessToken, groupConversationId, messageId, "Hello B, edited");
        deleteMessage(userA.accessToken, groupConversationId, messageId, "cleanup");
        assertEquals(outboxCountAfterCreate + 2, realtimeOutboxRepository.count(),
                "Edit and delete operations must each persist one outbox event");
        markMessageDelivered(userB.accessToken, groupConversationId, messageId);
        markMessageRead(userB.accessToken, groupConversationId, messageId);

        // Leave only after messaging assertions: inactive members must no longer read history.
        leaveConversation(userB.accessToken, groupConversationId);
    }

    private UserSession registerAndLogin(String displayName, String email, String password, String deviceId) {
        Map<String, Object> register = Map.of(
                "email", email,
                "password", password,
                "displayName", displayName
        );
        ResponseEntity<Map> registerResponse = restTemplate.postForEntity("/api/v1/auth/register", register, Map.class);
        assertEquals(201, registerResponse.getStatusCode().value());
        String userId = (String) registerResponse.getBody().get("userAccountId");
        String verificationToken = userAccountApplicationService.sendEmailVerification(userId);
        ResponseEntity<Void> verificationResponse = restTemplate.postForEntity(
                "/api/v1/auth/verify-email",
                Map.of("verificationToken", verificationToken),
                Void.class);
        assertEquals(204, verificationResponse.getStatusCode().value());
        assertNotNull(registerResponse.getBody().get("userAccountId"));

        Map<String, Object> login = new HashMap<>();
        login.put("email", email);
        login.put("password", password);
        login.put("deviceId", deviceId);
        login.put("deviceInfo", "JUnit");
        login.put("ip", "127.0.0.1");

        ResponseEntity<Map> loginResponse = restTemplate.postForEntity("/api/v1/auth/login", login, Map.class);
        assertEquals(200, loginResponse.getStatusCode().value());
        Map<String, Object> loginBody = loginResponse.getBody();
        assertNotNull(loginBody.get("accessToken"));
        assertNotNull(loginBody.get("refreshToken"));
        return new UserSession(
                (String) loginBody.get("userAccountId"),
                (String) loginBody.get("accessToken"),
                (String) loginBody.get("refreshToken"),
                (String) loginBody.get("sessionId")
        );
    }

    private AuthResponse refreshToken(String refreshToken) {
        Map<String, Object> body = Map.of("refreshToken", refreshToken);
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/auth/refresh", body, Map.class);
        assertEquals(200, response.getStatusCode().value());
        Map<String, Object> payload = response.getBody();
        return new AuthResponse((String) payload.get("userAccountId"), (String) payload.get("sessionId"), (String) payload.get("accessToken"), (String) payload.get("refreshToken"));
    }

    private Map<String, Object> listSessions(String accessToken) {
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/auth/sessions?page=0&size=10", HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return response.getBody();
    }

    private List<Map<String, Object>> searchUsers(String accessToken, String query) {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/social/users/search?q=" + encoded + "&page=0&size=10", HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (List<Map<String, Object>>) response.getBody().get("items");
    }

    private String sendFriendRequest(String accessToken, String receiverId, String message) {
        Map<String, Object> payload = Map.of("receiverId", receiverId, "message", message);
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/social/friend-requests", new HttpEntity<>(payload, authHeaders(accessToken)), Map.class);
        int actualStatus = response.getStatusCode().value();
        assertEquals(201, actualStatus, "Friend request creation failed: status=" + actualStatus + " body=" + response.getBody());
        return (String) response.getBody().get("id");
    }

    private List<Map<String, Object>> listFriendRequests(String accessToken, String direction) {
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/social/friend-requests?direction=" + direction + "&page=0&size=10", HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (List<Map<String, Object>>) response.getBody().get("items");
    }

    private void acceptFriendRequest(String accessToken, String requestId) {
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/social/friend-requests/" + requestId + "/accept", new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
    }

    private List<Map<String, Object>> listFriends(String accessToken) {
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/social/friends?page=0&size=10", HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (List<Map<String, Object>>) response.getBody().get("items");
    }

    private String blockUser(String accessToken, String blockedId, String reason) {
        Map<String, Object> payload = Map.of("blockedId", blockedId, "reason", reason);
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/social/blocks", new HttpEntity<>(payload, authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (String) response.getBody().get("id");
    }

    private void unblockUser(String accessToken, String blockedId) {
        ResponseEntity<Void> response = restTemplate.exchange("/api/v1/social/blocks/" + blockedId, HttpMethod.DELETE, new HttpEntity<>(authHeaders(accessToken)), Void.class);
        assertEquals(204, response.getStatusCode().value());
    }

    private String muteUser(String accessToken, String mutedId, String reason, Instant mutedUntil) {
        Map<String, Object> payload = Map.of("mutedId", mutedId, "reason", reason, "mutedUntil", mutedUntil.toString());
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/social/mutes", new HttpEntity<>(payload, authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (String) response.getBody().get("id");
    }

    private void unmuteUser(String accessToken, String mutedId) {
        ResponseEntity<Void> response = restTemplate.exchange("/api/v1/social/mutes/" + mutedId, HttpMethod.DELETE, new HttpEntity<>(authHeaders(accessToken)), Void.class);
        assertEquals(204, response.getStatusCode().value());
    }

    private String createDirectConversation(String accessToken, String otherUserId) {
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/communication/conversations/direct?with=" + otherUserId, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (String) response.getBody().get("id");
    }

    private String createGroupConversation(String accessToken, String name, String description, String avatarUrl, List<String> memberIds) {
        Map<String, Object> payload = Map.of(
                "name", name,
                "description", description,
                "avatarUrl", avatarUrl,
                "memberIds", memberIds
        );
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/communication/conversations/group", new HttpEntity<>(payload, authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (String) response.getBody().get("id");
    }

    private void addMemberToConversation(String accessToken, String conversationId, String userId) {
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/communication/conversations/" + conversationId + "/members/" + userId, HttpMethod.POST, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value(), "Add member failed: status=" + response.getStatusCode().value() + " body=" + response.getBody());
    }

    private void leaveConversation(String accessToken, String conversationId) {
        ResponseEntity<Void> response = restTemplate.exchange("/api/v1/communication/conversations/" + conversationId + "/leave", HttpMethod.POST, new HttpEntity<>(authHeaders(accessToken)), Void.class);
        assertEquals(200, response.getStatusCode().value());
    }

    private Map<String, Object> getConversation(String accessToken, String conversationId) {
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/communication/conversations/" + conversationId, HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return response.getBody();
    }

    private List<Map<String, Object>> listConversations(String accessToken, String type) {
        String url = "/api/v1/communication/conversations?page=0&size=10";
        if (type != null) {
            url += "&type=" + type;
        }
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return (List<Map<String, Object>>) response.getBody().get("items");
    }

        // --- HTTP client compatibility wrapper (minimal) ---
        private static class TestRestTemplateCompat {
            private final String baseUrl;
            private final ObjectMapper mapper;
            private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

            TestRestTemplateCompat(String baseUrl, ObjectMapper mapper) {
                this.baseUrl = baseUrl;
                this.mapper = mapper;
            }

            <T> ResponseEntity<T> postForEntity(String url, Object request, Class<T> responseType) {
                return exchangeInternal(url, "POST", request, null, responseType);
            }

            <T> ResponseEntity<T> postForEntity(String url, HttpEntity<?> entity, Class<T> responseType) {
                Object body = entity.getBody();
                HttpHeaders headers = entity.getHeaders();
                return exchangeInternal(url, "POST", body, headers, responseType);
            }

            <T> ResponseEntity<T> exchange(String url, HttpMethod method, HttpEntity<?> entity, Class<T> responseType) {
                Object body = entity == null ? null : entity.getBody();
                HttpHeaders headers = entity == null ? null : entity.getHeaders();
                return exchangeInternal(url, method.name(), body, headers, responseType);
            }

            private <T> ResponseEntity<T> exchangeInternal(String url, String method, Object body, HttpHeaders headers, Class<T> responseType) {
                try {
                    String full = baseUrl + url;
                    HttpRequest.Builder reqBuilder = HttpRequest.newBuilder().uri(URI.create(full)).timeout(Duration.ofSeconds(20));
                    if (headers != null) {
                        headers.forEach((k, v) -> v.forEach(val -> reqBuilder.header(k, val)));
                    }
                    reqBuilder.header("Accept", "application/json");
                    if (body != null) {
                        String json = mapper.writeValueAsString(body);
                        reqBuilder.header("Content-Type", "application/json; charset=utf-8");
                        reqBuilder.method(method, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
                    } else {
                        if (method.equalsIgnoreCase("GET") || method.equalsIgnoreCase("DELETE")) {
                            reqBuilder.method(method, HttpRequest.BodyPublishers.noBody());
                        } else {
                            reqBuilder.method(method, HttpRequest.BodyPublishers.noBody());
                        }
                    }
                    HttpRequest request = reqBuilder.build();
                    HttpResponse<String> resp = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                    int status = resp.statusCode();
                    if (responseType == Void.class || resp.body() == null || resp.body().isBlank()) {
                        return ResponseEntity.status(status).build();
                    }
                    T parsed = mapper.readValue(resp.body(), responseType);
                    return ResponseEntity.status(status).body(parsed);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

    private Map<String, Object> updatePresence(String accessToken, String path, Map<String, Object> body) {
        HttpEntity<?> entity = body == null ? new HttpEntity<>(authHeaders(accessToken)) : new HttpEntity<>(body, authHeaders(accessToken));
        ResponseEntity<Map> response = restTemplate.exchange(path, HttpMethod.POST, entity, Map.class);
        assertEquals(200, response.getStatusCode().value());
        return response.getBody();
    }

    private Map<String, Object> getPresence(String accessToken, String userId) {
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/communication/presence/" + userId, HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
        return response.getBody();
    }

    private void heartbeat(String accessToken) {
        ResponseEntity<Void> response = restTemplate.exchange("/api/v1/communication/presence/heartbeat", HttpMethod.POST, new HttpEntity<>(authHeaders(accessToken)), Void.class);
        assertEquals(200, response.getStatusCode().value());
    }

    private String sendMessage(String accessToken, String conversationId, String content, String clientMessageId) {
        Map<String, Object> payload = Map.of("content", content, "clientMessageId", clientMessageId);
        ResponseEntity<Map> response = restTemplate.postForEntity("/api/v1/communication/conversations/" + conversationId + "/messages", new HttpEntity<>(payload, authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value(), "Send message failed: status=" + response.getStatusCode().value() + " body=" + response.getBody());
        return (String) response.getBody().get("id");
    }

    private List<Map<String, Object>> getMessages(String accessToken, String conversationId) {
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/communication/conversations/" + conversationId + "/messages?page=0&size=20", HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value(), "Get messages failed: status=" + response.getStatusCode().value() + " body=" + response.getBody());
        return (List<Map<String, Object>>) response.getBody().get("items");
    }

    private void editMessage(String accessToken, String conversationId, String messageId, String content) {
        Map<String, Object> payload = Map.of("content", content);
        ResponseEntity<Map> response = restTemplate.exchange("/api/v1/communication/conversations/" + conversationId + "/messages/" + messageId, HttpMethod.PUT, new HttpEntity<>(payload, authHeaders(accessToken)), Map.class);
        assertEquals(200, response.getStatusCode().value());
    }

    private void deleteMessage(String accessToken, String conversationId, String messageId, String reason) {
        String url = "/api/v1/communication/conversations/" + conversationId + "/messages/" + messageId;
        if (reason != null) {
            url += "?reason=" + reason;
        }
        ResponseEntity<Void> response = restTemplate.exchange(url, HttpMethod.DELETE, new HttpEntity<>(authHeaders(accessToken)), Void.class);
        assertEquals(204, response.getStatusCode().value());
    }

    private void markMessageDelivered(String accessToken, String conversationId, String messageId) {
        ResponseEntity<Void> response = restTemplate.exchange("/api/v1/communication/conversations/" + conversationId + "/messages/" + messageId + "/delivered", HttpMethod.POST, new HttpEntity<>(authHeaders(accessToken)), Void.class);
        assertEquals(200, response.getStatusCode().value());
    }

    private void markMessageRead(String accessToken, String conversationId, String messageId) {
        ResponseEntity<Void> response = restTemplate.exchange("/api/v1/communication/conversations/" + conversationId + "/messages/" + messageId + "/read", HttpMethod.POST, new HttpEntity<>(authHeaders(accessToken)), Void.class);
        assertEquals(200, response.getStatusCode().value());
    }

    private HttpHeaders authHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        return headers;
    }

    private record UserSession(String userId, String accessToken, String refreshToken, String sessionId) {}
    private record AuthResponse(String userAccountId, String sessionId, String accessToken, String refreshToken) {}
}
