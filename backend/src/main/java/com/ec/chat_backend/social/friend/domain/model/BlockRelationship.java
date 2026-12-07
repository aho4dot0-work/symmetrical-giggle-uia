package com.ec.chat_backend.social.friend.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class BlockRelationship {
    private String id;
    private String blockerId;
    private String blockedId;
    private String reason;
    private Instant createdAt;
}
