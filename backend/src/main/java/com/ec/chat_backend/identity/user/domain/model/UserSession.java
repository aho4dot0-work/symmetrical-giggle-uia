package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain model for an authenticated account session associated with a device.
 */
@Getter
@Setter
@Builder
public class UserSession {
    /** Unique identifier of the session. */
    private String id;
    /** Identifier of the account owning the session. */
    private String userAccountId;
    /** Client-provided device identifier. */
    private String deviceId;
    /** Optional client or device description. */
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
