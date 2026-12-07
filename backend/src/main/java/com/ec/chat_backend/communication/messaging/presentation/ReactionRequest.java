package com.ec.chat_backend.communication.messaging.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReactionRequest {
    @NotBlank
    private String reaction;
}
