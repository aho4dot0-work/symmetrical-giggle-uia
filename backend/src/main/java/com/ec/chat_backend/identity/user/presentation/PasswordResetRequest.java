package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Request payload that starts the password-reset OTP workflow for an account email.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetRequest {

    /** Account email address receiving the password-reset OTP. */
    @Email
    @NotBlank
    private String email;
}
