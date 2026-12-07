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
@Table(name = "block_relationships")
@Getter
@Setter
@NoArgsConstructor
public class BlockRelationshipEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "blocker_id", length = 32, nullable = false)
    private String blockerId;

    @Column(name = "blocked_id", length = 32, nullable = false)
    private String blockedId;

    @Column(name = "reason")
    private String reason;

    @Column(name = "created_at")
    private Instant createdAt;
}
