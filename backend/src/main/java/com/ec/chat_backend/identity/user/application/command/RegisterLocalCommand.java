package com.ec.chat_backend.identity.user.application.command;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterLocalCommand {
    private final String email;
    private final String password;
    private final String displayName;
}
