package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PasswordResetToken {
    private String id;
    private String userAccountId;
    private String tokenHash;
    private String salt;
    private String algorithm;
    private Instant issuedAt;
    private Instant expiresAt;
    private Instant verifiedAt;
    private Instant usedAt;
    private Instant createdAt;
}
