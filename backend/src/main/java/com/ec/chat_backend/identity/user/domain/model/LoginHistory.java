package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain record describing an authentication event associated with a user account.
 */
@Getter
@Setter
@Builder
public class LoginHistory {
    /** Unique identifier of the login-history event. */
    private String id;
    /** Identifier of the account associated with the event. */
    private String userAccountId;
    /** Event category, such as login, logout, or token refresh. */
    private String eventType;
    private String eventType; // LOGIN, LOGOUT, REFRESH
    /** Session identifier associated with the event, when available. */
    private String sessionId;
    /** Client IP address recorded for the event. */
    private String ip;
    /** Optional client or device description. */
    private String deviceInfo;
    /** Time at which the event was recorded. */
    private Instant createdAt;
}
