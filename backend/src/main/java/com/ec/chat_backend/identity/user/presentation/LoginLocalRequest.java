package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * HTTP request payload for authenticating with local email/password credentials.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LoginLocalRequest {

    /** Account email address used for sign-in. */
    @NotBlank
    private String email;

    /** Plaintext password supplied for credential verification. */
    @NotBlank
    private String password;

    /** Optional client-provided device identifier. */
    private String deviceId;
    /** Optional client and device description. */
    private String deviceInfo;
    /** Client IP address associated with the login request. */
    private String ip;
}
