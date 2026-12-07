package com.ec.chat_backend.identity.user.presentation;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * API representation of an account session and its device/activity metadata.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SessionDto {
    /** Session identifier. */
    private String id;
    /** Client-provided device identifier. */
    private String deviceId;
    /** Optional client and device description. */
    private String deviceInfo;
    /** IP address recorded when the session was created. */
    private String ip;
    /** Session creation timestamp. */
    private Instant createdAt;
    /** Most recent activity timestamp recorded for the session. */
    private Instant lastSeenAt;
    /** Session revocation timestamp, or null while active. */
    private Instant revokedAt;
}
