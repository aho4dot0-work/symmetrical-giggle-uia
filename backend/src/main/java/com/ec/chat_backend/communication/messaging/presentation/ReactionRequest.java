package com.ec.chat_backend.communication.messaging.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request payload containing the reaction token or emoji to apply to a message.
 */
@Data
public class ReactionRequest {
    /** Reaction value; blank values are rejected during request validation. */
    @NotBlank
    private String reaction;
}
