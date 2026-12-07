package com.ec.chat_backend.communication.messaging.presentation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * API representation of a reaction associated with a message.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReactionDto {
    /** Identifier of the account that added the reaction. */
    private String userId;
    /** Reaction token or emoji value. */
    private String reaction;
    /** Time at which the reaction was recorded. */
    private Instant createdAt;
}
