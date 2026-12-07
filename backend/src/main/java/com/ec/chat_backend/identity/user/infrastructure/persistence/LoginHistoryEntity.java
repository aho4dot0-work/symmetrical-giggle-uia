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
@Table(name = "login_history")
@Getter
@Setter
@NoArgsConstructor
public class LoginHistoryEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    @Column(name = "event_type", length = 32, nullable = false)
    private String eventType;

    @Column(name = "session_id", length = 32)
    private String sessionId;

    @Column(name = "ip", length = 100)
    private String ip;

    @Column(name = "device_info")
    private String deviceInfo;

    @Column(name = "created_at")
    private Instant createdAt;
}
