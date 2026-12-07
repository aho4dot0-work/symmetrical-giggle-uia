package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
/**
 * Request payload containing the email-verification token.
 */
public class VerifyEmailRequest {

    /** Raw verification token supplied by the recipient of the email. */
    @NotBlank
    private String verificationToken;
}
