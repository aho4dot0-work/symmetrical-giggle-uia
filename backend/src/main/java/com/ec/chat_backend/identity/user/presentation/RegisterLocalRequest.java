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
 * HTTP request payload for registering a local email/password account.
 */
public class RegisterLocalRequest {

    /** Valid email address used as the new account's primary email. */
    @Email
    @NotBlank
    private String email;

    /** Plaintext password to be hashed before persistence. */
    @NotBlank
    private String password;

    private String displayName;
}
