package com.ec.chat_backend.identity.user.application.command;

import lombok.Builder;
import lombok.Getter;

/**
 * Application command containing the details required to register a local account.
 */
@Getter
@Builder
public class RegisterLocalCommand {
    /** Primary email address for the new account. */
    private final String email;
    /** Plaintext password to hash before persistence. */
    private final String password;
    /** Initial user-facing display name. */
    private final String displayName;
}
