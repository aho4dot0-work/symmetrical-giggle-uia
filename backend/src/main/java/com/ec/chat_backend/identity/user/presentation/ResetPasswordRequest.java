package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
/**
 * Request payload for setting a new password after OTP verification.
 */
public class ResetPasswordRequest {

    /** Verified password-reset request identifier. */
    @NotBlank
    private String resetToken;

    /** New plaintext password, hashed before it is persisted. */
    @NotBlank
    private String newPassword;
}
