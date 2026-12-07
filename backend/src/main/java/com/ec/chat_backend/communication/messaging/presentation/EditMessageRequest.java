package com.ec.chat_backend.communication.messaging.presentation;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload containing replacement text for an existing message.
 */
public class EditMessageRequest {
    /** Replacement message content; blank values are rejected during validation. */
    @NotBlank
    private String content;

    /** Creates an empty request for JSON deserialization. */
    public EditMessageRequest() {}

    /**
     * Creates a request with replacement message content.
     * @param content replacement message text
     */
    public EditMessageRequest(String content) {
        this.content = content;
    }

    /** @return replacement message content */
    public String getContent() { return content; }
    /** @param content replacement message content */
    public void setContent(String content) { this.content = content; }
}
