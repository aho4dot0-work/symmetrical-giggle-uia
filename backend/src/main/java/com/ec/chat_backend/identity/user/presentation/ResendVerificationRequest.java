package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
/**
 * Request payload identifying the account email for a verification-message resend.
 */
public class ResendVerificationRequest {

    /** Valid account email address to which a new verification message is sent. */
    @Email
    @NotBlank
    private String email;
}
