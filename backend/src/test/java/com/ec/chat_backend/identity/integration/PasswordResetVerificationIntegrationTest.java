package com.ec.chat_backend.identity.integration;

import com.ec.chat_backend.identity.user.application.command.RegisterLocalCommand;
import com.ec.chat_backend.identity.user.application.dto.AuthResponse;
import com.ec.chat_backend.identity.user.application.service.UserAccountApplicationService;
import com.ec.chat_backend.identity.user.presentation.LoginLocalRequest;
import com.ec.chat_backend.identity.user.presentation.ResetPasswordRequest;
import com.ec.chat_backend.identity.user.presentation.VerifyEmailRequest;
import com.ec.chat_backend.identity.user.presentation.VerifyPasswordResetOtpRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.testcontainers.enabled=true",
                "spring.datasource.url=jdbc:tc:postgresql:16.14:///testdb",
                "security.jwt.secret=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF"
        })
@ActiveProfiles("test")
@Import(TestEmailConfiguration.class)
class PasswordResetVerificationIntegrationTest {

    @LocalServerPort
    private int port;

    private org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserAccountApplicationService userAccountApplicationService;

    @Autowired
    private TestEmailConfiguration.TestEmailSender testEmailSender;

    @BeforeEach
    void cleanDb() {
        jdbcTemplate.execute("TRUNCATE TABLE password_reset_tokens, email_verification_tokens, refresh_tokens, user_sessions, authentication_providers, credentials, user_accounts CASCADE");
    }

    @Test
    void emailVerificationFlow() {
        // create user via service to obtain token
        var cmd = RegisterLocalCommand.builder().email("verify-int@example.com").password("TestPass123!").displayName("VerifyTest").build();
        var user = userAccountApplicationService.registerLocal(cmd);

        // request a fresh verification token and verify via HTTP endpoint
        String token = userAccountApplicationService.sendEmailVerification(user.getId());

        String url = "http://localhost:" + port + "/api/v1/auth/verify-email";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<VerifyEmailRequest> entity = new HttpEntity<>(new VerifyEmailRequest(token), headers);

        ResponseEntity<Void> resp = restTemplate.postForEntity(url, entity, Void.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        // assert DB flag set
        Boolean verified = jdbcTemplate.queryForObject("SELECT email_verified FROM user_accounts WHERE id = ?", Boolean.class, user.getId());
        assertThat(verified).isTrue();
    }

    @Test
    void passwordResetFlow() {
        // create user and ensure local provider exists
        var cmd = RegisterLocalCommand.builder().email("reset-int@example.com").password("OldPass123!").displayName("ResetTest").build();
        var user = userAccountApplicationService.registerLocal(cmd);

        // Verify the account email before exercising the authenticated login flow.
        String emailVerificationToken = userAccountApplicationService.sendEmailVerification(user.getId());
        HttpHeaders verificationHeaders = new HttpHeaders();
        verificationHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<VerifyEmailRequest> verificationEntity = new HttpEntity<>(
                new VerifyEmailRequest(emailVerificationToken), verificationHeaders);
        ResponseEntity<Void> verificationResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/auth/verify-email",
                verificationEntity,
                Void.class);
        assertThat(verificationResponse.getStatusCode().is2xxSuccessful()).isTrue();

        // Request a reset OTP and verify it through the public API before changing the password.
        String requestId = userAccountApplicationService.requestPasswordReset(user.getPrimaryEmail());
        String otp = testEmailSender.getLastPasswordResetOtp();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String verifyUrl = "http://localhost:" + port + "/api/v1/auth/verify-reset-otp";
        HttpEntity<VerifyPasswordResetOtpRequest> verifyEntity = new HttpEntity<>(
                new VerifyPasswordResetOtpRequest(requestId, otp), headers);
        ResponseEntity<Void> verifyResponse = restTemplate.postForEntity(verifyUrl, verifyEntity, Void.class);
        assertThat(verifyResponse.getStatusCode().is2xxSuccessful()).isTrue();

        // Reset the password using the verified request identifier.
        String url = "http://localhost:" + port + "/api/v1/auth/reset-password";
        HttpEntity<ResetPasswordRequest> entity = new HttpEntity<>(
                new ResetPasswordRequest(requestId, "NewPass456!"), headers);
        ResponseEntity<Void> resp = restTemplate.postForEntity(url, entity, Void.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        // try login with new password via HTTP
        String loginUrl = "http://localhost:" + port + "/api/v1/auth/login";
        LoginLocalRequest loginReq = new LoginLocalRequest(user.getPrimaryEmail(), "NewPass456!", "int-device", null, "127.0.0.1");
        HttpEntity<LoginLocalRequest> loginEntity = new HttpEntity<>(loginReq, headers);

        ResponseEntity<AuthResponse> loginResp = restTemplate.postForEntity(loginUrl, loginEntity, AuthResponse.class);
        assertThat(loginResp.getStatusCode().is2xxSuccessful()).isTrue();
        AuthResponse auth = loginResp.getBody();
        assertThat(auth).isNotNull();
        assertThat(auth.getRefreshToken()).isNotBlank();
    }
}
