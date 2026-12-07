package com.ec.chat_backend.identity.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code user_sessions} table.
 */
@Entity
@Table(name = "user_sessions")
@Getter
@Setter
@NoArgsConstructor
public class UserSessionEntity {

    /** Primary key of the session row. */
    @Id
    @Column(length = 32)
    private String id;

    /** Identifier of the account owning the session. */
    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    /** Optional client-provided device identifier. */
    @Column(name = "device_id", length = 255)
    private String deviceId;

    /** Optional client and device description. */
    @Column(name = "device_info")
    private String deviceInfo;

    /** IP address recorded when the session was created. */
    @Column(name = "ip", length = 100)
    private String ip;

    /** Session creation timestamp. */
    @Column(name = "created_at")
    private Instant createdAt;

    /** Most recent activity timestamp recorded for the session. */
    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    /** Session revocation timestamp, or null while active. */
    @Column(name = "revoked_at")
    private Instant revokedAt;

}
