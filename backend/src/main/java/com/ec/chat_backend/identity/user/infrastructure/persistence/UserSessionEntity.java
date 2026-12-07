package com.ec.chat_backend.identity.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_sessions")
@Getter
@Setter
@NoArgsConstructor
public class UserSessionEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    @Column(name = "device_id", length = 255)
    private String deviceId;

    @Column(name = "device_info")
    private String deviceInfo;

    @Column(name = "ip", length = 100)
    private String ip;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

}
