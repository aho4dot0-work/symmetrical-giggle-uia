package com.ec.chat_backend.communication.messaging.presentation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    private String id;
    private String conversationId;
    private String senderId;
    private String content;
    private String clientMessageId;
    private String status;
    private Instant createdAt;
    private Instant editedAt;
    private String editedBy;
    private Instant deletedAt;
    private String deletedBy;
    private String replyToId;
    private MessageDto replyTo;
    private List<AttachmentDto> attachments;
    private List<ReactionDto> reactions;
}
