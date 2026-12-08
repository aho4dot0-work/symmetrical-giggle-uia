package com.ec.chat_backend.identity.integration;

import com.ec.chat_backend.identity.user.presentation.RegisterLocalRequest;
import com.ec.chat_backend.identity.user.application.service.UserAccountApplicationService;
import com.ec.chat_backend.identity.user.presentation.LoginLocalRequest;
import com.ec.chat_backend.identity.user.presentation.RefreshTokenRequest;
import com.ec.chat_backend.identity.user.application.dto.AuthResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.testcontainers.enabled=true",
                "spring.datasource.url=jdbc:tc:postgresql:16.14:///testdb",
                "security.jwt.secret=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF"
        })
@ActiveProfiles("test")
@Import(TestEmailConfiguration.class)
class IdentityIntegrationTest {

    @LocalServerPort
    private int port;

    private org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

    @Autowired
    private UserAccountApplicationService userAccountApplicationService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDb() {
        // truncate identity tables to ensure test isolation
        jdbcTemplate.execute("TRUNCATE TABLE refresh_tokens, user_sessions, authentication_providers, credentials, user_accounts CASCADE");
    }

    @Test
    void register_login_refresh_flow() {
        String registerUrl = "http://localhost:" + port + "/api/v1/auth/register";

        RegisterLocalRequest reg = new RegisterLocalRequest("int-test@example.com", "IntTestPass123!", "IntegrationTestUser");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<RegisterLocalRequest> regEntity = new HttpEntity<>(reg, headers);

        ResponseEntity<com.ec.chat_backend.identity.user.presentation.RegisterLocalResponse> regResp =
                restTemplate.postForEntity(registerUrl, regEntity, com.ec.chat_backend.identity.user.presentation.RegisterLocalResponse.class);

        assertThat(regResp.getStatusCode().value()).isEqualTo(201);
        assertThat(regResp.getBody()).isNotNull();
        String verificationToken = userAccountApplicationService.sendEmailVerification(
                regResp.getBody().getUserAccountId());
        ResponseEntity<Void> verificationResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/auth/verify-email",
                new HttpEntity<>(Map.of("verificationToken", verificationToken), headers),
                Void.class);
        assertThat(verificationResponse.getStatusCode().value()).isEqualTo(204);
        // login
        String loginUrl = "http://localhost:" + port + "/api/v1/auth/login";
        LoginLocalRequest loginReq = new LoginLocalRequest("int-test@example.com", "IntTestPass123!", "test-device", null, "127.0.0.1");
        HttpEntity<LoginLocalRequest> loginEntity = new HttpEntity<>(loginReq, headers);

        ResponseEntity<AuthResponse> loginResp = restTemplate.postForEntity(loginUrl, loginEntity, AuthResponse.class);
        assertThat(loginResp.getStatusCode().value()).isEqualTo(200);
        AuthResponse auth = loginResp.getBody();
        assertThat(auth).isNotNull();
        assertThat(auth.getRefreshToken()).isNotBlank();

        // refresh
        String refreshUrl = "http://localhost:" + port + "/api/v1/auth/refresh";
        RefreshTokenRequest refreshReq = new RefreshTokenRequest(auth.getRefreshToken());
        HttpEntity<RefreshTokenRequest> refreshEntity = new HttpEntity<>(refreshReq, headers);
        ResponseEntity<AuthResponse> refreshResp = restTemplate.postForEntity(refreshUrl, refreshEntity, AuthResponse.class);
        assertThat(refreshResp.getStatusCode().value()).isEqualTo(200);
        AuthResponse refreshed = refreshResp.getBody();
        assertThat(refreshed).isNotNull();
        assertThat(refreshed.getAccessToken()).isNotBlank();
        assertThat(refreshed.getRefreshToken()).isNotBlank();

        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                restTemplate.postForEntity(refreshUrl, new HttpEntity<>(refreshReq, headers), AuthResponse.class))
                .isInstanceOf(org.springframework.web.client.HttpClientErrorException.Unauthorized.class);
    }
}
