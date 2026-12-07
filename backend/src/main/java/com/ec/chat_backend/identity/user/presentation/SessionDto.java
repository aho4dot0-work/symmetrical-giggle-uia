package com.ec.chat_backend.identity.user.presentation;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SessionDto {
    private String id;
    private String deviceId;
    private String deviceInfo;
    private String ip;
    private Instant createdAt;
    private Instant lastSeenAt;
    private Instant revokedAt;
}
