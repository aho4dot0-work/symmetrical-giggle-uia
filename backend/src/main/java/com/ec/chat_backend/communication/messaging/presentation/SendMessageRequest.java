package com.ec.chat_backend.communication.messaging.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    private String content;

    @NotBlank
    private String clientMessageId;

    private String replyToId;

    @jakarta.validation.Valid
    private List<AttachmentRequest> attachments;
}
