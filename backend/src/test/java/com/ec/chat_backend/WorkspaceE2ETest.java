package com.ec.chat_backend;

import com.ec.chat_backend.identity.user.application.service.UserAccountApplicationService;
import java.time.Instant;
import java.net.URI;
import java.util.List;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HTTP-level coverage for workspace membership, roles, tasks, polls, reminders, and mentions. */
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
class WorkspaceE2ETest {
    @Autowired private UserAccountApplicationService userAccountApplicationService;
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
    void workspaceLifecycleSupportsRolesTasksPollsRemindersAndApprovalLinks() {
        TestUser owner = registerAndLogin("Workspace Owner");
        TestUser member = registerAndLogin("Workspace Member");

        ResponseEntity<Map> created = restTemplate.exchange(
                "/api/v1/workspaces", HttpMethod.POST,
                json(owner.accessToken(), Map.of(
                        "name", "Product Workspace",
                        "description", "Product delivery and planning",
                        "rules", "Respect members and protect workspace data.",
                        "contactInfo", "product@example.com",
                        "requireMemberApproval", false)),
                Map.class);
        assertEquals(201, created.getStatusCode().value(), String.valueOf(created.getBody()));
        String workspaceId = (String) created.getBody().get("id");
        assertNotNull(created.getBody().get("conversationId"));

        ResponseEntity<List> defaultRoles = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/roles", HttpMethod.GET,
                authenticated(owner.accessToken()), List.class);
        assertEquals(200, defaultRoles.getStatusCode().value());
        assertEquals(3, defaultRoles.getBody().size());

        ResponseEntity<Map> roleResponse = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/roles", HttpMethod.POST,
                json(owner.accessToken(), Map.of(
                        "name", "Project Lead",
                        "color", "#5865F2",
                        "position", 50,
                        "permissions", List.of(
                                "VIEW_WORKSPACE", "SEND_MESSAGES", "CREATE_TASKS",
                                "MANAGE_TASKS", "MENTION_ROLES", "VOTE_POLLS"))),
                Map.class);
        assertEquals(201, roleResponse.getStatusCode().value());
        String roleId = (String) roleResponse.getBody().get("id");

        ResponseEntity<Map> invited = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/members/invitations", HttpMethod.POST,
                json(owner.accessToken(), Map.of("userId", member.userId())), Map.class);
        assertEquals(201, invited.getStatusCode().value());
        assertEquals("ACTIVE", invited.getBody().get("status"));

        ResponseEntity<Void> assigned = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/members/" + member.userId()
                        + "/roles/" + roleId,
                HttpMethod.PUT, authenticated(owner.accessToken()), Void.class);
        assertEquals(204, assigned.getStatusCode().value());

        ResponseEntity<Map> task = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/tasks", HttpMethod.POST,
                json(owner.accessToken(), Map.of(
                        "title", "Prepare release",
                        "description", "Complete release readiness.",
                        "workMinutes", 180,
                        "assignees", List.of(Map.of("type", "ROLE", "id", roleId)))),
                Map.class);
        assertEquals(201, task.getStatusCode().value());
        String taskId = (String) task.getBody().get("id");

        ResponseEntity<Map> checklist = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/tasks/" + taskId + "/checklist",
                HttpMethod.POST,
                json(owner.accessToken(), Map.of("title", "Run integration tests", "position", 1)),
                Map.class);
        assertEquals(201, checklist.getStatusCode().value());

        ResponseEntity<Map> poll = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/polls", HttpMethod.POST,
                json(owner.accessToken(), Map.of(
                        "question", "Which release window should we use?",
                        "options", List.of("Morning", "Afternoon"),
                        "multipleChoice", false,
                        "anonymous", true,
                        "closesAt", Instant.now().plusSeconds(3600).toString())),
                Map.class);
        assertEquals(201, poll.getStatusCode().value());
        String pollId = (String) poll.getBody().get("id");
        List options = (List) poll.getBody().get("options");
        String optionId = (String) ((Map) options.get(0)).get("id");

        ResponseEntity<Map> vote = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/polls/" + pollId + "/votes",
                HttpMethod.POST, json(member.accessToken(), Map.of("optionIds", List.of(optionId))),
                Map.class);
        assertEquals(200, vote.getStatusCode().value());

        ResponseEntity<Map> reminder = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/reminders", HttpMethod.POST,
                json(owner.accessToken(), Map.of(
                        "title", "Release checkpoint",
                        "message", "Review release readiness.",
                        "remindAt", Instant.now().plusSeconds(120).toString(),
                        "targetType", "ROLE",
                        "targetId", roleId)),
                Map.class);
        assertEquals(201, reminder.getStatusCode().value());

        ResponseEntity<Map> mentions = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/mentions/resolve",
                HttpMethod.POST,
                json(owner.accessToken(), Map.of("content", "@role:" + roleId)),
                Map.class);
        assertEquals(200, mentions.getStatusCode().value());
        assertTrue(((List<String>) mentions.getBody().get("recipientIds")).contains(member.userId()));

        ResponseEntity<Map> inviteLink = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/invites", HttpMethod.POST,
                json(owner.accessToken(), Map.of("maxUses", 2, "requireApproval", true)),
                Map.class);
        assertEquals(201, inviteLink.getStatusCode().value());
        String token = (String) inviteLink.getBody().get("token");

        TestUser joining = registerAndLogin("Workspace Joiner");
        ResponseEntity<Map> join = restTemplate.exchange(
                "/api/v1/workspaces/join/" + token, HttpMethod.POST,
                authenticated(joining.accessToken()), Map.class);
        assertEquals(200, join.getStatusCode().value());
        assertEquals("PENDING", join.getBody().get("status"));

        ResponseEntity<Map> approved = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/members/" + joining.userId() + "/approve",
                HttpMethod.POST, authenticated(owner.accessToken()), Map.class);
        assertEquals(200, approved.getStatusCode().value());
        assertEquals("ACTIVE", approved.getBody().get("status"));

        ResponseEntity<Map> ownerBan = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/members/" + member.userId() + "/ban",
                HttpMethod.POST, json(owner.accessToken(), Map.of("reason", "moderation test")),
                Map.class);
        assertEquals(204, ownerBan.getStatusCode().value());

        ResponseEntity<Void> unban = restTemplate.exchange(
                "/api/v1/workspaces/" + workspaceId + "/members/" + member.userId() + "/ban",
                HttpMethod.DELETE, authenticated(owner.accessToken()), Void.class);
        assertEquals(204, unban.getStatusCode().value());
    }

    private TestUser registerAndLogin(String displayName) {
        String email = "workspace-" + UUID.randomUUID() + "@example.com";
        String password = "P@ssw0rd!";
        ResponseEntity<Map> registration = restTemplate.postForEntity(
                "/api/v1/auth/register",
                Map.of("email", email, "password", password, "displayName", displayName),
                Map.class);
        assertEquals(201, registration.getStatusCode().value());
        String userId = (String) registration.getBody().get("userAccountId");
        String verificationToken = userAccountApplicationService.sendEmailVerification(userId);
        ResponseEntity<Void> verification = restTemplate.postForEntity(
                "/api/v1/auth/verify-email", Map.of("verificationToken", verificationToken), Void.class);
        assertEquals(204, verification.getStatusCode().value());
        ResponseEntity<Map> login = restTemplate.postForEntity(
                "/api/v1/auth/login",
                Map.of("email", email, "password", password, "deviceId", "workspace-e2e",
                        "deviceInfo", "JUnit", "ip", "127.0.0.1"),
                Map.class);
        assertEquals(200, login.getStatusCode().value());
        return new TestUser(userId, (String) login.getBody().get("accessToken"));
    }

    private HttpEntity<Void> authenticated(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return new HttpEntity<>(headers);
    }

    private HttpEntity<Object> json(String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private record TestUser(String userId, String accessToken) { }
}
