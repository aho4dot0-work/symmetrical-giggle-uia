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

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Exposes conversation creation, membership, retrieval, and wallpaper endpoints.
 *
 * <p>Conversation visibility and membership authorization are delegated to the
 * application service; response mapping enriches aggregates with message and user data.
 */
@RestController
@RequestMapping("/api/v1/communication/conversations")
public class ConversationController {

    /** Logger for conversation operations. */
    private static final Logger log = LoggerFactory.getLogger(ConversationController.class);

    /** Application service that enforces conversation use cases and membership rules. */
    private final ConversationApplicationService conversationService;
    /** Repository used to retrieve the latest message for response summaries. */
    private final MessageRepository messageRepository;
    /** Repository used to calculate per-user unread counts. */
    private final MessageDeliveryStatusRepository deliveryStatusRepository;
    /** Repository used to resolve participant display information. */
    private final UserAccountRepository userAccountRepository;
    /** Repository used to determine whether participants are connected. */
    private final FriendshipRepository friendshipRepository;

    /**
     * Creates the controller with conversation and response-enrichment dependencies.
     * @param conversationService application service for conversation use cases
     * @param messageRepository repository for latest-message lookups
     * @param deliveryStatusRepository repository for unread-count queries
     * @param userAccountRepository repository for participant profile lookups
     * @param friendshipRepository repository for connection checks
     */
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

    /**
     * Creates or retrieves a direct conversation with the requested account.
     * @param jwt authenticated principal creating the conversation
     * @param otherUserId identifier of the other participant
     * @return direct conversation representation
     */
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

    /**
     * Checks whether a direct conversation exists between the authenticated user and another account.
     * @param jwt authenticated principal making the lookup
     * @param otherUserId identifier of the other participant
     * @return matching conversation, or HTTP 404 when none exists
     */
    @GetMapping("/direct/exists")
    public ResponseEntity<ConversationDto> checkDirectConversation(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("with") String otherUserId) {
        String userId = jwt.getSubject();
        java.util.Optional<Conversation> conversation = conversationService.findDirectConversation(userId, otherUserId);
        return conversation.map(c -> ResponseEntity.ok(mapToDto(c, userId)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a group conversation using the supplied metadata and initial member list.
     * @param jwt authenticated principal creating the group
     * @param request group name, description, avatar, and initial member identifiers
     * @return newly created group conversation
     */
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

    /**
     * Lists conversations visible to the authenticated user, optionally filtered by type.
     * @param jwt authenticated principal whose subject scopes the query
     * @param page zero-based page index
     * @param size maximum number of conversations in the page
     * @param type optional conversation type filter
     * @return page of conversation summaries and pagination metadata
     */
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

    /**
     * Retrieves a conversation and enriches its response with message and participant summaries.
     * @param jwt authenticated principal requesting the conversation
     * @param conversationId conversation identifier
     * @return conversation representation
     */
    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationDto> getConversation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId) {
        String userId = jwt.getSubject();
        Conversation conversation = requireActiveParticipant(conversationId, userId);
        ConversationDto dto = mapToDto(conversation, userId);
        return ResponseEntity.ok(dto);
    }

    /**
     * Adds the specified account to a conversation as a standard member.
     * @param jwt authenticated principal initiating the operation
     * @param conversationId conversation identifier
     * @param userId account identifier to add
     * @return empty HTTP response after the membership operation
     */
    @PostMapping("/{conversationId}/members/{userId}")
    public ResponseEntity<Void> addMember(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @PathVariable("userId") String userId) {
        Conversation conversation = requireActiveParticipant(conversationId, jwt.getSubject());
        if (conversation.getType() != com.ec.chat_backend.communication.conversation.domain.model.ConversationType.GROUP) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Members can only be added to group conversations");
        }
        var actor = conversation.findParticipant(jwt.getSubject());
        if (actor == null || actor.getRole() != com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only group administrators can add members");
        }
        conversationService.addParticipant(conversationId, userId, com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole.MEMBER);
        return ResponseEntity.ok().build();
    }

    /**
     * Records that the authenticated account has left the conversation.
     * @param jwt authenticated principal whose subject identifies the departing member
     * @param conversationId conversation identifier
     * @return empty HTTP response after the leave operation
     */
    @PostMapping("/{conversationId}/leave")
    public ResponseEntity<Void> leaveConversation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId) {
        String userId = jwt.getSubject();
        conversationService.leaveConversation(conversationId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Stores a wallpaper upload and updates the conversation's wallpaper URL.
     * @param jwt authenticated principal uploading the wallpaper
     * @param conversationId conversation identifier
     * @param file uploaded wallpaper file
     * @return updated conversation representation
     * @throws java.io.IOException if the upload cannot be read or stored
     */
    @PostMapping(value = "/{conversationId}/wallpaper", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ConversationDto> uploadWallpaper(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("conversationId") String conversationId,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws java.io.IOException {

        requireActiveParticipant(conversationId, jwt.getSubject());
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wallpaper must not be empty");
        }

        String fileName = UUID.randomUUID() + ".img";
        Path uploadPath = Paths.get("uploads/wallpapers").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, uploadPath.resolve(fileName));
        }

        String wallpaperUrl = "/api/v1/communication/conversations/wallpapers/" + fileName;
        conversationService.updateWallpaper(conversationId, wallpaperUrl);
        
        Conversation conversation = conversationService.getConversation(conversationId);
        return ResponseEntity.ok(mapToDto(conversation, jwt.getSubject()));
    }

    /**
     * Reads a previously stored wallpaper file by its generated file name.
     * @param fileName stored wallpaper file name
     * @return file bytes with the detected image media type, or HTTP 404 when absent
     * @throws java.io.IOException if the file cannot be read or its media type cannot be inspected
     */
    @GetMapping("/wallpapers/{fileName}")
    public ResponseEntity<byte[]> getWallpaper(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String fileName) throws java.io.IOException {
        if (fileName == null || !fileName.matches("[0-9a-fA-F-]{36}\\.img")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid wallpaper identifier");
        }

        String wallpaperUrl = "/api/v1/communication/conversations/wallpapers/" + fileName;
        Conversation owner = conversationService.findByWallpaperUrl(wallpaperUrl)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallpaper not found"));
        requireActiveParticipant(owner.getId(), jwt.getSubject());

        Path uploadDirectory = Paths.get("uploads/wallpapers").toAbsolutePath().normalize();
        Path path = uploadDirectory.resolve(fileName).normalize();
        if (!path.startsWith(uploadDirectory) || !Files.isRegularFile(path)) {
            return ResponseEntity.notFound().build();
        }
        byte[] image = Files.readAllBytes(path);
        String contentType = Files.probeContentType(path);
        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(contentType != null ? contentType : "image/jpeg"))
                .body(image);
    }

    /**
     * Loads a conversation and verifies that the requesting account is an active participant.
     *
     * @param conversationId conversation identifier
     * @param userId authenticated account identifier
     * @return conversation visible to the active participant
     * @throws ResponseStatusException when the account is not an active participant
     */
    private Conversation requireActiveParticipant(String conversationId, String userId) {
        Conversation conversation = conversationService.getConversation(conversationId);
        if (!conversation.isCurrentlyParticipant(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Active conversation membership is required");
        }
        return conversation;
    }

    /**
     * Builds a conversation response and enriches it with latest-message, unread-count,
     * and participant-profile data.
     * @param conversation conversation aggregate to map
     * @param currentUserId account identifier of the requesting user
     * @return enriched conversation DTO
     */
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
