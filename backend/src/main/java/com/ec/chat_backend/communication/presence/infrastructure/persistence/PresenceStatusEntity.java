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

/**
 * JPA entity mapped to the {@code presence_statuses} table.
 */
@Entity
@Table(name = "presence_statuses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PresenceStatusEntity {
    /** Primary key of the presence record. */
    @Id
    private String id;

    /** Unique account identifier associated with this presence record. */
    @Column(name = "user_id", nullable = false, unique = true, length = 32)
    private String userId;

    /** Current presence state persisted by its enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    /** Timestamp of the most recent observed activity. */
    @Column(name = "last_seen_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant lastSeenAt;

    /** Timestamp of the most recent presence-state update. */
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant updatedAt;
}
