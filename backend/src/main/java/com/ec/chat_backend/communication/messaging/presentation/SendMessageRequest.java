package com.ec.chat_backend.communication.messaging.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Request payload for sending a message with optional reply and attachment metadata.
 *
 * <p>Text content may be omitted when at least one attachment is supplied; the service
 * enforces that a message contains text or an attachment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    /** Optional text content; attachment-only messages are supported. */
    private String content;

    /** Client-generated idempotency key required for message submission. */
    @NotBlank
    private String clientMessageId;

    /** Optional identifier of the message being replied to. */
    private String replyToId;

    /** Optional attachment metadata validated as nested request objects. */
    @jakarta.validation.Valid
    private List<AttachmentRequest> attachments;
}
