package com.app.chatapp.authentication.infrastructure.repository;

import com.app.chatapp.authentication.domain.exception.ApiException;
import com.app.chatapp.authentication.domain.exception.AuthenticationException;
import com.app.chatapp.authentication.domain.exception.NetworkException;
import com.app.chatapp.authentication.domain.exception.ValidationException;
import com.app.chatapp.authentication.domain.model.AuthTokens;
import com.app.chatapp.authentication.domain.model.AuthUser;
import com.app.chatapp.authentication.domain.model.RegisterResult;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.authentication.infrastructure.network.AuthService;
import com.app.chatapp.authentication.infrastructure.network.dto.ApiErrorResponseDto;
import com.app.chatapp.authentication.infrastructure.network.dto.AuthResponseDto;
import com.app.chatapp.authentication.infrastructure.network.dto.GoogleSignInRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.LoginRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.PasswordResetRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.PasswordResetResponseDto;
import com.app.chatapp.authentication.infrastructure.network.dto.RefreshTokenRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.RegisterRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.RegisterResponseDto;
import com.app.chatapp.authentication.infrastructure.network.dto.VerifyEmailRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.VerifyResetOtpRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.ResendVerificationRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.ResetPasswordRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.UpdateUserProfileRequestDto;
import com.app.chatapp.authentication.infrastructure.network.dto.UserProfileDto;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.authentication.infrastructure.persistence.AuthUserDao;
import com.app.chatapp.authentication.infrastructure.persistence.AuthUserEntity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import com.google.gson.Gson;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;

public class AuthRepositoryImpl implements AuthRepository {
    private final AuthService authService;
    private final AuthPreferences authPreferences;
    private final AuthUserDao authUserDao;
    private final Gson gson;
    private final List<ProfileChangeListener> profileChangeListeners = new ArrayList<>();

    public AuthRepositoryImpl(AuthService authService, AuthPreferences authPreferences, AuthUserDao authUserDao) {
        this.authService = authService;
        this.authPreferences = authPreferences;
        this.authUserDao = authUserDao;
        this.gson = new Gson();
    }

    @Override
    public RegisterResult registerLocal(String email, String password, String displayName) throws ApiException, NetworkException {
        Call<RegisterResponseDto> call = authService.register(new RegisterRequestDto(email, password, displayName));
        retrofit2.Response<RegisterResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        RegisterResponseDto body = response.body();
        return new RegisterResult(body.getUserAccountId(), body.getPrimaryEmail());
    }

    @Override
    public AuthTokens loginLocal(String email, String password, String deviceId, String deviceInfo, String ip) throws ApiException, NetworkException {
        Call<AuthResponseDto> call = authService.login(new LoginRequestDto(email, password, deviceId, deviceInfo, ip));
        retrofit2.Response<AuthResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        AuthResponseDto body = response.body();
        AuthTokens tokens = toAuthTokens(body);
        authPreferences.storeAuthTokens(tokens);
        authPreferences.setScheduledDeletionAt(body.getScheduledDeletionAt());
        authUserDao.insert(new AuthUserEntity(tokens.getUserAccountId(), body.getPrimaryEmail(), body.getVdspaceEmail(), body.getGoogleEmail(), body.getDisplayName(), tokens.getSessionId(), System.currentTimeMillis()));
        return tokens;
    }

    @Override
    public com.app.chatapp.authentication.domain.model.GoogleSignInResult loginGoogle(String firebaseIdToken, String deviceId, String deviceInfo, String ip) throws ApiException, NetworkException {
        GoogleSignInRequestDto requestDto = new GoogleSignInRequestDto(firebaseIdToken, deviceId, deviceInfo, ip);
        Call<AuthResponseDto> call = authService.loginGoogle(requestDto);
        retrofit2.Response<AuthResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        AuthResponseDto body = response.body();
        if (body.isOnboardingRequired()) {
            return new com.app.chatapp.authentication.domain.model.GoogleSignInResult(null, true, body.getPrimaryEmail(), body.getDisplayName());
        }
        AuthTokens tokens = toAuthTokens(body);
        authPreferences.storeAuthTokens(tokens);
        authPreferences.setScheduledDeletionAt(body.getScheduledDeletionAt());
        authUserDao.insert(new AuthUserEntity(tokens.getUserAccountId(), body.getPrimaryEmail(), body.getVdspaceEmail(), body.getGoogleEmail(), body.getDisplayName(), tokens.getSessionId(), System.currentTimeMillis()));
        return new com.app.chatapp.authentication.domain.model.GoogleSignInResult(tokens, false, body.getPrimaryEmail(), body.getDisplayName());
    }

    @Override
    public AuthTokens registerGoogle(String firebaseIdToken, String displayName, String username, String deviceId, String deviceInfo, String ip) throws ApiException, NetworkException {
        Call<AuthResponseDto> call = authService.registerGoogle(new com.app.chatapp.authentication.infrastructure.network.dto.RegisterGoogleRequestDto(firebaseIdToken, displayName, username, deviceId, deviceInfo, ip));
        retrofit2.Response<AuthResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        AuthResponseDto body = response.body();
        AuthTokens tokens = toAuthTokens(body);
        authPreferences.storeAuthTokens(tokens);
        authPreferences.setScheduledDeletionAt(body.getScheduledDeletionAt());
        authUserDao.insert(new AuthUserEntity(tokens.getUserAccountId(), body.getPrimaryEmail(), body.getVdspaceEmail(), body.getGoogleEmail(), body.getDisplayName(), tokens.getSessionId(), System.currentTimeMillis()));
        return tokens;
    }

    @Override
    public List<com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto> getProviders() throws ApiException, NetworkException {
        Call<com.app.chatapp.authentication.infrastructure.network.dto.ProvidersListResponseDto> call = authService.getProviders();
        retrofit2.Response<com.app.chatapp.authentication.infrastructure.network.dto.ProvidersListResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        return response.body().getProviders();
    }

    @Override
    public void linkGoogle(String firebaseIdToken) throws ApiException, NetworkException {
        Call<Void> call = authService.linkGoogle(new com.app.chatapp.authentication.infrastructure.network.dto.LinkProviderRequestDto(firebaseIdToken));
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public void unlinkGoogle() throws ApiException, NetworkException {
        Call<Void> call = authService.unlinkGoogle();
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public void bindLocal(String username, String password) throws ApiException, NetworkException {
        Call<Void> call = authService.bindLocal(new com.app.chatapp.authentication.infrastructure.network.dto.BindLocalRequestDto(username, password));
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public String requestPasswordReset(String email) throws ApiException, NetworkException {
        Call<PasswordResetResponseDto> call = authService.requestPasswordReset(new PasswordResetRequestDto(email));
        retrofit2.Response<PasswordResetResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        return response.body().getRequestId();
    }

    @Override
    public void verifyResetOtp(String requestId, String otp) throws ApiException, NetworkException {
        Call<Void> call = authService.verifyResetOtp(new VerifyResetOtpRequestDto(requestId, otp));
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public void verifyEmail(String verificationToken) throws ApiException, NetworkException {
        Call<Void> call = authService.verifyEmail(new VerifyEmailRequestDto(verificationToken));
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public void resendVerification(String email) throws ApiException, NetworkException {
        Call<Void> call = authService.resendVerification(new ResendVerificationRequestDto(email));
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public void resetPassword(String resetToken, String newPassword) throws ApiException, NetworkException {
        Call<Void> call = authService.resetPassword(new ResetPasswordRequestDto(resetToken, newPassword));
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public boolean isEmailVerified(String email) throws ApiException, NetworkException {
        Call<com.app.chatapp.authentication.infrastructure.network.dto.VerificationStatusResponseDto> call = authService.getVerificationStatus(email);
        retrofit2.Response<com.app.chatapp.authentication.infrastructure.network.dto.VerificationStatusResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        return response.body().isVerified();
    }

    @Override
    public boolean isAccountActive(String email) throws ApiException, NetworkException {
        Call<com.app.chatapp.authentication.infrastructure.network.dto.VerificationStatusResponseDto> call = authService.getVerificationStatus(email);
        retrofit2.Response<com.app.chatapp.authentication.infrastructure.network.dto.VerificationStatusResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        String status = response.body().getStatus();
        return "ACTIVE".equals(status);
    }

    @Override
    public void requestReactivation(String email) throws ApiException, NetworkException {
        Call<Void> call = authService.requestReactivation(new ResendVerificationRequestDto(email));
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public AuthTokens refreshAccessToken() throws ApiException, NetworkException {
        String refreshToken = authPreferences.getRefreshToken();
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new AuthenticationException("No refresh token available", 401, "NO_REFRESH_TOKEN");
        }
        Call<AuthResponseDto> call = authService.refresh(new RefreshTokenRequestDto(refreshToken));
        retrofit2.Response<AuthResponseDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        AuthResponseDto body = response.body();
        AuthTokens tokens = toAuthTokens(body);
        authPreferences.storeAuthTokens(tokens);
        authPreferences.setScheduledDeletionAt(body.getScheduledDeletionAt());
        return tokens;
    }

    @Override
    public UserProfile getMe() throws ApiException, NetworkException {
        Call<UserProfileDto> call = authService.getMe();
        retrofit2.Response<UserProfileDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        UserProfileDto body = response.body();
        UserProfile profile = toUserProfile(body);
        
        // Update local cache
        authPreferences.setScheduledDeletionAt(profile.getScheduledDeletionAt());
        AuthTokens tokens = authPreferences.getAuthTokens();
        if (tokens != null) {
            authUserDao.insert(new AuthUserEntity(profile.getUserId(), profile.getEmail(), profile.getVdspaceEmail(), profile.getGoogleEmail(), profile.getDisplayName(), tokens.getSessionId(), System.currentTimeMillis()));
        }
        
        return profile;
    }

    @Override
    public UserProfile getUserProfile(String userId) throws ApiException, NetworkException {
        Call<UserProfileDto> call = authService.getUserProfile(userId);
        retrofit2.Response<UserProfileDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        return toUserProfile(response.body());
    }

    @Override
    public UserProfile updateProfile(String displayName, String username, String professionalStatus, String bio, String phoneNumber, String location, String avatarUrl, Boolean publicProfile) throws ApiException, NetworkException {
        UpdateUserProfileRequestDto request = new UpdateUserProfileRequestDto();
        request.displayName = displayName;
        request.username = username;
        request.professionalStatus = professionalStatus;
        request.bio = bio;
        request.phoneNumber = phoneNumber;
        request.location = location;
        request.avatarUrl = avatarUrl;
        request.publicProfile = publicProfile;

        Call<UserProfileDto> call = authService.updateMe(request);
        retrofit2.Response<UserProfileDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        UserProfile profile = toUserProfile(response.body());
        notifyProfileChanged(profile);
        return profile;
    }

    @Override
    public UserProfile uploadAvatar(File file) throws ApiException, NetworkException {
        RequestBody requestFile = RequestBody.create(file, MediaType.parse("image/*"));
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        Call<UserProfileDto> call = authService.uploadAvatar(body);
        retrofit2.Response<UserProfileDto> response = executeCall(call);
        if (!response.isSuccessful() || response.body() == null) {
            throw buildApiException(response);
        }
        UserProfile profile = toUserProfile(response.body());
        notifyProfileChanged(profile);
        return profile;
    }

    @Override
    public void deactivateAccount() throws ApiException, NetworkException {
        Call<Void> call = authService.deactivateAccount();
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
        clearSession();
    }

    @Override
    public void scheduleAccountDeletion() throws ApiException, NetworkException {
        Call<Void> call = authService.scheduleAccountDeletion();
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
    }

    @Override
    public void cancelAccountDeletion() throws ApiException, NetworkException {
        Call<Void> call = authService.cancelAccountDeletion();
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
        authPreferences.setScheduledDeletionAt(null);
    }

    @Override
    public void permanentlyDeleteAccount() throws ApiException, NetworkException {
        Call<Void> call = authService.permanentlyDeleteAccount();
        retrofit2.Response<Void> response = executeCall(call);
        if (!response.isSuccessful()) {
            throw buildApiException(response);
        }
        clearSession();
    }

    public LiveData<UserProfile> getMeLive() {
        return Transformations.map(authUserDao.getLastUserLive(), entity -> {
            if (entity == null) return null;
            return new UserProfile(
                    entity.getUserId(),
                    entity.getEmail(),
                    entity.getVdspaceEmail(),
                    entity.getGoogleEmail(),
                    null, // username not in entity
                    entity.getDisplayName(),
                    null, // professionalStatus not in entity
                    null, // bio not in entity
                    null, // phoneNumber not in entity
                    null, // location not in entity
                    null, // avatarUrl not in entity
                    false, // emailVerified not in entity
                    true, // publicProfile not in entity
                    0, // projectsCount not in entity
                    0, // connectionsCount not in entity
                    null, // status not in entity
                    null, // scheduledDeletionAt not in entity
                    null // createdAt not in entity
            );
        });
    }

    private UserProfile toUserProfile(UserProfileDto dto) {
        return new UserProfile(
                dto.userId,
                dto.email,
                dto.vdspaceEmail,
                dto.googleEmail,
                dto.username,
                dto.displayName,
                dto.professionalStatus,
                dto.bio,
                dto.phoneNumber,
                dto.location,
                dto.avatarUrl,
                dto.emailVerified,
                dto.publicProfile,
                dto.projectsCount,
                dto.connectionsCount,
                dto.status,
                dto.scheduledDeletionAt,
                dto.createdAt
        );
    }

    @Override
    public void addProfileChangeListener(ProfileChangeListener listener) {
        if (listener != null && !profileChangeListeners.contains(listener)) {
            profileChangeListeners.add(listener);
        }
    }

    @Override
    public void removeProfileChangeListener(ProfileChangeListener listener) {
        profileChangeListeners.remove(listener);
    }

    private void notifyProfileChanged(UserProfile profile) {
        for (ProfileChangeListener listener : new ArrayList<>(profileChangeListeners)) {
            listener.onProfileChanged(profile);
        }
    }

    @Override
    public AuthUser getCachedUser() {
        AuthUserEntity entity = authUserDao.getLastUser();
        if (entity == null) {
            return null;
        }
        return new AuthUser(entity.getUserId(), entity.getEmail(), entity.getVdspaceEmail(), entity.getGoogleEmail(), entity.getDisplayName(), entity.getSessionId(), entity.getCachedAtMillis());
    }

    @Override
    public String getCurrentUserId() {
        AuthTokens tokens = authPreferences.getAuthTokens();
        return tokens != null ? tokens.getUserAccountId() : "";
    }

    @Override
    public void clearSession() {
        authPreferences.clearAuthTokens();
        authUserDao.clearAll();
    }

    @Override
    public void setOnboardingCompleted(boolean completed) {
        authPreferences.setOnboardingCompleted(completed);
    }

    @Override
    public boolean isOnboardingCompleted() {
        return authPreferences.isOnboardingCompleted();
    }

    @Override
    public void setThemeMode(int mode) {
        authPreferences.setThemeMode(mode);
    }

    @Override
    public int getThemeMode() {
        return authPreferences.getThemeMode();
    }

    private <T> retrofit2.Response<T> executeCall(Call<T> call) throws NetworkException {
        try {
            return call.execute();
        } catch (IOException e) {
            throw new NetworkException("Network connection failed", e);
        }
    }

    private AuthTokens toAuthTokens(AuthResponseDto response) {
        long expiresAt = System.currentTimeMillis();
        if (response.getExpiresIn() != null) {
            expiresAt = System.currentTimeMillis() + response.getExpiresIn() * 1000L;
        }
        return new AuthTokens(
                response.getUserAccountId(),
                response.getSessionId(),
                response.getAccessToken(),
                response.getRefreshToken(),
                expiresAt
        );
    }

    private ApiException buildApiException(retrofit2.Response<?> response) {
        String message = "Unexpected API error";
        String errorCode = null;
        Map<String, String> details = Collections.emptyMap();

        if (response != null && response.errorBody() != null) {
            try {
                String errorBody = response.errorBody().string();
                if (errorBody != null && !errorBody.isEmpty()) {
                    ApiErrorResponseDto errorResponse = gson.fromJson(errorBody, ApiErrorResponseDto.class);
                    if (errorResponse != null) {
                        message = errorResponse.getMessage() != null ? errorResponse.getMessage() : message;
                        errorCode = errorResponse.getCode();
                        details = errorResponse.getDetails() != null ? errorResponse.getDetails() : details;
                    }
                }
            } catch (IOException ignored) {
                // preserve fallback values
            }
        }

        int statusCode = response != null ? response.code() : 500;
        if (statusCode == 401 || statusCode == 403) {
            if ("Unexpected API error".equals(message)) {
                message = (statusCode == 401) ? "Session expired or unauthorized" : "Access denied";
            }
            return new AuthenticationException(message, statusCode, errorCode, details);
        }
        if (statusCode == 400 && details != null && !details.isEmpty()) {
            return new ValidationException(message, statusCode, errorCode, details);
        }
        return new ApiException(message, statusCode, errorCode, details);
    }
}
