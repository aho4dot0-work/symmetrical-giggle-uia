package com.ec.chat_backend.communication.presence.infrastructure.persistence;

import com.ec.chat_backend.communication.presence.domain.model.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "presence_statuses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PresenceStatusEntity {
    @Id
    private String id;

    @Column(name = "user_id", nullable = false, unique = true, length = 32)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "last_seen_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant lastSeenAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant updatedAt;
}
