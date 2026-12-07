package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class RefreshToken {
    private String id;
    private String sessionId;
    private String refreshTokenHash;
    private String salt;
    private String algorithm;
    private Instant expiresAt;
    private Instant createdAt;
    private String rotatedFromId;
}
