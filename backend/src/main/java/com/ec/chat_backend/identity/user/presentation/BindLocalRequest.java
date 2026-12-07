package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Request payload for adding local username/password authentication to an existing account.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BindLocalRequest {

    /** Non-blank username to associate with the local provider. */
    @NotBlank
    private String username;

    /** Local password; validation requires at least eight characters. */
    @NotBlank
    @Size(min = 8)
    private String password;
}
