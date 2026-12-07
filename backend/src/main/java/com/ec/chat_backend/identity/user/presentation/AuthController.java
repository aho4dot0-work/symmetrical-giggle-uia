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

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserAccountApplicationService userAccountApplicationService;

    public AuthController(UserAccountApplicationService userAccountApplicationService) {
        this.userAccountApplicationService = userAccountApplicationService;
    }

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

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse authResponse = userAccountApplicationService.refreshAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        userAccountApplicationService.verifyEmail(request.getVerificationToken());
        return ResponseEntity.noContent().build();
    }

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

    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        userAccountApplicationService.resendEmailVerification(request.getEmail());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/request-reactivation")
    public ResponseEntity<Void> requestReactivation(@Valid @RequestBody ResendVerificationRequest request) {
        userAccountApplicationService.requestReactivation(request.getEmail());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password-reset")
    public ResponseEntity<PasswordResetResponse> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        String requestId = userAccountApplicationService.requestPasswordReset(request.getEmail());
        return ResponseEntity.ok(PasswordResetResponse.builder().requestId(requestId).build());
    }

    @PostMapping("/verify-reset-otp")
    public ResponseEntity<Void> verifyPasswordResetOtp(@Valid @RequestBody VerifyPasswordResetOtpRequest request) {
        userAccountApplicationService.verifyPasswordResetOtp(request.getRequestId(), request.getOtp());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userAccountApplicationService.resetPassword(request.getResetToken(), request.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status")
    public ResponseEntity<VerificationStatusResponse> getVerificationStatus(@RequestParam("email") String email) {
        UserAccount userAccount = userAccountApplicationService.getUserAccountByEmail(email);
        return ResponseEntity.ok(new VerificationStatusResponse(userAccount.isEmailVerified(), userAccount.getStatus().name()));
    }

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

    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> revokeSession(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") String sessionId) {
        String userId = jwt.getSubject();
        userAccountApplicationService.revokeSession(sessionId, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sessions/revoke-all")
    public ResponseEntity<Void> revokeAllSessions(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.revokeAllSessions(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleSignIn(@Valid @RequestBody GoogleSignInRequest request) {
        log.info("Received Google Sign-In request");
        AuthResponse authResponse = userAccountApplicationService.googleSignIn(request);
        log.info("Google Sign-In success for user: {}", authResponse.getUserAccountId());
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/register-google")
    public ResponseEntity<AuthResponse> registerGoogle(@Valid @RequestBody RegisterGoogleRequest request) {
        log.info("Received Register Google request for email: {}", request.getDisplayName()); // Should probably log email if we had it in request but we have it in token
        AuthResponse authResponse = userAccountApplicationService.registerGoogle(request);
        log.info("Register Google success for user: {}", authResponse.getUserAccountId());
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    @PostMapping("/link/google")
    public ResponseEntity<Void> linkGoogle(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody LinkProviderRequest request) {
        String userId = jwt.getSubject();
        userAccountApplicationService.linkGoogleProvider(userId, request.getFirebaseIdToken());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/bind/local")
    public ResponseEntity<Void> bindLocal(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BindLocalRequest request) {
        String userId = jwt.getSubject();
        userAccountApplicationService.bindLocalProvider(userId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/unlink/google")
    public ResponseEntity<Void> unlinkGoogle(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.unlinkGoogleProvider(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/deactivate")
    public ResponseEntity<Void> deactivateAccount(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.deactivateAccount(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/schedule-deletion")
    public ResponseEntity<Void> scheduleAccountDeletion(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.scheduleAccountDeletion(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/cancel-deletion")
    public ResponseEntity<Void> cancelDeletion(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.cancelAccountDeletion(userId);
        return ResponseEntity.noContent().build();
    }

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

    @PostMapping("/delete")
    public ResponseEntity<Void> permanentlyDeleteAccount(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        userAccountApplicationService.permanentlyDeleteAccount(userId);
        return ResponseEntity.noContent().build();
    }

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
