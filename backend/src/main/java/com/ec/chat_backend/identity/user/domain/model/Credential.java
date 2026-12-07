package com.ec.chat_backend.identity.user.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Credential {
    private String passwordHash;
    private String salt;
    private String algorithm;
}
