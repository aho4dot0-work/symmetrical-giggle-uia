package com.ec.chat_backend.social.friend.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
/**
 * Domain record for a directional mute created by one account against another.
 * A null expiry means the mute has no scheduled end time.
 */
@Builder
public class MuteRelationship {
    /** Stable identifier of the mute relationship. */
    private String id;
    /** Account identifier of the participant who created the mute. */
    private String muterId;
    /** Account identifier of the participant being muted. */
    private String mutedId;
    /** Optional reason supplied when the mute was created. */
    private String reason;
    /** Optional expiry instant; {@code null} represents a mute without scheduled expiry. */
    private Instant mutedUntil;
    /** Instant at which the mute relationship was created. */
    private Instant createdAt;
}
