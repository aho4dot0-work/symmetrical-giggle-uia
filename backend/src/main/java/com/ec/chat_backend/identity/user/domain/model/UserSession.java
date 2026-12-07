package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserSession {
    private String id;
    private String userAccountId;
    private String deviceId;
    private String deviceInfo;
    private String ip;
    private Instant createdAt;
    private Instant lastSeenAt;
    private Instant revokedAt;
}
