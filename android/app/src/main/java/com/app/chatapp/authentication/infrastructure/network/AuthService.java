package com.app.chatapp.authentication.infrastructure.network;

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
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface AuthService {

    @POST("/api/v1/auth/register")
    Call<RegisterResponseDto> register(@Body RegisterRequestDto request);

    @POST("/api/v1/auth/login")
    Call<AuthResponseDto> login(@Body LoginRequestDto request);

    @POST("/api/v1/auth/google")
    Call<AuthResponseDto> loginGoogle(@Body GoogleSignInRequestDto request);

    @POST("/api/v1/auth/register-google")
    Call<AuthResponseDto> registerGoogle(@Body com.app.chatapp.authentication.infrastructure.network.dto.RegisterGoogleRequestDto request);

    @GET("/api/v1/auth/providers")
    Call<com.app.chatapp.authentication.infrastructure.network.dto.ProvidersListResponseDto> getProviders();

    @POST("/api/v1/auth/link/google")
    Call<Void> linkGoogle(@Body com.app.chatapp.authentication.infrastructure.network.dto.LinkProviderRequestDto request);

    @POST("/api/v1/auth/bind/local")
    Call<Void> bindLocal(@Body com.app.chatapp.authentication.infrastructure.network.dto.BindLocalRequestDto request);

    @POST("/api/v1/auth/unlink/google")
    Call<Void> unlinkGoogle();

    @POST("/api/v1/auth/refresh")
    Call<AuthResponseDto> refresh(@Body RefreshTokenRequestDto request);

    @POST("/api/v1/auth/password-reset")
    Call<PasswordResetResponseDto> requestPasswordReset(@Body PasswordResetRequestDto request);

    @POST("/api/v1/auth/verify-reset-otp")
    Call<Void> verifyResetOtp(@Body VerifyResetOtpRequestDto request);

    @POST("/api/v1/auth/verify-email")
    Call<Void> verifyEmail(@Body VerifyEmailRequestDto request);

    @POST("/api/v1/auth/resend-verification")
    Call<Void> resendVerification(@Body ResendVerificationRequestDto request);

    @POST("/api/v1/auth/request-reactivation")
    Call<Void> requestReactivation(@Body ResendVerificationRequestDto request);

    @POST("/api/v1/auth/reset-password")
    Call<Void> resetPassword(@Body ResetPasswordRequestDto request);

    @GET("/api/v1/auth/status")
    Call<com.app.chatapp.authentication.infrastructure.network.dto.VerificationStatusResponseDto> getVerificationStatus(@retrofit2.http.Query("email") String email);

    @GET("/api/v1/users/me")
    Call<UserProfileDto> getMe();

    @GET("/api/v1/users/{userId}")
    Call<UserProfileDto> getUserProfile(@Path("userId") String userId);

    @PUT("/api/v1/users/me")
    Call<UserProfileDto> updateMe(@Body UpdateUserProfileRequestDto request);

    @Multipart
    @POST("/api/v1/users/me/avatar")
    Call<UserProfileDto> uploadAvatar(@Part MultipartBody.Part file);

    @POST("/api/v1/auth/deactivate")
    Call<Void> deactivateAccount();

    @POST("/api/v1/auth/schedule-deletion")
    Call<Void> scheduleAccountDeletion();

    @POST("/api/v1/auth/cancel-deletion")
    Call<Void> cancelAccountDeletion();

    @POST("/api/v1/auth/delete")
    Call<Void> permanentlyDeleteAccount();
}
