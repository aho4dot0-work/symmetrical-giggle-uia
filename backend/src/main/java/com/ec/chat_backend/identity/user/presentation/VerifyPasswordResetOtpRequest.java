package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
/**
 * Request payload for verifying a one-time code associated with a password-reset request.
 */
public class VerifyPasswordResetOtpRequest {

    /** Password-reset request identifier returned by the request endpoint. */
    @NotBlank
    private String requestId;

    /** One-time code delivered to the account email address. */
    @NotBlank
    private String otp;
}
