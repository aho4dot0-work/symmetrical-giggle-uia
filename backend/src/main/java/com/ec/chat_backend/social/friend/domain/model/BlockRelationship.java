package com.ec.chat_backend.social.friend.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
/**
 * Domain record for a directional block created by one account against another.
 * The relationship is owned by the blocker and is identified independently from its participants.
 */
public class BlockRelationship {
    /** Stable identifier of the block relationship. */
    private String id;
    /** Account identifier of the participant who created the block. */
    private String blockerId;
    /** Account identifier of the participant being blocked. */
    private String blockedId;
    /** Optional reason supplied when the block was created. */
    private String reason;
    /** Instant at which the block relationship was created. */
    private Instant createdAt;
}
