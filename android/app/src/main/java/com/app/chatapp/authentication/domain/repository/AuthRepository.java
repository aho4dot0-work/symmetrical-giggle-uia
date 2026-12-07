package com.app.chatapp.authentication.domain.repository;

import com.app.chatapp.authentication.domain.exception.ApiException;
import com.app.chatapp.authentication.domain.exception.NetworkException;
import com.app.chatapp.authentication.domain.model.AuthTokens;
import com.app.chatapp.authentication.domain.model.AuthUser;
import com.app.chatapp.authentication.domain.model.RegisterResult;
import com.app.chatapp.authentication.domain.model.UserProfile;
import java.io.File;

public interface AuthRepository {
    RegisterResult registerLocal(String email, String password, String displayName)
            throws ApiException, NetworkException;

    AuthTokens loginLocal(String email, String password, String deviceId, String deviceInfo, String ip)
            throws ApiException, NetworkException;

    com.app.chatapp.authentication.domain.model.GoogleSignInResult loginGoogle(String firebaseIdToken, String deviceId, String deviceInfo, String ip)
            throws ApiException, NetworkException;

    AuthTokens registerGoogle(String firebaseIdToken, String displayName, String username, String deviceId, String deviceInfo, String ip)
            throws ApiException, NetworkException;

    java.util.List<com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto> getProviders() throws ApiException, NetworkException;

    void linkGoogle(String firebaseIdToken) throws ApiException, NetworkException;

    void unlinkGoogle() throws ApiException, NetworkException;

    void bindLocal(String username, String password) throws ApiException, NetworkException;

    String requestPasswordReset(String email) throws ApiException, NetworkException;

    void verifyResetOtp(String requestId, String otp) throws ApiException, NetworkException;

    void verifyEmail(String verificationToken) throws ApiException, NetworkException;

    void resendVerification(String email) throws ApiException, NetworkException;

    void resetPassword(String resetToken, String newPassword) throws ApiException, NetworkException;

    boolean isEmailVerified(String email) throws ApiException, NetworkException;

    boolean isAccountActive(String email) throws ApiException, NetworkException;

    void requestReactivation(String email) throws ApiException, NetworkException;

    AuthTokens refreshAccessToken() throws ApiException, NetworkException;

    UserProfile getMe() throws ApiException, NetworkException;

    UserProfile getUserProfile(String userId) throws ApiException, NetworkException;

    UserProfile updateProfile(String displayName, String username, String professionalStatus, String bio, String phoneNumber, String location, String avatarUrl, Boolean publicProfile)
            throws ApiException, NetworkException;

    UserProfile uploadAvatar(File file) throws ApiException, NetworkException;

    void deactivateAccount() throws ApiException, NetworkException;

    void scheduleAccountDeletion() throws ApiException, NetworkException;

    void cancelAccountDeletion() throws ApiException, NetworkException;

    void permanentlyDeleteAccount() throws ApiException, NetworkException;

    interface ProfileChangeListener {
        void onProfileChanged(UserProfile profile);
    }

    void addProfileChangeListener(ProfileChangeListener listener);

    void removeProfileChangeListener(ProfileChangeListener listener);

    AuthUser getCachedUser();

    String getCurrentUserId();

    void clearSession();

    void setOnboardingCompleted(boolean completed);

    boolean isOnboardingCompleted();

    void setThemeMode(int mode);

    int getThemeMode();
}
