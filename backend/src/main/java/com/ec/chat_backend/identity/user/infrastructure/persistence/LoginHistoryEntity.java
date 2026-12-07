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
 * JPA entity mapped to the {@code login_history} table.
 */
@Entity
@Table(name = "login_history")
@Getter
@Setter
@NoArgsConstructor
public class LoginHistoryEntity {

    /** Primary key of the authentication-event row. */
    @Id
    @Column(length = 32)
    private String id;

    /** Identifier of the account associated with the event. */
    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    /** Authentication event category, such as login, logout, or refresh. */
    @Column(name = "event_type", length = 32, nullable = false)
    private String eventType;

    /** Session identifier associated with the event, when available. */
    @Column(name = "session_id", length = 32)
    private String sessionId;

    /** Client IP address recorded for the event. */
    @Column(name = "ip", length = 100)
    private String ip;

    /** Optional client or device description. */
    @Column(name = "device_info")
    private String deviceInfo;

    /** Time at which the event was recorded. */
    @Column(name = "created_at")
    private Instant createdAt;
}
