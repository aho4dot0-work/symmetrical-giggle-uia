package com.ec.chat_backend.social.friend.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MuteRelationship {
    private String id;
    private String muterId;
    private String mutedId;
    private String reason;
    private Instant mutedUntil;
    private Instant createdAt;
}
