package com.ec.chat_backend.communication.messaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

/**
 * Domain value representing one user's reaction to a message.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageReaction {
    /** Identifier of the account that added the reaction. */
    private String userId;
    /** Reaction token or emoji value. */
    private String reaction;
    /** Time at which the reaction was created. */
    private Instant createdAt;
}
