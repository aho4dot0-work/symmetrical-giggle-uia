package com.ec.chat_backend.communication.messaging.presentation;

import jakarta.validation.constraints.NotBlank;

public class EditMessageRequest {
    @NotBlank
    private String content;

    public EditMessageRequest() {}

    public EditMessageRequest(String content) {
        this.content = content;
    }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
