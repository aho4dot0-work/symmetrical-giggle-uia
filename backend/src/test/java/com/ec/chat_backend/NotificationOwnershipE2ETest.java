package com.ec.chat_backend;

import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.ec.chat_backend.identity.user.application.service.UserAccountApplicationService;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.util.DefaultUriBuilderFactory;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** HTTP-level regression tests for notification object ownership. */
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
class NotificationOwnershipE2ETest {
    @Autowired private UserAccountApplicationService userAccountApplicationService;
    @Autowired private NotificationApplicationService notificationApplicationService;
    @LocalServerPort private int port;
    private RestTemplate restTemplate;

    @BeforeEach
    void configureHttpClient() {
        restTemplate = new RestTemplate();
        restTemplate.setUriTemplateHandler(new DefaultUriBuilderFactory("http://localhost:" + port));
        restTemplate.setErrorHandler(new ResponseErrorHandler() {
            @Override
            public boolean hasError(ClientHttpResponse response) {
                return false;
            }

            @Override
            public void handleError(URI url, HttpMethod method, ClientHttpResponse response) {
                // E2E assertions inspect non-2xx status codes directly.
            }
        });
    }

    @Test
    void notificationMutationsAreRestrictedToTheAuthenticatedRecipient() {
        TestUser owner = registerAndLogin("Notification Owner");
        TestUser other = registerAndLogin("Other Account");

        long unreadBeforeCreate = unreadCount(owner.accessToken());
        notificationApplicationService.createNotification(owner.userId(), NotificationType.NEW_MESSAGE,
                "Owned notification", "This notification belongs to the owner.", null, Map.of());
        String firstId = notificationApplicationService.getNotifications(owner.userId(), 0, 10).get(0).getId();
        assertEquals(unreadBeforeCreate + 1, unreadCount(owner.accessToken()),
                "New notification must increment only the owner's unread count");

        ResponseEntity<Void> foreignRead = restTemplate.exchange(
                "/api/v1/notifications/" + firstId + "/read", HttpMethod.POST,
                authenticated(other.accessToken()), Void.class);
        assertEquals(404, foreignRead.getStatusCode().value());
        assertEquals(unreadBeforeCreate + 1, unreadCount(owner.accessToken()),
                "Cross-account read must not change the owner's unread count");

        ResponseEntity<Void> ownerRead = restTemplate.exchange(
                "/api/v1/notifications/" + firstId + "/read", HttpMethod.POST,
                authenticated(owner.accessToken()), Void.class);
        assertEquals(204, ownerRead.getStatusCode().value());
        assertEquals(unreadBeforeCreate, unreadCount(owner.accessToken()));

        notificationApplicationService.createNotification(owner.userId(), NotificationType.NEW_MESSAGE,
                "Second notification", "This notification also belongs to the owner.", null, Map.of());
        String secondId = notificationApplicationService.getNotifications(owner.userId(), 0, 10).get(0).getId();

        ResponseEntity<Void> foreignDelete = restTemplate.exchange(
                "/api/v1/notifications/" + secondId, HttpMethod.DELETE,
                authenticated(other.accessToken()), Void.class);
        assertEquals(404, foreignDelete.getStatusCode().value());
        assertFalse(notificationApplicationService.getNotifications(owner.userId(), 0, 10).isEmpty());

        ResponseEntity<Void> ownerDelete = restTemplate.exchange(
                "/api/v1/notifications/" + secondId, HttpMethod.DELETE,
                authenticated(owner.accessToken()), Void.class);
        assertEquals(204, ownerDelete.getStatusCode().value());
    }

    private TestUser registerAndLogin(String displayName) {
        String email = "notification-" + UUID.randomUUID() + "@example.com";
        String password = "P@ssw0rd!";
        ResponseEntity<Map> registration = restTemplate.postForEntity(
                "/api/v1/auth/register",
                Map.of("email", email, "password", password, "displayName", displayName), Map.class);
        assertEquals(201, registration.getStatusCode().value());
        String userId = (String) registration.getBody().get("userAccountId");
        String verificationToken = userAccountApplicationService.sendEmailVerification(userId);
        ResponseEntity<Void> verification = restTemplate.postForEntity(
                "/api/v1/auth/verify-email", Map.of("verificationToken", verificationToken), Void.class);
        assertEquals(204, verification.getStatusCode().value());
        ResponseEntity<Map> login = restTemplate.postForEntity(
                "/api/v1/auth/login",
                Map.of("email", email, "password", password, "deviceId", "notification-e2e",
                        "deviceInfo", "JUnit", "ip", "127.0.0.1"), Map.class);
        assertEquals(200, login.getStatusCode().value());
        return new TestUser(userId, (String) login.getBody().get("accessToken"));
    }

    private HttpEntity<Void> authenticated(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        return new HttpEntity<>(headers);
    }

    private long unreadCount(String accessToken) {
        ResponseEntity<Long> response = restTemplate.exchange(
                "/api/v1/notifications/unread-count", HttpMethod.GET, authenticated(accessToken), Long.class);
        assertEquals(200, response.getStatusCode().value());
        return response.getBody();
    }

    private record TestUser(String userId, String accessToken) { }
}