package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
/**
 * Request payload containing the refresh token to rotate.
 */
public class RefreshTokenRequest {

    /** Raw refresh-token value issued during authentication. */
    @NotBlank
    private String refreshToken;
}
