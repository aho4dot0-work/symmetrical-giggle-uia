package com.ec.chat_backend.identity.user.application.service;

import com.ec.chat_backend.identity.user.application.command.LoginLocalCommand;
import com.ec.chat_backend.identity.user.application.command.RegisterLocalCommand;
import com.ec.chat_backend.identity.user.application.dto.AuthResponse;
import com.ec.chat_backend.identity.user.domain.exception.AccountStatusException;
import com.ec.chat_backend.identity.user.domain.exception.AuthenticationFailedException;
import com.ec.chat_backend.identity.user.domain.exception.UserAlreadyExistsException;
import com.ec.chat_backend.identity.user.domain.model.AuthenticationProvider;
import com.ec.chat_backend.identity.user.domain.model.Credential;
import com.ec.chat_backend.identity.user.domain.model.EmailVerificationToken;
import com.ec.chat_backend.identity.user.domain.model.LoginHistory;
import com.ec.chat_backend.identity.user.domain.model.PasswordResetToken;
import com.ec.chat_backend.identity.user.domain.model.ProviderType;
import com.ec.chat_backend.identity.user.domain.model.RefreshToken;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.domain.model.UserSession;
import com.ec.chat_backend.identity.user.domain.model.UserStatus;
import com.ec.chat_backend.identity.user.domain.repository.EmailVerificationTokenRepository;
import com.ec.chat_backend.identity.user.domain.repository.LoginHistoryRepository;
import com.ec.chat_backend.identity.user.domain.repository.PasswordResetTokenRepository;
import com.ec.chat_backend.identity.user.domain.repository.RefreshTokenRepository;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.identity.user.domain.repository.UserSessionRepository;
import com.ec.chat_backend.identity.auth.application.FirebaseTokenVerifier;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.google.firebase.auth.FirebaseToken;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordinates account registration, authentication, identity-provider linking,
 * email verification, password recovery, session management, and account lifecycle changes.
 *
 * <p>This application service is the primary use-case boundary for identity operations.
 * It coordinates domain repositories, credential hashing, JWT issuance, external identity
 * verification, notifications, and email delivery.
 */
@Service
public class UserAccountApplicationService {

    /** Logger for account lifecycle and authentication diagnostics. */
    private static final Logger log = LoggerFactory.getLogger(UserAccountApplicationService.class);

    /** Persistence port for account aggregates and linked identities. */
    private final UserAccountRepository userAccountRepository;
    /** Persistence port for authenticated device sessions. */
    private final UserSessionRepository userSessionRepository;
    /** Persistence port for hashed refresh-token records. */
    private final RefreshTokenRepository refreshTokenRepository;
    /** Persistence port for authentication event history. */
    private final LoginHistoryRepository loginHistoryRepository;
    /** Persistence port for email-verification tokens. */
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    /** Persistence port for password-reset OTP records. */
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    /** Component used to derive and verify password and token hashes. */
    private final PasswordHasher passwordHasher;
    /** Component used to issue access JWTs. */
    private final JwtTokenProvider jwtTokenProvider;
    /** Verifies Firebase identity tokens used by Google sign-in. */
    private final FirebaseTokenVerifier firebaseTokenVerifier;
    /** Outbound email port for verification, recovery, and lifecycle messages. */
    private final EmailSender emailSender;
    /** Application service used to create account lifecycle notifications. */
    private final NotificationApplicationService notificationApplicationService;

    /**
     * Creates the identity application service with persistence and external-service dependencies.
     * @param userAccountRepository account repository
     * @param userSessionRepository session repository
     * @param refreshTokenRepository refresh-token repository
     * @param loginHistoryRepository authentication-history repository
     * @param passwordHasher password and secret hashing component
     * @param jwtTokenProvider access-token issuer
     * @param firebaseTokenVerifier Firebase identity-token verifier
     * @param emailVerificationTokenRepository email-verification token repository
     * @param passwordResetTokenRepository password-reset token repository
     * @param emailSender outbound email port
     * @param notificationApplicationService notification application service
     */
    public UserAccountApplicationService(
            UserAccountRepository userAccountRepository,
            UserSessionRepository userSessionRepository,
            RefreshTokenRepository refreshTokenRepository,
            LoginHistoryRepository loginHistoryRepository,
            PasswordHasher passwordHasher,
            JwtTokenProvider jwtTokenProvider,
            FirebaseTokenVerifier firebaseTokenVerifier,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            EmailSender emailSender,
            NotificationApplicationService notificationApplicationService) {
        this.userAccountRepository = userAccountRepository;
        this.userSessionRepository = userSessionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordHasher = passwordHasher;
        this.jwtTokenProvider = jwtTokenProvider;
        this.firebaseTokenVerifier = firebaseTokenVerifier;
        this.emailSender = emailSender;
        this.notificationApplicationService = notificationApplicationService;
    }

    /**
     * Registers a local account, creates its local credential, and initiates email verification.
     * @param command validated local-registration details
     * @return newly persisted account aggregate
     * @throws UserAlreadyExistsException when the primary email is already registered
     */
    @Transactional
    public UserAccount registerLocal(RegisterLocalCommand command) {
        String email = command.getEmail().toLowerCase();
        validatePasswordStrength(command.getPassword());
        userAccountRepository.findByPrimaryEmail(email).ifPresent(existing -> {
            throw new UserAlreadyExistsException("A user with this email already exists");
        });

        Credential credential = passwordHasher.hashPassword(command.getPassword());
        AuthenticationProvider provider = AuthenticationProvider.builder()
                .id(generateId())
                .providerType(ProviderType.LOCAL)
                .providerKey(email)
                .providerData(null)
                .primary(true)
                .linkedAt(Instant.now())
                .credential(credential)
                .build();

        UserAccount userAccount = new UserAccount();
        userAccount.setId(generateId());
        userAccount.setPrimaryEmail(email);
        userAccount.setVdspaceEmail(email);
        userAccount.setDisplayName(command.getDisplayName() != null ? command.getDisplayName() : command.getEmail());
        
        // Generate a unique username from email
        String baseUsername = email.split("@")[0].replaceAll("[^a-zA-Z0-9]", "");
        if (baseUsername.isEmpty()) baseUsername = "user";
        String username = baseUsername;
        int suffix = 1;
        while (userAccountRepository.findByUsername(username).isPresent()) {
            username = baseUsername + suffix++;
        }
        userAccount.setUsername(username);

        userAccount.setAvatarUrl(null);
        userAccount.setEmailVerified(false);
        userAccount.setStatus(UserStatus.INACTIVE);
        userAccount.setPrivacySettings("{}");
        userAccount.setCreatedAt(Instant.now());
        userAccount.setPublicProfile(true);
        userAccount.setProjectsCount(0);
        userAccount.setConnectionsCount(0);
        userAccount.addAuthenticationProvider(provider);

        UserAccount saved = userAccountRepository.save(userAccount);
        sendEmailVerification(saved.getId());
        return saved;
    }

    /**
     * Authenticates a local account, creates a device session, and issues access and refresh tokens.
     * @param command email, password, and client-device details
     * @return authentication response containing the new session and tokens
     * @throws AuthenticationFailedException when the credentials are invalid
     * @throws AccountStatusException when the account cannot sign in in its current state
     */
    @Transactional(noRollbackFor = AccountStatusException.class)
    public AuthResponse loginLocal(LoginLocalCommand command) {
        String identifier = command.getEmail().toLowerCase();
        UserAccount userAccount = userAccountRepository.findByUsername(identifier)
                .or(() -> userAccountRepository.findByProvider(ProviderType.LOCAL, identifier))
                .orElseThrow(() -> {
                    log.warn("Login failed: User not found for identifier {}", identifier);
                    return new AuthenticationFailedException("Invalid email/username or password");
                });

        AuthenticationProvider provider = userAccount.getAuthenticationProviders().stream()
                .filter(p -> p.getProviderType() == ProviderType.LOCAL)
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Login failed: LOCAL provider not found for user {}", userAccount.getId());
                    return new AuthenticationFailedException("Invalid email/username or password");
                });

        if (provider.getCredential() == null || !passwordHasher.verifyPassword(command.getPassword(), provider.getCredential())) {
            log.warn("Login failed: Password mismatch or missing credential for user {}", userAccount.getId());
            throw new AuthenticationFailedException("Invalid email/username or password");
        }

        if (!userAccount.isEmailVerified()) {
            log.warn("Login failed: Email not verified for user {}", userAccount.getId());
            throw new com.ec.chat_backend.identity.user.domain.exception.UserEmailNotVerifiedException("Email verification is required to sign in.");
        }

        checkAccountStatus(userAccount);

        UserSession session = UserSession.builder()
                .id(generateId())
                .userAccountId(userAccount.getId())
                .deviceId(command.getDeviceId())
                .deviceInfo(command.getDeviceInfo())
                .ip(command.getIp())
                .createdAt(Instant.now())
                .lastSeenAt(Instant.now())
                .build();

        userSessionRepository.save(session);
        loginHistoryRepository.save(LoginHistory.builder()
                .id(generateId())
                .userAccountId(userAccount.getId())
                .eventType("LOGIN")
                .sessionId(session.getId())
                .ip(session.getIp())
                .deviceInfo(session.getDeviceInfo())
                .createdAt(Instant.now())
                .build());

        String refreshTokenId = generateId();
        String refreshTokenSecret = generateSecureToken();
        Credential refreshTokenCredential = passwordHasher.hashSecret(refreshTokenSecret);
        String refreshTokenValue = refreshTokenId + "." + refreshTokenSecret;

        RefreshToken refreshToken = RefreshToken.builder()
                .id(refreshTokenId)
                .sessionId(session.getId())
                .refreshTokenHash(refreshTokenCredential.getPasswordHash())
                .salt(refreshTokenCredential.getSalt())
                .algorithm(refreshTokenCredential.getAlgorithm())
                .expiresAt(Instant.now().plusSeconds(60 * 60 * 24 * 30))
                .createdAt(Instant.now())
                .build();
        refreshTokenRepository.save(refreshToken);

        String accessToken = jwtTokenProvider.createAccessToken(userAccount);
        Instant expiresAt = Instant.now().plusSeconds(jwtTokenProvider.getAccessTokenTtlSeconds());

        return AuthResponse.builder()
                .userAccountId(userAccount.getId())
                .primaryEmail(userAccount.getPrimaryEmail())
                .vdspaceEmail(userAccount.getVdspaceEmail())
                .googleEmail(userAccount.getGoogleEmail())
                .displayName(userAccount.getDisplayName())
                .sessionId(session.getId())
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .expiresIn(jwtTokenProvider.getAccessTokenTtlSeconds())
                .expiresAt(expiresAt)
                .scheduledDeletionAt(userAccount.getScheduledDeletionAt())
                .build();
    }

    /**
     * Validates and rotates a refresh token before issuing a new access token.
     * @param refreshTokenValue raw refresh-token value supplied by the client
     * @return authentication response containing rotated tokens
     */
    @Transactional
    public AuthResponse refreshAccessToken(String refreshTokenValue) {
        String[] parts = refreshTokenValue.split("\\.");
        if (parts.length != 2) {
            throw new AuthenticationFailedException("Invalid refresh token");
        }

        String refreshTokenId = parts[0];
        String refreshTokenSecret = parts[1];

        RefreshToken storedToken = refreshTokenRepository.findByIdForUpdate(refreshTokenId)
                .orElseThrow(() -> new AuthenticationFailedException("Invalid refresh token"));

        if (storedToken.getExpiresAt() == null || storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new AuthenticationFailedException("Refresh token expired");
        }

        Credential credential = Credential.builder()
                .passwordHash(storedToken.getRefreshTokenHash())
                .salt(storedToken.getSalt())
                .algorithm(storedToken.getAlgorithm())
                .build();

        if (!passwordHasher.verifySecret(refreshTokenSecret, credential)) {
            throw new AuthenticationFailedException("Invalid refresh token");
        }

        UserSession session = userSessionRepository.findById(storedToken.getSessionId())
                .orElseThrow(() -> new AuthenticationFailedException("Session not found"));

        UserAccount userAccount = userAccountRepository.findById(session.getUserAccountId())
                .orElseThrow(() -> new AuthenticationFailedException("User account not found"));

        String newRefreshTokenId = generateId();
        String newRefreshTokenSecret = generateSecureToken();
        Credential newRefreshTokenCredential = passwordHasher.hashSecret(newRefreshTokenSecret);
        String newRefreshTokenValue = newRefreshTokenId + "." + newRefreshTokenSecret;

        RefreshToken rotatedToken = RefreshToken.builder()
                .id(newRefreshTokenId)
                .sessionId(session.getId())
                .refreshTokenHash(newRefreshTokenCredential.getPasswordHash())
                .salt(newRefreshTokenCredential.getSalt())
                .algorithm(newRefreshTokenCredential.getAlgorithm())
                .expiresAt(Instant.now().plusSeconds(60 * 60 * 24 * 30))
                .createdAt(Instant.now())
                .rotatedFromId(storedToken.getId())
                .build();
        // The source token is single-use. The row lock and transaction prevent
        // concurrent requests from rotating the same token more than once.
        refreshTokenRepository.deleteById(storedToken.getId());
        refreshTokenRepository.save(rotatedToken);

        String accessToken = jwtTokenProvider.createAccessToken(userAccount);
        Instant expiresAt = Instant.now().plusSeconds(jwtTokenProvider.getAccessTokenTtlSeconds());

        return AuthResponse.builder()
                .userAccountId(userAccount.getId())
                .primaryEmail(userAccount.getPrimaryEmail())
                .vdspaceEmail(userAccount.getVdspaceEmail())
                .googleEmail(userAccount.getGoogleEmail())
                .displayName(userAccount.getDisplayName())
                .sessionId(session.getId())
                .accessToken(accessToken)
                .refreshToken(newRefreshTokenValue)
                .expiresIn(jwtTokenProvider.getAccessTokenTtlSeconds())
                .expiresAt(expiresAt)
                .scheduledDeletionAt(userAccount.getScheduledDeletionAt())
                .build();
    }

    /**
     * Issues an email-verification token and sends it to the account's canonical address.
     * @param userAccountId account identifier
     * @return generated verification token value
     */
    @Transactional
    public String sendEmailVerification(String userAccountId) {
        UserAccount userAccount = userAccountRepository.findById(userAccountId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));
        if (userAccount.isEmailVerified()) {
            throw new IllegalStateException("Email already verified");
        }
        String tokenValue = createEmailVerificationToken(userAccountId);
        emailSender.sendVerificationEmail(getCanonicalRecipientEmail(userAccount), tokenValue);
        return tokenValue;
    }

    /**
     * Issues a new verification token for the account associated with the supplied email.
     * @param email account email address
     * @return generated verification token value
     */
    @Transactional
    public String resendEmailVerification(String email) {
        UserAccount userAccount = userAccountRepository.findByAnyEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));
        if (userAccount.isEmailVerified()) {
            throw new IllegalStateException("Email already verified");
        }
        String tokenValue = createEmailVerificationToken(userAccount.getId());
        emailSender.sendVerificationEmail(getCanonicalRecipientEmail(userAccount), tokenValue);
        return tokenValue;
    }

    /**
     * Creates a password-reset request and sends a one-time verification code.
     * @param email account email address
     * @return reset-request identifier used by subsequent OTP verification and reset calls
     */
    @Transactional
    public String requestPasswordReset(String email) {
        UserAccount userAccount = userAccountRepository.findByAnyEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));

        userAccount.getAuthenticationProviders().stream()
                .filter(p -> p.getProviderType() == ProviderType.LOCAL)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Password reset is only available for accounts with a local password."));
        
        String otp = String.format("%06d", new java.security.SecureRandom().nextInt(1000000));
        String requestId = generateId();
        Credential tokenCredential = passwordHasher.hashSecret(otp);

        PasswordResetToken token = PasswordResetToken.builder()
                .id(requestId)
                .userAccountId(userAccount.getId())
                .tokenHash(tokenCredential.getPasswordHash())
                .salt(tokenCredential.getSalt())
                .algorithm(tokenCredential.getAlgorithm())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60 * 15)) // 15 minutes for OTP
                .createdAt(Instant.now())
                .build();
        passwordResetTokenRepository.save(token);

        emailSender.sendPasswordResetEmail(getCanonicalRecipientEmail(userAccount), otp);
        return requestId;
    }

    /**
     * Verifies the one-time code associated with a password-reset request.
     * @param requestId reset-request identifier
     * @param otp one-time code received by email
     */
    @Transactional
    public void verifyPasswordResetOtp(String requestId, String otp) {
        PasswordResetToken storedToken = passwordResetTokenRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset request"));

        if (storedToken.getUsedAt() != null) {
            throw new IllegalStateException("Password reset request already used");
        }
        if (storedToken.getExpiresAt() == null || storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Password reset code expired");
        }

        Credential credential = Credential.builder()
                .passwordHash(storedToken.getTokenHash())
                .salt(storedToken.getSalt())
                .algorithm(storedToken.getAlgorithm())
                .build();

        if (!passwordHasher.verifySecret(otp, credential)) {
            throw new IllegalArgumentException("Invalid password reset code");
        }

        storedToken.setVerifiedAt(Instant.now());
        passwordResetTokenRepository.save(storedToken);
    }

    /**
     * Changes the account password after the reset request's OTP has been verified.
     * @param requestId verified reset-request identifier
     * @param newPassword replacement plaintext password, hashed before persistence
     */
    @Transactional
    public void resetPassword(String requestId, String newPassword) {
        validatePasswordStrength(newPassword);
        PasswordResetToken storedToken = passwordResetTokenRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset request"));

        if (storedToken.getUsedAt() != null) {
            throw new IllegalStateException("Password reset request already used");
        }
        if (storedToken.getVerifiedAt() == null) {
            throw new IllegalStateException("Password reset code not verified");
        }
        if (storedToken.getExpiresAt() == null || storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Password reset request expired");
        }

        storedToken.setUsedAt(Instant.now());
        passwordResetTokenRepository.save(storedToken);

        UserAccount userAccount = userAccountRepository.findById(storedToken.getUserAccountId())
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));

        AuthenticationProvider provider = userAccount.findProvider(ProviderType.LOCAL, userAccount.getPrimaryEmail())
                .orElseThrow(() -> new IllegalStateException("Password reset is only available for local accounts"));
        provider.setCredential(passwordHasher.hashPassword(newPassword));
        userAccountRepository.save(userAccount);
    }

    /**
     * Verifies an account email using the supplied time-limited token.
     * @param verificationTokenValue raw verification token value
     */
    @Transactional
    public void verifyEmail(String verificationTokenValue) {
        String[] parts = verificationTokenValue.split("\\.");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid verification token");
        }
        String tokenId = parts[0];
        String tokenSecret = parts[1];

        EmailVerificationToken storedToken = emailVerificationTokenRepository.findById(tokenId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));

        if (storedToken.getVerifiedAt() != null) {
            throw new IllegalStateException("Verification token already used");
        }
        if (storedToken.getExpiresAt() == null || storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Verification token expired");
        }

        Credential credential = Credential.builder()
                .passwordHash(storedToken.getTokenHash())
                .salt(storedToken.getSalt())
                .algorithm(storedToken.getAlgorithm())
                .build();

        if (!passwordHasher.verifySecret(tokenSecret, credential)) {
            throw new IllegalArgumentException("Invalid verification token");
        }

        storedToken.setVerifiedAt(Instant.now());
        emailVerificationTokenRepository.save(storedToken);

        UserAccount userAccount = userAccountRepository.findById(storedToken.getUserAccountId())
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));
        
        boolean updated = false;
        if (!userAccount.isEmailVerified()) {
            userAccount.setEmailVerified(true);
            updated = true;
        }
        if (userAccount.getStatus() != UserStatus.ACTIVE) {
            userAccount.setStatus(UserStatus.ACTIVE);
            userAccount.setScheduledDeletionAt(null);
            updated = true;
        }
        
        if (updated) {
            userAccountRepository.save(userAccount);
            
            notificationApplicationService.createNotification(
                    userAccount.getId(),
                    NotificationType.ACCOUNT_ACTIVATED,
                    "Account activated",
                    "Your account has been successfully activated. Welcome to VDSpace!",
                    "verified_user",
                    null
            );

            // If it was a reactivation (status was not ACTIVE before), send reactivated email
            // (verifyEmail also handles first-time activation, but we can treat them similarly for now or distinguish)
            emailSender.sendAccountReactivatedEmail(getCanonicalRecipientEmail(userAccount));
        }
    }

    /**
     * Creates and persists a new email-verification token for an account.
     * @param userAccountId account identifier
     * @return serialized verification token
     */
    private String createEmailVerificationToken(String userAccountId) {
        String tokenId = generateId();
        String tokenSecret = generateSecureToken();
        Credential tokenCredential = passwordHasher.hashSecret(tokenSecret);

        EmailVerificationToken token = EmailVerificationToken.builder()
                .id(tokenId)
                .userAccountId(userAccountId)
                .tokenHash(tokenCredential.getPasswordHash())
                .salt(tokenCredential.getSalt())
                .algorithm(tokenCredential.getAlgorithm())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60 * 60 * 24))
                .createdAt(Instant.now())
                .build();
        emailVerificationTokenRepository.save(token);
        return tokenId + "." + tokenSecret;
    }

    /** @return a newly generated identifier */
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** @return a cryptographically random token value */
    private String generateSecureToken() {
        return UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Lists an account's sessions in descending creation-time order.
     * @param userAccountId account identifier
     * @param page zero-based page index
     * @param size requested page size
     * @return session page with total-result metadata
     */
    @Transactional(readOnly = true)
    public com.ec.chat_backend.identity.user.domain.model.UserSessionPage listSessions(String userAccountId, int page, int size) {
        return userSessionRepository.findByUserAccountId(userAccountId, page, size);
    }

    /**
     * Revokes one session after confirming that it belongs to the account.
     * @param sessionId session identifier to revoke
     * @param userAccountId account identifier that owns the session
     */
    @Transactional
    public void revokeSession(String sessionId, String userAccountId) {
        UserSession session = userSessionRepository.findById(sessionId)
                .orElseThrow(() -> new AuthenticationFailedException("Session not found"));
        if (!session.getUserAccountId().equals(userAccountId)) {
            throw new AuthenticationFailedException("Not authorized to revoke this session");
        }
        session.setRevokedAt(Instant.now());
        userSessionRepository.save(session);
        loginHistoryRepository.save(LoginHistory.builder()
                .id(generateId())
                .userAccountId(userAccountId)
                .eventType("LOGOUT")
                .sessionId(session.getId())
                .ip(session.getIp())
                .deviceInfo(session.getDeviceInfo())
                .createdAt(session.getRevokedAt())
                .build());
        refreshTokenRepository.deleteBySessionId(session.getId());
    }

    /** Revokes all sessions and refresh tokens belonging to an account.
     * @param userAccountId account identifier
     */
    @Transactional
    public void revokeAllSessions(String userAccountId) {
        java.util.List<UserSession> sessions = userSessionRepository.findByUserAccountId(userAccountId);
        java.time.Instant now = java.time.Instant.now();
        for (UserSession s : sessions) {
            if (s.getRevokedAt() == null) {
                s.setRevokedAt(now);
                userSessionRepository.save(s);
                loginHistoryRepository.save(LoginHistory.builder()
                        .id(generateId())
                        .userAccountId(userAccountId)
                        .eventType("LOGOUT")
                        .sessionId(s.getId())
                        .ip(s.getIp())
                        .deviceInfo(s.getDeviceInfo())
                        .createdAt(now)
                        .build());
                refreshTokenRepository.deleteBySessionId(s.getId());
            }
        }
    }

    /**
     * Authenticates a Google identity token and creates or resolves its linked account.
     * @param request Google/Firebase sign-in request
     * @return authentication response for the resolved account
     */
    @Transactional(noRollbackFor = AccountStatusException.class)
    public AuthResponse googleSignIn(com.ec.chat_backend.identity.user.presentation.GoogleSignInRequest request) {
        if ("DEBUG_PING".equals(request.getFirebaseIdToken())) {
            return AuthResponse.builder().userAccountId("debug-ok").build();
        }

        FirebaseToken decoded = firebaseTokenVerifier.verify(request.getFirebaseIdToken());
        String firebaseUid = decoded.getUid();
        String email = ((String) decoded.getClaims().get("email")).toLowerCase();
        log.info("Google Token verified. Email: {}", email);

        UserAccount userAccount = userAccountRepository.findByProvider(ProviderType.GOOGLE, firebaseUid)
                .map(existing -> {
                    // Update Google email if it changed in Google (canonical source for this provider)
                    if (!email.equals(existing.getGoogleEmail())) {
                        log.info("Updating Google email from Google Sign-In: {} -> {}", existing.getGoogleEmail(), email);
                        existing.setGoogleEmail(email);
                        // Also update primary email if this is a Google-only account or if we want to sync
                        if (existing.getVdspaceEmail() == null) {
                            existing.setPrimaryEmail(email);
                        }
                        return userAccountRepository.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> userAccountRepository.findByAnyEmail(email).map(existing -> {
                    log.info("Linking Google provider to existing account: {}", email);
                    AuthenticationProvider provider = AuthenticationProvider.builder()
                            .id(generateId())
                            .providerType(ProviderType.GOOGLE)
                            .providerKey(firebaseUid)
                            .providerData(null)
                            .primary(false)
                            .linkedAt(Instant.now())
                            .build();
                    existing.addAuthenticationProvider(provider);
                    existing.setGoogleEmail(email);
                    return userAccountRepository.save(existing);
                }).orElse(null));

        if (userAccount == null) {
            log.info("New Google user detected. Onboarding required for email: {}", email);
            return AuthResponse.builder()
                    .onboardingRequired(true)
                    .primaryEmail(email)
                    .displayName((String) decoded.getClaims().getOrDefault("name", email))
                    .build();
        }

        log.info("Google Sign-In user account found: {}", userAccount.getId());
        checkAccountStatus(userAccount);

        log.info("Creating new session for user: {}", userAccount.getId());
        UserSession session = UserSession.builder()
                .id(generateId())
                .userAccountId(userAccount.getId())
                .deviceId(request.getDeviceId())
                .deviceInfo(request.getDeviceInfo())
                .ip(request.getIp())
                .createdAt(Instant.now())
                .lastSeenAt(Instant.now())
                .build();
        userSessionRepository.save(session);
        loginHistoryRepository.save(LoginHistory.builder()
                .id(generateId())
                .userAccountId(userAccount.getId())
                .eventType("LOGIN")
                .sessionId(session.getId())
                .ip(session.getIp())
                .deviceInfo(session.getDeviceInfo())
                .createdAt(Instant.now())
                .build());

        String refreshTokenId = generateId();
        String refreshTokenSecret = generateSecureToken();
        Credential refreshTokenCredential = passwordHasher.hashSecret(refreshTokenSecret);
        String refreshTokenValue = refreshTokenId + "." + refreshTokenSecret;

        log.info("Generating tokens for user: {}", userAccount.getId());
        RefreshToken refreshToken = RefreshToken.builder()
                .id(refreshTokenId)
                .sessionId(session.getId())
                .refreshTokenHash(refreshTokenCredential.getPasswordHash())
                .salt(refreshTokenCredential.getSalt())
                .algorithm(refreshTokenCredential.getAlgorithm())
                .expiresAt(Instant.now().plusSeconds(60 * 60 * 24 * 30))
                .createdAt(Instant.now())
                .build();
        refreshTokenRepository.save(refreshToken);

        String accessToken = jwtTokenProvider.createAccessToken(userAccount);
        Instant expiresAt = Instant.now().plusSeconds(jwtTokenProvider.getAccessTokenTtlSeconds());

        log.info("Google Sign-In complete for user: {}", userAccount.getId());
        return AuthResponse.builder()
                .userAccountId(userAccount.getId())
                .primaryEmail(userAccount.getPrimaryEmail())
                .vdspaceEmail(userAccount.getVdspaceEmail())
                .googleEmail(userAccount.getGoogleEmail())
                .displayName(userAccount.getDisplayName())
                .sessionId(session.getId())
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .expiresIn(jwtTokenProvider.getAccessTokenTtlSeconds())
                .expiresAt(expiresAt)
                .scheduledDeletionAt(userAccount.getScheduledDeletionAt())
                .build();
    }

    /**
     * Registers an account using a verified Google identity and creates its first session.
     * @param request Google registration details
     * @return authentication response for the newly registered account
     */
    @Transactional
    public AuthResponse registerGoogle(com.ec.chat_backend.identity.user.presentation.RegisterGoogleRequest request) {
        log.info("Starting Google registration for display name: {}", request.getDisplayName());
        FirebaseToken decoded = firebaseTokenVerifier.verify(request.getFirebaseIdToken());
        String firebaseUid = decoded.getUid();
        String email = ((String) decoded.getClaims().get("email")).toLowerCase();

        userAccountRepository.findByProvider(ProviderType.GOOGLE, firebaseUid).ifPresent(u -> {
            throw new UserAlreadyExistsException("Google account already registered");
        });
        userAccountRepository.findByPrimaryEmail(email).ifPresent(u -> {
            throw new UserAlreadyExistsException("A user with this email already exists. Try signing in to link your Google account.");
        });

        UserAccount userAccount = new UserAccount();
        userAccount.setId(generateId());
        userAccount.setPrimaryEmail(email);
        userAccount.setGoogleEmail(email);
        userAccount.setDisplayName(request.getDisplayName());
        
        // Generate a default username if missing or empty
        String username = request.getUsername();
        if (username == null || username.isBlank()) {
            username = email.split("@")[0] + "_" + generateId().substring(0, 4);
        }
        userAccount.setUsername(username);
        
        userAccount.setAvatarUrl((String) decoded.getClaims().get("picture"));
        userAccount.setEmailVerified(true); // Google emails are verified
        userAccount.setStatus(UserStatus.ACTIVE);
        userAccount.setPrivacySettings("{}");
        userAccount.setCreatedAt(Instant.now());
        userAccount.setPublicProfile(true);
        userAccount.setProjectsCount(0);
        userAccount.setConnectionsCount(0);

        AuthenticationProvider provider = AuthenticationProvider.builder()
                .id(generateId())
                .providerType(ProviderType.GOOGLE)
                .providerKey(firebaseUid)
                .providerData(null)
                .primary(true)
                .linkedAt(Instant.now())
                .build();
        userAccount.addAuthenticationProvider(provider);

        UserAccount saved = userAccountRepository.save(userAccount);
        log.info("Google registration successful. User ID: {}", saved.getId());

        UserSession session = UserSession.builder()
                .id(generateId())
                .userAccountId(saved.getId())
                .deviceId(request.getDeviceId())
                .deviceInfo(request.getDeviceInfo())
                .ip(request.getIp())
                .createdAt(Instant.now())
                .lastSeenAt(Instant.now())
                .build();
        userSessionRepository.save(session);
        log.info("Created session for new Google user: {}", session.getId());

        String refreshTokenId = generateId();
        String refreshTokenSecret = generateSecureToken();
        Credential refreshTokenCredential = passwordHasher.hashSecret(refreshTokenSecret);
        String refreshTokenValue = refreshTokenId + "." + refreshTokenSecret;

        RefreshToken refreshToken = RefreshToken.builder()
                .id(refreshTokenId)
                .sessionId(session.getId())
                .refreshTokenHash(refreshTokenCredential.getPasswordHash())
                .salt(refreshTokenCredential.getSalt())
                .algorithm(refreshTokenCredential.getAlgorithm())
                .expiresAt(Instant.now().plusSeconds(60 * 60 * 24 * 30))
                .createdAt(Instant.now())
                .build();
        refreshTokenRepository.save(refreshToken);

        String accessToken = jwtTokenProvider.createAccessToken(saved);
        Instant expiresAt = Instant.now().plusSeconds(jwtTokenProvider.getAccessTokenTtlSeconds());

        return AuthResponse.builder()
                .userAccountId(saved.getId())
                .primaryEmail(saved.getPrimaryEmail())
                .vdspaceEmail(saved.getVdspaceEmail())
                .googleEmail(saved.getGoogleEmail())
                .displayName(saved.getDisplayName())
                .sessionId(session.getId())
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .expiresIn(jwtTokenProvider.getAccessTokenTtlSeconds())
                .expiresAt(expiresAt)
                .scheduledDeletionAt(userAccount.getScheduledDeletionAt())
                .build();
    }

    /**
     * Links a verified Google identity to an existing account.
     * @param userAccountId account identifier receiving the provider link
     * @param firebaseIdToken Firebase identity token to verify
     */
    @Transactional
    public void linkGoogleProvider(String userAccountId, String firebaseIdToken) {
        FirebaseToken decoded = firebaseTokenVerifier.verify(firebaseIdToken);
        String firebaseUid = decoded.getUid();
        String googleEmail = ((String) decoded.getClaims().get("email")).toLowerCase();

        UserAccount userAccount = userAccountRepository.findById(userAccountId)
                .orElseThrow(() -> new AuthenticationFailedException("User not found"));

        // Check if this Google identity is already linked to another account
        userAccountRepository.findByProvider(ProviderType.GOOGLE, firebaseUid).ifPresent(other -> {
            if (!other.getId().equals(userAccountId)) {
                throw new IllegalStateException("This Google account is already linked to another user.");
            }
        });

        // Check if the email from Google is used by another account as their primary email
        userAccountRepository.findByPrimaryEmail(googleEmail).ifPresent(other -> {
            if (!other.getId().equals(userAccountId)) {
                throw new IllegalStateException("The email address from this Google account is already in use by another user.");
            }
        });

        boolean wasAlreadyLinked = userAccount.getAuthenticationProviders().stream()
                .anyMatch(p -> p.getProviderType() == ProviderType.GOOGLE);
        String oldPrimaryEmail = userAccount.getPrimaryEmail();

        // Remove existing Google provider if any (to support changing the linked account)
        java.util.List<AuthenticationProvider> providers = new java.util.ArrayList<>(userAccount.getAuthenticationProviders());
        providers.removeIf(p -> p.getProviderType() == ProviderType.GOOGLE);
        userAccount.setAuthenticationProviders(providers);

        AuthenticationProvider provider = AuthenticationProvider.builder()
                .id(generateId())
                .providerType(ProviderType.GOOGLE)
                .providerKey(firebaseUid)
                .providerData(null)
                .primary(false)
                .linkedAt(Instant.now())
                .build();
        userAccount.addAuthenticationProvider(provider);
        
        // Update Google email explicitly
        userAccount.setGoogleEmail(googleEmail);
        
        // Update primary email only if no VDSpace email exists
        if (userAccount.getVdspaceEmail() == null) {
            userAccount.setPrimaryEmail(googleEmail);
        }

        userAccountRepository.save(userAccount);

        // Notifications
        if (wasAlreadyLinked) {
            notificationApplicationService.createNotification(
                    userAccountId,
                    NotificationType.GOOGLE_ACCOUNT_CHANGED,
                    "Google account changed",
                    "You have successfully changed your linked Google account to " + googleEmail,
                    "swap_horiz",
                    Map.of("email", googleEmail)
            );
        } else {
            notificationApplicationService.createNotification(
                    userAccountId,
                    NotificationType.GOOGLE_ACCOUNT_LINKED,
                    "Google account linked",
                    "You have successfully linked your Google account: " + googleEmail,
                    "link",
                    Map.of("email", googleEmail)
            );
        }

        if (!googleEmail.equals(oldPrimaryEmail)) {
            notificationApplicationService.createNotification(
                    userAccountId,
                    NotificationType.PRIMARY_EMAIL_UPDATED,
                    "Primary email updated",
                    "Your primary email has been updated to " + googleEmail,
                    "email",
                    Map.of("oldEmail", oldPrimaryEmail, "newEmail", googleEmail)
            );
        }
    }

    /** Removes the linked Google provider from an account when local authentication remains available.
     * @param userAccountId account identifier
     */
    @Transactional
    public void unlinkGoogleProvider(String userAccountId) {
        UserAccount userAccount = userAccountRepository.findById(userAccountId)
                .orElseThrow(() -> new AuthenticationFailedException("User not found"));
        java.util.Optional<AuthenticationProvider> opt = userAccount.getAuthenticationProviders().stream()
                .filter(p -> p.getProviderType() == ProviderType.GOOGLE)
                .findFirst();
        if (opt.isEmpty()) {
            throw new IllegalStateException("No Google provider linked");
        }
        AuthenticationProvider provider = opt.get();
        
        // Prevent leaving the account without any authentication method
        if (userAccount.getAuthenticationProviders().size() <= 1) {
            throw new IllegalStateException("This account currently uses Google as its only sign-in method. " +
                    "To unlink Google, first create a VDSpace account or link a different Google account.");
        }

        String oldPrimaryEmail = userAccount.getPrimaryEmail();

        java.util.List<AuthenticationProvider> remaining = new java.util.ArrayList<>(userAccount.getAuthenticationProviders());
        remaining.removeIf(p -> p.getId().equals(provider.getId()));
        userAccount.setAuthenticationProviders(remaining);

        // Clear Google email
        userAccount.setGoogleEmail(null);

        // Restore primary email to VDSpace email if available
        if (userAccount.getVdspaceEmail() != null) {
            userAccount.setPrimaryEmail(userAccount.getVdspaceEmail());
        }

        userAccountRepository.save(userAccount);

        notificationApplicationService.createNotification(
                userAccountId,
                NotificationType.SECURITY_EVENT,
                "Google account unlinked",
                "Your Google account has been unlinked from your profile.",
                "link_off",
                null
        );

        if (!userAccount.getPrimaryEmail().equals(oldPrimaryEmail)) {
            notificationApplicationService.createNotification(
                    userAccountId,
                    NotificationType.PRIMARY_EMAIL_UPDATED,
                    "Primary email restored",
                    "Your primary email has been restored to " + userAccount.getPrimaryEmail(),
                    "email",
                    Map.of("oldEmail", oldPrimaryEmail, "newEmail", userAccount.getPrimaryEmail())
            );
        }
    }

    /**
     * Retrieves an account by identifier.
     * @param userAccountId account identifier
     * @return matching account aggregate
     */
    @Transactional(readOnly = true)
    public UserAccount getUserAccountById(String userAccountId) {
        return userAccountRepository.findById(userAccountId)
                .orElseThrow(() -> new AuthenticationFailedException("User not found"));
    }

    /**
     * Checks whether the account associated with an email has verified its address.
     * @param email account email address
     * @return {@code true} when the account exists and its email is verified
     */
    @Transactional(readOnly = true)
    public boolean isEmailVerified(String email) {
        return userAccountRepository.findByPrimaryEmail(email.toLowerCase())
                .map(UserAccount::isEmailVerified)
                .orElse(false);
    }

    /**
     * Retrieves an account by its canonical email address.
     * @param email account email address
     * @return matching account aggregate
     */
    @Transactional(readOnly = true)
    public UserAccount getUserAccountByEmail(String email) {
        return userAccountRepository.findByAnyEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));
    }

    /**
     * Applies the supported profile fields from a user update request.
     * @param userId account identifier being updated
     * @param request requested profile changes
     * @return updated account aggregate
     */
    @Transactional
    public UserAccount updateProfile(String userId, com.ec.chat_backend.identity.user.presentation.UpdateUserProfileRequest request) {
        UserAccount userAccount = getUserAccountById(userId);
        if (request.getDisplayName() != null) {
            userAccount.setDisplayName(request.getDisplayName());
        }
        if (request.getUsername() != null && !request.getUsername().equals(userAccount.getUsername())) {
            // Check if username is taken
            userAccountRepository.findByUsername(request.getUsername()).ifPresent(other -> {
                if (!other.getId().equals(userId)) {
                    throw new UserAlreadyExistsException("This username is already taken. Please choose another one.");
                }
            });
            userAccount.setUsername(request.getUsername());
        }
        if (request.getProfessionalStatus() != null) {
            userAccount.setProfessionalStatus(request.getProfessionalStatus());
        }
        if (request.getBio() != null) {
            userAccount.setBio(request.getBio());
        }
        if (request.getPhoneNumber() != null) {
            userAccount.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getLocation() != null) {
            userAccount.setLocation(request.getLocation());
        }
        if (request.getAvatarUrl() != null) {
            userAccount.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getPublicProfile() != null) {
            userAccount.setPublicProfile(request.getPublicProfile());
        }
        return userAccountRepository.save(userAccount);
    }

    /**
     * Updates the profile avatar URL for an account.
     * @param userId account identifier
     * @param avatarUrl new avatar URL
     * @return updated account aggregate
     */
    @Transactional
    public UserAccount updateAvatar(String userId, String avatarUrl) {
        UserAccount userAccount = getUserAccountById(userId);
        userAccount.setAvatarUrl(avatarUrl);
        return userAccountRepository.save(userAccount);
    }

    /**
     * Enforces the local password complexity policy.
     * @param password candidate plaintext password
     */
    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            throw new IllegalArgumentException("Password must contain at least one special character");
        }
    }

    /** Inactivates an account and applies the associated session and notification effects.
     * @param userId account identifier
     */
    @Transactional
    public void deactivateAccount(String userId) {
        UserAccount userAccount = getUserAccountById(userId);
        userAccount.setStatus(UserStatus.INACTIVE);
        userAccountRepository.save(userAccount);
        
        notificationApplicationService.createNotification(
                userId,
                NotificationType.ACCOUNT_INACTIVATED,
                "Account inactivated",
                "Your account has been temporarily inactivated. You can reactivate it anytime by signing in.",
                "person_off",
                null
        );
        
        emailSender.sendAccountInactivatedEmail(getCanonicalRecipientEmail(userAccount));
        
        revokeAllSessions(userId);
    }

    /** Schedules permanent account deletion and notifies the account owner.
     * @param userId account identifier
     */
    @Transactional
    public void scheduleAccountDeletion(String userId) {
        UserAccount userAccount = getUserAccountById(userId);
        userAccount.setStatus(UserStatus.DELETION_SCHEDULED);
        Instant scheduledAt = Instant.now().plus(java.time.Duration.ofDays(30));
        userAccount.setScheduledDeletionAt(scheduledAt);
        
        userAccountRepository.save(userAccount);

        String dateStr = java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                .withZone(java.time.ZoneId.of("UTC"))
                .format(scheduledAt);

        notificationApplicationService.createNotification(
                userId,
                NotificationType.ACCOUNT_DELETION_SCHEDULED,
                "Account deletion scheduled",
                "Your account is scheduled for deletion on " + dateStr + ". You can cancel this request anytime.",
                "auto_delete",
                java.util.Map.of("action", "CANCEL_DELETION")
        );

        emailSender.sendDeletionScheduledEmail(getCanonicalRecipientEmail(userAccount), scheduledAt);
    }

    /** Cancels a scheduled account deletion for the specified account.
     * @param userId account identifier
     */
    @Transactional
    public void cancelAccountDeletion(String userId) {
        UserAccount userAccount = getUserAccountById(userId);
        if (userAccount.getStatus() != UserStatus.DELETION_SCHEDULED && userAccount.getScheduledDeletionAt() == null) {
            throw new IllegalStateException("Account is not scheduled for deletion.");
        }
        userAccount.setStatus(UserStatus.ACTIVE);
        userAccount.setScheduledDeletionAt(null);
        userAccountRepository.save(userAccount);

        notificationApplicationService.createNotification(
                userId,
                NotificationType.ACCOUNT_DELETION_CANCELLED,
                "Account deletion cancelled",
                "Your account deletion request has been cancelled. Your account is now fully active.",
                "check_circle",
                null
        );

        emailSender.sendDeletionCancelledEmail(getCanonicalRecipientEmail(userAccount));
    }

    /**
     * Rejects operations that are not allowed for the account's lifecycle state.
     * @param userAccount account whose state is being checked
     */
    private void checkAccountStatus(UserAccount userAccount) {
        if (userAccount.getStatus() == UserStatus.ACTIVE || userAccount.getStatus() == UserStatus.DELETION_SCHEDULED) {
            return;
        }

        log.warn("Account status check failed: Status is {} for user {}", userAccount.getStatus(), userAccount.getId());
        
        if (userAccount.getStatus() == UserStatus.INACTIVE) {
            throw new AccountStatusException(
                "Account is inactive.",
                userAccount.getStatus(), 
                userAccount.getPrimaryEmail(),
                userAccount.getScheduledDeletionAt()
            );
        } else if (userAccount.getStatus() == UserStatus.DELETED) {
            throw new AuthenticationFailedException("Account has been deleted.");
        } else {
            throw new AuthenticationFailedException("Account is not active.");
        }
    }

    /** Cancels a scheduled account deletion using the account's canonical email.
     * @param email account email address
     */
    @Transactional
    public void cancelAccountDeletionByEmail(String email) {
        UserAccount userAccount = userAccountRepository.findByAnyEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));
        cancelAccountDeletion(userAccount.getId());
    }

    /** Permanently removes account data and associated identity/session records.
     * @param userId account identifier
     */
    @Transactional
    public void permanentlyDeleteAccount(String userId) {
        UserAccount userAccount = getUserAccountById(userId);
        String email = getCanonicalRecipientEmail(userAccount);
        
        // Delete all related data
        java.util.List<UserSession> sessions = userSessionRepository.findByUserAccountId(userId);
        for (UserSession session : sessions) {
            refreshTokenRepository.deleteBySessionId(session.getId());
        }
        userSessionRepository.deleteByUserAccountId(userId);
        loginHistoryRepository.deleteByUserAccountId(userId);
        emailVerificationTokenRepository.deleteByUserAccountId(userId);
        passwordResetTokenRepository.deleteByUserAccountId(userId);
        
        // Remove Google binding explicitly if any (although deleteById handles it via cascade/adapter, 
        // we follow SSOT for explicit cleanup in lifecycle actions)
        java.util.List<AuthenticationProvider> providers = new java.util.ArrayList<>(userAccount.getAuthenticationProviders());
        providers.removeIf(p -> p.getProviderType() == ProviderType.GOOGLE);
        userAccount.setAuthenticationProviders(providers);
        
        // Finally delete the user account (which also deletes providers and credentials via our adapter)
        userAccountRepository.deleteById(userId);

        // Send confirmation email
        emailSender.sendPermanentDeletionEmail(email);
    }

    /** Processes accounts whose scheduled permanent-deletion time has elapsed. */
    @Scheduled(cron = "0 0 0 * * *") // Every day at midnight
    @Transactional
    public void processScheduledDeletions() {
        log.info("Processing scheduled account deletions...");
        java.util.List<UserAccount> scheduled = userAccountRepository.findByStatusAndScheduledDeletionAtBefore(UserStatus.DELETION_SCHEDULED, Instant.now());
        for (UserAccount account : scheduled) {
            log.info("Executing scheduled deletion for user: {}", account.getId());
            permanentlyDeleteAccount(account.getId());
        }
    }

    /** Starts the account-reactivation verification flow for an inactive account.
     * @param email account email address
     */
    @Transactional
    public void requestReactivation(String email) {
        if (email == null) throw new IllegalArgumentException("Email is required");
        String normalizedEmail = email.trim().toLowerCase();

        // SSOT: Use canonical email resolution across all providers
        UserAccount userAccount = userAccountRepository.findByAnyEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        String recipientEmail = getCanonicalRecipientEmail(userAccount);
        log.info("Requesting reactivation for user {}. Recipient email: {}. Account details: status={}, emailVerified={}, googleEmail={}, vdspaceEmail={}", 
                userAccount.getId(), recipientEmail, userAccount.getStatus(), userAccount.isEmailVerified(), userAccount.getGoogleEmail(), userAccount.getVdspaceEmail());

        if (userAccount.getStatus() == UserStatus.ACTIVE) {
            throw new IllegalStateException("Account is already active");
        }
        if (userAccount.getStatus() == UserStatus.DELETED) {
            throw new IllegalStateException("Account has been permanently deleted and cannot be reactivated.");
        }

        String tokenValue = createEmailVerificationToken(userAccount.getId());
        emailSender.sendReactivationEmail(recipientEmail, tokenValue);

        notificationApplicationService.createNotification(
                userAccount.getId(),
                NotificationType.REACTIVATION_REQUESTED,
                "Reactivation requested",
                "A reactivation link has been sent to your primary email address (" + recipientEmail + ").",
                "restore",
                null
        );
    }

    /**
     * Resolves the preferred email address used for account lifecycle messages.
     * @param userAccount account whose contact address is required
     * @return canonical recipient email address
     */
    private String getCanonicalRecipientEmail(UserAccount userAccount) {
        // SSOT: Unified Lifecycle Email Policy
        // 1. If a VDSpace identity exists, send to VDSpace email.
        if (userAccount.getVdspaceEmail() != null && !userAccount.getVdspaceEmail().isBlank()) {
            return userAccount.getVdspaceEmail().trim().toLowerCase();
        }
        
        // 2. Otherwise (Google-only account), send to linked Google email.
        if (userAccount.getGoogleEmail() != null && !userAccount.getGoogleEmail().isBlank()) {
            return userAccount.getGoogleEmail().trim().toLowerCase();
        }

        // Fallback (should not happen with proper state management)
        if (userAccount.getPrimaryEmail() != null && !userAccount.getPrimaryEmail().isBlank()) {
            return userAccount.getPrimaryEmail().trim().toLowerCase();
        }

        throw new IllegalStateException("No valid email address found for account " + userAccount.getId());
    }

    /**
     * Adds local email/password authentication to an account that already has another provider.
     * @param userAccountId account identifier
     * @param request local credential details to bind
     */
    @Transactional
    public void bindLocalProvider(String userAccountId, com.ec.chat_backend.identity.user.presentation.BindLocalRequest request) {
        UserAccount userAccount = userAccountRepository.findById(userAccountId)
                .orElseThrow(() -> new AuthenticationFailedException("User not found"));

        if (userAccount.hasLocalProvider()) {
            throw new IllegalStateException("User already has a local account");
        }

        validatePasswordStrength(request.getPassword());

        // Check if username is taken
        userAccountRepository.findByUsername(request.getUsername()).ifPresent(other -> {
            if (!other.getId().equals(userAccountId)) {
                throw new UserAlreadyExistsException("This username is already taken. Please choose another one.");
            }
        });

        // For local provider, we use the primary email as the provider key
        String email = userAccount.getPrimaryEmail();
        
        Credential credential = passwordHasher.hashPassword(request.getPassword());
        AuthenticationProvider provider = AuthenticationProvider.builder()
                .id(generateId())
                .providerType(ProviderType.LOCAL)
                .providerKey(email)
                .providerData(null)
                .primary(false) // Google might still be primary for emails
                .linkedAt(Instant.now())
                .credential(credential)
                .build();

        userAccount.addAuthenticationProvider(provider);
        userAccount.setUsername(request.getUsername());
        userAccount.setVdspaceEmail(email);
        userAccount.setPrimaryEmail(email); // VDSpace email becomes primary when bound
        
        userAccountRepository.save(userAccount);

        notificationApplicationService.createNotification(
                userAccountId,
                NotificationType.SECURITY_EVENT,
                "VDSpace account created",
                "You have successfully added a VDSpace username and password to your account.",
                "person_add",
                null
        );
    }
}
