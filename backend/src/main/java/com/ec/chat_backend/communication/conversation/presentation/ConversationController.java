package com.ec.chat_backend.communication.conversation.presentation;

import com.ec.chat_backend.communication.conversation.application.service.ConversationApplicationService;
import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationPage;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.ec.chat_backend.communication.messaging.presentation.AttachmentDto;
import com.ec.chat_backend.communication.messaging.presentation.MessageDto;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/communication/conversations")
public class ConversationController {

    private static final Logger log = LoggerFactory.getLogger(ConversationController.class);

    private final ConversationApplicationService conversationService;
    private final MessageRepository messageRepository;
    private final MessageDeliveryStatusRepository deliveryStatusRepository;
    private final UserAccountRepository userAccountRepository;
    private final FriendshipRepository friendshipRepository;

    public ConversationController(ConversationApplicationService conversationService,
                                  MessageRepository messageRepository,
                                  MessageDeliveryStatusRepository deliveryStatusRepository,
                                  UserAccountRepository userAccountRepository,
                                  FriendshipRepository friendshipRepository) {
        this.conversationService = conversationService;
        this.messageRepository = messageRepository;
        this.deliveryStatusRepository = deliveryStatusRepository;
        this.userAccountRepository = userAccountRepository;
        this.friendshipRepository = friendshipRepository;
    }

    @PostMapping("/direct")
    public ResponseEntity<ConversationDto> createDirectConversation(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("with") String otherUserId) {
        String userId = jwt.getSubject();
        log.debug("Creating direct conversation: userId={} otherUserId={}", userId, otherUserId);
        Conversation conversation = conversationService.createDirectConversation(userId, otherUserId);
        ConversationDto dto = mapToDto(conversation, userId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/direct/exists")
    public ResponseEntity<ConversationDto> checkDirectConversation(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("with") String otherUserId) {
        String userId = jwt.getSubject();
        java.util.Optional<Conversation> conversation = conversationService.findDirectConversation(userId, otherUserId);
        return conversation.map(c -> ResponseEntity.ok(mapToDto(c, userId)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/group")
    public ResponseEntity<ConversationDto> createGroupConversation(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreateGroupRequest request) {
        String userId = jwt.getSubject();
        Conversation conversation = conversationService.createGroupConversation(
                request.getName(),
                request.getDescription(),
                request.getAvatarUrl(),
                userId,
                request.getMemberIds()
        );
        ConversationDto dto = mapToDto(conversation, userId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<ConversationPageResponse> listConversations(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "type", required = false) String type) {
        String userId = jwt.getSubject();
        ConversationPage pageResult;
        
        if (type != null && !type.isEmpty()) {
            pageResult = conversationService.listConversationsByType(userId, type, page, size);
        } else {
            pageResult = conversationService.listConversations(userId, page, size);
        }

        java.util.List<ConversationDto> items = pageResult.getItems().stream()
                .map(c -> this.mapToDto(c, userId))
                .collect(Collectors.toList());
        ConversationPageResponse resp = new ConversationPageResponse(items, page, size, pageResult.getTotalElements());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationDto> getConversation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId) {
        String userId = jwt.getSubject();
        Conversation conversation = conversationService.getConversation(conversationId);
        ConversationDto dto = mapToDto(conversation, userId);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{conversationId}/members/{userId}")
    public ResponseEntity<Void> addMember(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("userId") String userId) {
        conversationService.addParticipant(conversationId, userId, com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole.MEMBER);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{conversationId}/leave")
    public ResponseEntity<Void> leaveConversation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId) {
        String userId = jwt.getSubject();
        conversationService.leaveConversation(conversationId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/{conversationId}/wallpaper", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ConversationDto> uploadWallpaper(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws java.io.IOException {
        
        String fileName = java.util.UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        java.nio.file.Path uploadPath = java.nio.file.Paths.get("uploads/wallpapers");
        if (!java.nio.file.Files.exists(uploadPath)) {
            java.nio.file.Files.createDirectories(uploadPath);
        }
        
        try (var inputStream = file.getInputStream()) {
            java.nio.file.Files.copy(inputStream, uploadPath.resolve(fileName));
        }

        String wallpaperUrl = "/api/v1/communication/conversations/wallpapers/" + fileName;
        conversationService.updateWallpaper(conversationId, wallpaperUrl);
        
        Conversation conversation = conversationService.getConversation(conversationId);
        return ResponseEntity.ok(mapToDto(conversation, jwt.getSubject()));
    }

    @GetMapping("/wallpapers/{fileName}")
    public ResponseEntity<byte[]> getWallpaper(@PathVariable String fileName) throws java.io.IOException {
        java.nio.file.Path path = java.nio.file.Paths.get("uploads/wallpapers").resolve(fileName);
        if (!java.nio.file.Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }
        byte[] image = java.nio.file.Files.readAllBytes(path);
        String contentType = java.nio.file.Files.probeContentType(path);
        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(contentType != null ? contentType : "image/jpeg"))
                .body(image);
    }

    private ConversationDto mapToDto(Conversation conversation, String currentUserId) {
        ConversationDto dto = new ConversationDto(
                conversation.getId(),
                conversation.getType().name(),
                conversation.getName(),
                conversation.getDescription(),
                conversation.getAvatarUrl(),
                conversation.getCreatedById(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                conversation.getParticipantCount()
        );
        dto.setWallpaperUrl(conversation.getWallpaperUrl());

        // Fetch last message
        var lastMessages = messageRepository.findByConversationId(conversation.getId(), 0, 1);
        if (lastMessages != null && !lastMessages.getItems().isEmpty()) {
            Message lastMessage = lastMessages.getItems().get(0);
            
            java.util.List<AttachmentDto> attachments = null;
            if (lastMessage.getAttachments() != null) {
                attachments = lastMessage.getAttachments().stream()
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

            dto.setLastMessage(MessageDto.builder()
                    .id(lastMessage.getId())
                    .conversationId(lastMessage.getConversationId())
                    .senderId(lastMessage.getSenderId())
                    .content(lastMessage.getContent())
                    .clientMessageId(lastMessage.getClientMessageId())
                    .status(lastMessage.getStatus().name())
                    .createdAt(lastMessage.getCreatedAt())
                    .editedAt(lastMessage.getEditedAt())
                    .editedBy(lastMessage.getEditedBy())
                    .deletedAt(lastMessage.getDeletedAt())
                    .deletedBy(lastMessage.getDeletedBy())
                    .attachments(attachments)
                    .build());
        }

        // Fetch unread count
        dto.setUnreadCount((int) deliveryStatusRepository.countUnreadByUserIdAndConversationId(currentUserId, conversation.getId()));

        // Fetch participants with display names
        List<ParticipantDto> participants = conversation.getParticipants().stream()
                .map(p -> {
                    UserAccount user = userAccountRepository.findById(p.getUserId()).orElse(null);
                    boolean isDeleted = user == null || (user.getStatus() != null && user.getStatus().name().equals("DELETED"));
                    boolean isFriend = !p.getUserId().equals(currentUserId) && friendshipRepository.existsByUserPair(currentUserId, p.getUserId());
                    return new ParticipantDto(
                            p.getUserId(),
                            isDeleted ? "Unknown User" : user.getDisplayName(),
                            isDeleted ? null : user.getAvatarUrl(),
                            false, // Presence not implemented yet
                            (user != null && user.getStatus() != null) ? user.getStatus().name() : "DELETED",
                            isFriend
                    );
                })
                .collect(Collectors.toList());
        dto.setParticipants(participants);

        return dto;
    }
}
