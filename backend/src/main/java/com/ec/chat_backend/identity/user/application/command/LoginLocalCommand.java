package com.ec.chat_backend.identity.user.application.command;

import lombok.Builder;
import lombok.Getter;

/**
 * Application command containing local-login credentials and client-device context.
 */
@Getter
@Builder
public class LoginLocalCommand {
    /** Account email address used for sign-in. */
    private final String email;
    /** Plaintext password supplied for verification; never persisted by the command. */
    private final String password;
    /** Client-provided device identifier for the new session. */
    private final String deviceId;
    /** Optional client and device description. */
    private final String deviceInfo;
    /** Client IP address associated with the login request. */
    private final String ip;
}
