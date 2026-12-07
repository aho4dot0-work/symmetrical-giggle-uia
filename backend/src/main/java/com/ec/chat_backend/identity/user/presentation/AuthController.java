package com.ec.chat_backend.identity.user.presentation;

import com.ec.chat_backend.identity.user.application.command.LoginLocalCommand;
import com.ec.chat_backend.identity.user.application.command.RegisterLocalCommand;
import com.ec.chat_backend.identity.user.application.dto.AuthResponse;
import com.ec.chat_backend.identity.user.application.service.UserAccountApplicationService;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.presentation.RefreshTokenRequest;
import com.ec.chat_backend.identity.user.presentation.ResendVerificationRequest;
import com.ec.chat_backend.identity.user.presentation.VerifyEmailRequest;
import com.ec.chat_backend.identity.user.presentation.PasswordResetRequest;
import com.ec.chat_backend.identity.user.presentation.PasswordResetResponse;
import com.ec.chat_backend.identity.user.presentation.VerifyPasswordResetOtpRequest;
import com.ec.chat_backend.identity.user.presentation.ResetPasswordRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes public authentication, verification, password-recovery, and account-lifecycle
 * endpoints, together with authenticated session and provider-management operations.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    /** Logger for authentication and account-lifecycle requests. */
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    /** Application service that coordinates identity and authentication use cases. */
    private final UserAccountApplicationService userAccountApplicationService;

    /**
     * Creates the controller with its identity application service.
     * @param userAccountApplicationService service used by the authentication endpoints
     */
    public AuthController(UserAccountApplicationService userAccountApplicationService) {
        this.userAccountApplicationService = userAccountApplicationService;
    }

    /**
     * Registers a local account and returns its identifier and canonical email.
     * @param request validated local registration details
     * @return HTTP 201 with the created account summary
     */
    @PostMapping("/register")
    public ResponseEntity<RegisterLocalResponse> registerLocal(@Valid @RequestBody RegisterLocalRequest request) {
        UserAccount userAccount = userAccountApplicationService.registerLocal(
                RegisterLocalCommand.builder()
                        .email(request.getEmail())
                        .password(request.getPassword())
                        .displayName(request.getDisplayName())
                        .build()
        );

        RegisterLocalResponse response = RegisterLocalResponse.builder()
                .userAccountId(userAccount.getId())
                .primaryEmail(userAccount.getPrimaryEmail())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Authenticates a local account and returns access and refresh tokens.
     * @param request validated email, password, and device details
     * @return authentication response
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginLocal(@Valid @RequestBody LoginLocalRequest request) {
        AuthResponse authResponse = userAccountApplicationService.loginLocal(
                LoginLocalCommand.builder()
                        .email(request.getEmail())
                        .password(request.getPassword())
                        .deviceId(request.getDeviceId())
                        .deviceInfo(request.getDeviceInfo())
                        .ip(request.getIp())
                        .build()
        );
        return ResponseEntity.ok(authResponse);
    }

    /**
     * Rotates a refresh token and returns a new access-token response.
     * @param request refresh token supplied by the client
     * @return refreshed authentication response
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse authResponse = userAccountApplicationService.refreshAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(authResponse);
    }

    /**
     * Verifies an account email using a token in the request body.
     * @param request verification token request
     * @return HTTP 204 when verification succeeds
     */
    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        userAccountApplicationService.verifyEmail(request.getVerificationToken());
        return ResponseEntity.noContent().build();
    }

    /**
     * Verifies an email using a token supplied in the verification link.
     * @param token verification token query parameter
     * @return verification result message
     */
    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmailLink(@RequestParam("token") String token) {
        try {
            userAccountApplicationService.verifyEmail(token);
            return ResponseEntity.ok("<html><body>" +
                    "<h1>Email Verified Successfully!</h1>" +
                    "<p>Your account has been activated. You can now return to the app and sign in.</p>" +
                    "</body></html>");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("<html><body>" +
                    "<h1>Verification Failed</h1>" +
                    "<p>" + e.getMessage() + "</p>" +
                    "</body></html>");
        }
    }

    /**
     * Requests a new email-verification message.
     * @param request account email request
     * @return HTTP 204 when the request is accepted
     */
    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        userAccountApplicationService.resendEmailVerification(request.getEmail());
        return ResponseEntity.noContent().build();
    }

    /**
     * Requests reactivation of an inactive account.
     * @param request account email request
     * @return HTTP 204 when the request is accepted
     */
    @PostMapping("/request-reactivation")
    public ResponseEntity<Void> requestReactivation(@Valid @RequestBody ResendVerificationRequest request) {
        userAccountApplicationService.requestReactivation(request.getEmail());
        return ResponseEntity.noContent().build();
    }

    /**
     * Starts the password-reset flow and returns the reset-request identifier.
     * @param request account email request
     * @return reset-request response
     */
    @PostMapping("/password-reset")
    public ResponseEntity<PasswordResetResponse> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        String requestId = userAccountApplicationService.requestPasswordReset(request.getEmail());
        return ResponseEntity.ok(PasswordResetResponse.builder().requestId(requestId).build());
    }

    /**
     * Verifies the one-time password-reset code.
     * @param request reset-request identifier and OTP
     * @return HTTP 204 when the OTP is valid
     */
    @PostMapping("/verify-reset-otp")
    public ResponseEntity<Void> verifyPasswordResetOtp(@Valid @RequestBody VerifyPasswordResetOtpRequest request) {
        userAccountApplicationService.verifyPasswordResetOtp(request.getRequestId(), request.getOtp());
        return ResponseEntity.noContent().build();
    }

    /**
     * Sets a new password for an OTP-verified reset request.
     * @param request verified reset-request identifier and new password
     * @return HTTP 204 when the password is changed
     */
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userAccountApplicationService.resetPassword(request.getResetToken(), request.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    /**
     * Returns the email-verification status for an account email.
     * @param email account email address
     * @return verification status response
     */
    @GetMapping("/status")
    public ResponseEntity<VerificationStatusResponse> getVerificationStatus(@RequestParam("email") String email) {
        UserAccount userAccount = userAccountApplicationService.getUserAccountByEmail(email);
        return ResponseEntity.ok(new VerificationStatusResponse(userAccount.isEmailVerified(), userAccount.getStatus().name()));
    }

    /**
     * Lists the authenticated account's sessions with pagination.
     * @param jwt authenticated principal
     * @param page zero-based page index
     * @param size maximum number of sessions in the page
     * @return session page response
     */
    @GetMapping("/sessions")
        public ResponseEntity<SessionPageResponse> listSessions(@AuthenticationPrincipal Jwt jwt,
                                    @RequestParam(name = "page", defaultValue = "0") int page,
                                    @RequestParam(name = "size", defaultValue = "20") int size) {
        String userId = jwt.getSubject();
        com.ec.chat_backend.identity.user.domain.model.UserSessionPage pageResult = userAccountApplicationService.listSessions(userId, page, size);
        java.util.List<SessionDto> sessions = pageResult.getItems().stream()
            .map(s -> new SessionDto(s.getId(), s.getDeviceId(), s.getDeviceInfo(), s.getIp(), s.getCreatedAt(), s.getLastSeenAt(), s.getRevokedAt()))
            .toList();
        SessionPageResponse resp = new SessionPageResponse(sessions, page, size, pageResult.getTotalElements());
        return ResponseEntity.ok(resp);
        }

    /**
     * Revokes one session belonging to the authenticated account.
     * @param jwt authenticated principal
     * @param sessionId session identifier to revoke
     * @return HTTP 204 when the session is revoked
     */
    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> revokeSession(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") String sessionId) {
        String userId = jwt.getSubject();
        userAccountApplicationService.revokeSession(sessionId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Revokes all sessions belonging to the authenticated account.
     * @param jwt authenticated principal
     * @return HTTP 204 when sessions are revoked
     */
    @PostMapping("/sessions/revoke-all")
    public ResponseEntity<Void> revokeAllSessions(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.revokeAllSessions(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Authenticates a user through the Google/Firebase identity flow.
     * @param request Google identity token and client information
     * @return authentication response
     */
    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleSignIn(@Valid @RequestBody GoogleSignInRequest request) {
        log.info("Received Google Sign-In request");
        AuthResponse authResponse = userAccountApplicationService.googleSignIn(request);
        log.info("Google Sign-In success for user: {}", authResponse.getUserAccountId());
        return ResponseEntity.ok(authResponse);
    }

    /**
     * Registers a new account through Google/Firebase identity.
     * @param request Google registration details
     * @return authentication response
     */
    @PostMapping("/register-google")
    public ResponseEntity<AuthResponse> registerGoogle(@Valid @RequestBody RegisterGoogleRequest request) {
        log.info("Received Register Google request for email: {}", request.getDisplayName()); // Should probably log email if we had it in request but we have it in token
        AuthResponse authResponse = userAccountApplicationService.registerGoogle(request);
        log.info("Register Google success for user: {}", authResponse.getUserAccountId());
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    /**
     * Links a Google identity to the authenticated account.
     * @param jwt authenticated principal
     * @param request Firebase identity token request
     * @return HTTP 204 when the provider is linked
     */
    @PostMapping("/link/google")
    public ResponseEntity<Void> linkGoogle(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody LinkProviderRequest request) {
        String userId = jwt.getSubject();
        userAccountApplicationService.linkGoogleProvider(userId, request.getFirebaseIdToken());
        return ResponseEntity.ok().build();
    }

    /**
     * Adds local credentials to the authenticated account.
     * @param jwt authenticated principal
     * @param request local email and password details
     * @return HTTP 204 when local authentication is linked
     */
    @PostMapping("/bind/local")
    public ResponseEntity<Void> bindLocal(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BindLocalRequest request) {
        String userId = jwt.getSubject();
        userAccountApplicationService.bindLocalProvider(userId, request);
        return ResponseEntity.ok().build();
    }

    /**
     * Removes the Google provider from the authenticated account.
     * @param jwt authenticated principal
     * @return HTTP 204 when the provider is unlinked
     */
    @PostMapping("/unlink/google")
    public ResponseEntity<Void> unlinkGoogle(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.unlinkGoogleProvider(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Deactivates the authenticated account.
     * @param jwt authenticated principal
     * @return HTTP 204 when deactivation is processed
     */
    @PostMapping("/deactivate")
    public ResponseEntity<Void> deactivateAccount(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.deactivateAccount(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Schedules permanent deletion of the authenticated account.
     * @param jwt authenticated principal
     * @return HTTP 204 when deletion is scheduled
     */
    @PostMapping("/schedule-deletion")
    public ResponseEntity<Void> scheduleAccountDeletion(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.scheduleAccountDeletion(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Cancels scheduled deletion for the authenticated account.
     * @param jwt authenticated principal
     * @return HTTP 204 when deletion is cancelled
     */
    @PostMapping("/cancel-deletion")
    public ResponseEntity<Void> cancelDeletion(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.cancelAccountDeletion(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Cancels scheduled deletion using an email-based cancellation link.
     * @param email account email address
     * @return cancellation result message
     */
    @GetMapping("/cancel-deletion-link")
    public ResponseEntity<String> cancelDeletionLink(@RequestParam("email") String email) {
        try {
            userAccountApplicationService.cancelAccountDeletionByEmail(email);
            return ResponseEntity.ok("<html><body style=\"font-family: Arial, sans-serif; text-align: center; padding: 50px;\">" +
                    "<h1 style=\"color: #2563EB;\">Account Deletion Cancelled</h1>" +
                    "<p>Your account deletion request has been successfully cancelled. Your account is now fully active.</p>" +
                    "<p>You can now return to the app and continue using your account.</p>" +
                    "</body></html>");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("<html><body style=\"font-family: Arial, sans-serif; text-align: center; padding: 50px;\">" +
                    "<h1 style=\"color: #f44336;\">Cancellation Failed</h1>" +
                    "<p>" + e.getMessage() + "</p>" +
                    "</body></html>");
        }
    }

    /**
     * Permanently deletes the authenticated account.
     * @param jwt authenticated principal
     * @return HTTP 204 when deletion is processed
     */
    @PostMapping("/delete")
    public ResponseEntity<Void> permanentlyDeleteAccount(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.permanentlyDeleteAccount(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Lists authentication providers linked to the authenticated account.
     * @param jwt authenticated principal
     * @return provider list response
     */
    @GetMapping("/providers")
    public ResponseEntity<com.ec.chat_backend.identity.auth.presentation.ProvidersListResponse> listProviders(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        UserAccount userAccount = userAccountApplicationService.getUserAccountById(userId);
        java.util.List<com.ec.chat_backend.identity.auth.presentation.AuthenticationProviderDto> providers = userAccount.getAuthenticationProviders()
            .stream()
            .map(p -> {
                String email = p.getProviderType().name().equals("LOCAL") ? userAccount.getVdspaceEmail() : userAccount.getGoogleEmail();
                return new com.ec.chat_backend.identity.auth.presentation.AuthenticationProviderDto(
                    p.getProviderType().name(),
                    email,
                    p.isPrimary(),
                    p.getLinkedAt()
                );
            })
            .toList();
        com.ec.chat_backend.identity.auth.presentation.ProvidersListResponse response = 
            new com.ec.chat_backend.identity.auth.presentation.ProvidersListResponse(providers);
        return ResponseEntity.ok(response);
    }
}
