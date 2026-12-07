package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoginHistory {
    private String id;
    private String userAccountId;
    private String eventType; // LOGIN, LOGOUT, REFRESH
    private String sessionId;
    private String ip;
    private String deviceInfo;
    private Instant createdAt;
}
