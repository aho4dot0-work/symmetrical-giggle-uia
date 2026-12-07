package com.app.chatapp.authentication.infrastructure.network;

import com.app.chatapp.authentication.domain.model.AuthTokens;
import com.app.chatapp.authentication.infrastructure.network.dto.AuthResponseDto;
import com.app.chatapp.authentication.infrastructure.network.dto.RefreshTokenRequestDto;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import java.io.IOException;
import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Route;
import retrofit2.Call;

public class TokenRefreshAuthenticator implements Authenticator {
    private final AuthPreferences authPreferences;
    private final AuthService authService;

    public TokenRefreshAuthenticator(AuthPreferences authPreferences, AuthService authService) {
        this.authPreferences = authPreferences;
        this.authService = authService;
    }

    @Override
    public Request authenticate(Route route, okhttp3.Response response) throws IOException {
        if (responseCount(response) >= 2) {
            return null;
        }

        String refreshToken = authPreferences.getRefreshToken();
        if (refreshToken == null || refreshToken.isEmpty()) {
            return null;
        }

        Call<AuthResponseDto> refreshCall = authService.refresh(new RefreshTokenRequestDto(refreshToken));
        retrofit2.Response<AuthResponseDto> refreshResponse;
        try {
            refreshResponse = refreshCall.execute();
        } catch (IOException e) {
            authPreferences.clearAuthTokens();
            return null;
        }

        if (!refreshResponse.isSuccessful() || refreshResponse.body() == null) {
            authPreferences.clearAuthTokens();
            return null;
        }

        AuthResponseDto body = refreshResponse.body();
        AuthTokens tokens = new AuthTokens(
                body.getUserAccountId(),
                body.getSessionId(),
                body.getAccessToken(),
                body.getRefreshToken(),
                computeExpiresAtMillis(body)
        );

        authPreferences.storeAuthTokens(tokens);

        return response.request().newBuilder()
                .header("Authorization", "Bearer " + tokens.getAccessToken())
                .build();
    }

    private int responseCount(okhttp3.Response response) {
        int count = 1;
        while ((response = response.priorResponse()) != null) {
            count++;
        }
        return count;
    }

    private long computeExpiresAtMillis(AuthResponseDto response) {
        if (response.getExpiresIn() != null) {
            return System.currentTimeMillis() + response.getExpiresIn() * 1000L;
        }
        return System.currentTimeMillis();
    }
}
