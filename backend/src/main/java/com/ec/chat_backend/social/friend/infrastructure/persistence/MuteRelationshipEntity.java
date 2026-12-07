package com.ec.chat_backend.social.friend.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mute_relationships")
@Getter
@Setter
@NoArgsConstructor
public class MuteRelationshipEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "muter_id", length = 32, nullable = false)
    private String muterId;

    @Column(name = "muted_id", length = 32, nullable = false)
    private String mutedId;

    @Column(name = "reason")
    private String reason;

    @Column(name = "muted_until")
    private Instant mutedUntil;

    @Column(name = "created_at")
    private Instant createdAt;
}
