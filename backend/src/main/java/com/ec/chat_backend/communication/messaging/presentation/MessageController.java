package com.ec.chat_backend.communication.messaging.presentation;

import com.ec.chat_backend.communication.messaging.application.service.MessageApplicationService;
import com.ec.chat_backend.communication.messaging.application.service.MessageDeliveryService;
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

/**
 * Exposes authenticated message sending, history, synchronization, edit, delete,
 * delivery, read, and reaction endpoints for a conversation.
 */
@RestController
@RequestMapping("/api/v1/communication/conversations/{conversationId}/messages")
public class MessageController {

    /** Application service that enforces message use cases and permissions. */
    private final MessageApplicationService messageService;

    /** Application service that manages recipient delivery and read acknowledgements. */
    private final MessageDeliveryService deliveryService;

    /**
     * Creates the controller with its message application service.
     * @param messageService service used to execute message operations
     * @param deliveryService service used to update recipient delivery states
     */
    public MessageController(
            MessageApplicationService messageService,
            MessageDeliveryService deliveryService) {
        this.messageService = messageService;
        this.deliveryService = deliveryService;
    }

    /**
     * Sends a message on behalf of the authenticated account.
     * @param jwt authenticated principal whose subject identifies the sender
     * @param conversationId target conversation identifier
     * @param request message content, idempotency key, reply target, and optional attachments
     * @return created or previously accepted message representation
     */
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

    /**
     * Retrieves a page of conversation messages and marks incoming messages as read for the requester.
     * @param jwt authenticated principal requesting the history
     * @param conversationId conversation identifier
     * @param page zero-based page index
     * @param size maximum number of messages in the page
     * @return page of message DTOs and pagination metadata
     */
    @GetMapping
    public ResponseEntity<MessagePageResponse> getMessages(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        String userId = jwt.getSubject();
        MessagePage pageResult = messageService.getMessages(conversationId, userId, page, size);
        
        // Auto-mark as read for the requester
        for (Message msg : pageResult.getItems()) {
            if (!msg.getSenderId().equals(userId)) {
                deliveryService.markAsRead(conversationId, msg.getId(), userId);
            }
        }

        java.util.List<MessageDto> items = pageResult.getItems().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        MessagePageResponse resp = new MessagePageResponse(items, page, size, pageResult.getTotalElements(), pageResult.isHasMore());
        return ResponseEntity.ok(resp);
    }

    /**
     * Retrieves messages created after the supplied timestamp for incremental synchronization.
     * @param jwt authenticated principal requesting the updates
     * @param conversationId conversation identifier
     * @param after ISO-8601 timestamp used as the lower bound
     * @param afterId optional identifier of the last processed message at that timestamp
     * @return newer message DTOs
     */
    @GetMapping("/sync")
    public ResponseEntity<java.util.List<MessageDto>> syncMessages(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @RequestParam("after") String after,
            @RequestParam(name = "afterId", required = false) String afterId) {
        String userId = jwt.getSubject();
        java.time.Instant afterInstant = java.time.Instant.parse(after);
        java.util.List<Message> messages = afterId == null || afterId.isBlank()
                ? messageService.getMessagesAfter(conversationId, userId, afterInstant)
                : messageService.getMessagesAfter(conversationId, userId, afterInstant, afterId);
        
        // Auto-mark as read for the requester
        for (Message msg : messages) {
            if (!msg.getSenderId().equals(userId)) {
                deliveryService.markAsRead(conversationId, msg.getId(), userId);
            }
        }

        java.util.List<MessageDto> dtos = messages.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Edits a message when the authenticated user is its sender or an active conversation administrator.
     * @param jwt authenticated principal performing the edit
     * @param conversationId conversation identifier in the route
     * @param messageId message identifier
     * @param request replacement message content
     * @return updated message DTO
     */
    @PutMapping("/{messageId}")
        public ResponseEntity<MessageDto> editMessage(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId,
            @Valid @RequestBody EditMessageRequest request) {
        String userId = jwt.getSubject();
        Message message = messageService.editMessage(conversationId, messageId, request.getContent(), userId);
        MessageDto dto = mapToDto(message);
        return ResponseEntity.ok(dto);
    }

    /**
     * Soft-deletes a message when the authenticated user has permission.
     * @param jwt authenticated principal performing the deletion
     * @param conversationId conversation identifier in the route
     * @param messageId message identifier
     * @param reason optional deletion reason
     * @return HTTP 204 when deletion is processed
     */
    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId,
            @RequestParam(name = "reason", required = false) String reason) {
        String userId = jwt.getSubject();
        messageService.deleteMessage(conversationId, messageId, userId, reason);
        return ResponseEntity.noContent().build();
    }

    /**
     * Records delivery acknowledgement for the authenticated recipient.
     * @param jwt authenticated principal acknowledging delivery
     * @param conversationId conversation identifier in the route
     * @param messageId message identifier
     * @return HTTP 200 when the acknowledgement is processed
     */
    @PostMapping("/{messageId}/delivered")
    public ResponseEntity<Void> markAsDelivered(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId) {
        String userId = jwt.getSubject();
        deliveryService.markAsDelivered(conversationId, messageId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Records read acknowledgement for the authenticated recipient.
     * @param jwt authenticated principal acknowledging the message
     * @param conversationId conversation identifier in the route
     * @param messageId message identifier
     * @return HTTP 200 when the acknowledgement is processed
     */
    @PostMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId) {
        String userId = jwt.getSubject();
        deliveryService.markAsRead(conversationId, messageId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Adds or updates the authenticated user's reaction to a message.
     * @param jwt authenticated principal adding the reaction
     * @param conversationId conversation identifier in the route
     * @param messageId message identifier
     * @param request reaction token or emoji value
     * @return HTTP 200 when the reaction is saved
     */
    @PostMapping("/{messageId}/reactions")
    public ResponseEntity<Void> addReaction(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId,
            @Valid @RequestBody ReactionRequest request) {
        String userId = jwt.getSubject();
        messageService.addReaction(conversationId, messageId, userId, request.getReaction());
        return ResponseEntity.ok().build();
    }

    /**
     * Removes the authenticated user's reaction from a message.
     * @param jwt authenticated principal removing the reaction
     * @param conversationId conversation identifier in the route
     * @param messageId message identifier
     * @return HTTP 204 when the reaction is removed
     */
    @DeleteMapping("/{messageId}/reactions")
    public ResponseEntity<Void> removeReaction(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("messageId") String messageId) {
        String userId = jwt.getSubject();
        messageService.removeReaction(conversationId, messageId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Maps a message aggregate to its API representation, including a reply summary when available.
     * @param message message aggregate to map
     * @return message DTO
     */
    private MessageDto mapToDto(Message message) {
        return mapToDto(message, true);
    }

    /**
     * Maps a message aggregate and its nested content to a response DTO.
     * @param message message aggregate to map
     * @param includeReply whether to include a nested reply target
     * @return message DTO with attachments and reactions
     */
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
