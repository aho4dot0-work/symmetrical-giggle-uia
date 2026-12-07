package com.ec.chat_backend.communication.messaging.presentation;

import com.ec.chat_backend.communication.messaging.application.service.MessageApplicationService;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessagePage;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/communication/conversations/{conversationId}/messages")
public class MessageController {

    private final MessageApplicationService messageService;

    public MessageController(MessageApplicationService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
        public ResponseEntity<MessageDto> sendMessage(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @Valid @RequestBody SendMessageRequest request) {
        String userId = jwt.getSubject();
        Message message = messageService.sendMessage(conversationId, userId, request.getContent(), request.getClientMessageId(), request.getReplyToId(), request.getAttachments());
        MessageDto dto = mapToDto(message);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<MessagePageResponse> getMessages(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        String userId = jwt.getSubject();
        MessagePage pageResult = messageService.getMessages(conversationId, page, size);
        
        // Auto-mark as read for the requester
        for (Message msg : pageResult.getItems()) {
            if (!msg.getSenderId().equals(userId)) {
                messageService.markAsRead(msg.getId(), userId);
            }
        }

        java.util.List<MessageDto> items = pageResult.getItems().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        MessagePageResponse resp = new MessagePageResponse(items, page, size, pageResult.getTotalElements(), pageResult.isHasMore());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/sync")
    public ResponseEntity<java.util.List<MessageDto>> syncMessages(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @RequestParam("after") String after) {
        String userId = jwt.getSubject();
        java.time.Instant afterInstant = java.time.Instant.parse(after);
        java.util.List<Message> messages = messageService.getMessagesAfter(conversationId, afterInstant);
        
        // Auto-mark as read for the requester
        for (Message msg : messages) {
            if (!msg.getSenderId().equals(userId)) {
                messageService.markAsRead(msg.getId(), userId);
            }
        }

        java.util.List<MessageDto> dtos = messages.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{messageId}")
        public ResponseEntity<MessageDto> editMessage(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId,
            @Valid @RequestBody EditMessageRequest request) {
        String userId = jwt.getSubject();
        Message message = messageService.editMessage(messageId, request.getContent(), userId);
        MessageDto dto = mapToDto(message);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId,
            @RequestParam(name = "reason", required = false) String reason) {
        String userId = jwt.getSubject();
        messageService.deleteMessage(messageId, userId, reason);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{messageId}/delivered")
    public ResponseEntity<Void> markAsDelivered(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId) {
        String userId = jwt.getSubject();
        messageService.markAsDelivered(messageId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId) {
        String userId = jwt.getSubject();
        messageService.markAsRead(messageId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{messageId}/reactions")
    public ResponseEntity<Void> addReaction(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId,
            @Valid @RequestBody ReactionRequest request) {
        String userId = jwt.getSubject();
        messageService.addReaction(messageId, userId, request.getReaction());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{messageId}/reactions")
    public ResponseEntity<Void> removeReaction(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId) {
        String userId = jwt.getSubject();
        messageService.removeReaction(messageId, userId);
        return ResponseEntity.noContent().build();
    }

    private MessageDto mapToDto(Message message) {
        return mapToDto(message, true);
    }

    private MessageDto mapToDto(Message message, boolean includeReply) {
        String content = message.getContent();
        if (message.isDeleted()) {
            content = "This message was deleted";
        }
        
        java.util.List<AttachmentDto> attachments = null;
        if (message.getAttachments() != null) {
            attachments = message.getAttachments().stream()
                .map(a -> AttachmentDto.builder()
                        .id(a.getId())
                        .type(a.getType().name())
                        .mediaType(a.getMediaType())
                        .url(a.getUrl())
                        .thumbnailUrl(a.getThumbnailUrl())
                        .fileName(a.getFileName())
                        .fileSize(a.getFileSize())
                        .build())
                .collect(Collectors.toList());
        }

        java.util.List<ReactionDto> reactions = null;
        if (message.getReactions() != null) {
            reactions = message.getReactions().stream()
                .map(r -> ReactionDto.builder()
                        .userId(r.getUserId())
                        .reaction(r.getReaction())
                        .createdAt(r.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        }

        MessageDto replyToDto = null;
        if (includeReply && message.getReplyToId() != null) {
            try {
                Message replyTo = messageService.getMessage(message.getReplyToId());
                replyToDto = mapToDto(replyTo, false);
            } catch (Exception e) {
                // Original message might have been permanently deleted or other error
            }
        }

        return MessageDto.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .content(content)
                .clientMessageId(message.getClientMessageId())
                .status(message.getStatus().name())
                .createdAt(message.getCreatedAt())
                .editedAt(message.getEditedAt())
                .editedBy(message.getEditedBy())
                .deletedAt(message.getDeletedAt())
                .deletedBy(message.getDeletedBy())
                .replyToId(message.getReplyToId())
                .replyTo(replyToDto)
                .attachments(attachments)
                .reactions(reactions)
                .build();
    }
}
