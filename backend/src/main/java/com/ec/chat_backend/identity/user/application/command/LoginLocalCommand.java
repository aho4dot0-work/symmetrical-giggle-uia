package com.ec.chat_backend.identity.user.application.command;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginLocalCommand {
    private final String email;
    private final String password;
    private final String deviceId;
    private final String deviceInfo;
    private final String ip;
}
