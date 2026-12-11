package com.ec.chat_backend.communication.messaging.application.service;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.collaboration.workspace.application.WorkspaceAuthorizationService;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enforces conversation membership and message-to-conversation access rules.
 *
 * <p>This component centralizes authorization checks shared by message use cases,
 * keeping access policy separate from message lifecycle orchestration.
 */
@Service
public class MessageAuthorizationService {

    /** Repository used to load the conversation and its participant membership. */
    private final ConversationRepository conversationRepository;
    /** Repository used to load messages before checking their conversation scope. */
    private final MessageRepository messageRepository;

    /** Repository used to evaluate sender and active administrator permissions. */
    private final ConversationParticipantRepository participantRepository;

    /** Workspace role policy used to authorize workspace-chat moderation actions. */
    private final WorkspaceAuthorizationService workspaceAuthorizationService;

    /**
     * Creates the authorization service with conversation and message repositories.
     *
     * @param conversationRepository repository used to load conversations
     * @param messageRepository repository used to load messages
     * @param participantRepository repository used to evaluate participant roles
     */
    @Autowired
    public MessageAuthorizationService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            ConversationParticipantRepository participantRepository,
            WorkspaceAuthorizationService workspaceAuthorizationService) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.participantRepository = participantRepository;
        this.workspaceAuthorizationService = workspaceAuthorizationService;
    }

    /** Compatibility constructor for conversation-only unit tests. */
    public MessageAuthorizationService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            ConversationParticipantRepository participantRepository) {
        this(conversationRepository, messageRepository, participantRepository, null);
    }

    /**
     * Loads a conversation and verifies that the account is an active participant.
     *
     * @param conversationId conversation identifier
     * @param userId authenticated account identifier
     * @return the conversation visible to the active participant
     * @throws IllegalArgumentException when the conversation does not exist
     * @throws IllegalStateException when the account is not an active participant
     */
    @Transactional(readOnly = true)
    public Conversation requireActiveParticipant(String conversationId, String userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        if (!conversation.isCurrentlyParticipant(userId)) {
            throw new IllegalStateException("Active conversation membership is required");
        }
        if (conversation.getType() == ConversationType.WORKSPACE
                && workspaceAuthorizationService != null
                && !workspaceAuthorizationService.hasPermissionForConversation(
                        conversationId, userId, WorkspacePermission.VIEW_WORKSPACE)) {
            throw new IllegalStateException("Workspace VIEW_WORKSPACE permission is required");
        }
        return conversation;
    }


    /**
     * Verifies the additional permission required to send into a workspace chat.
     * @param conversationId conversation identifier
     * @param userId authenticated sender
     */
    @Transactional(readOnly = true)
    public void requireCanSendMessage(String conversationId, String userId) {
        Conversation conversation = requireActiveParticipant(conversationId, userId);
        if (conversation.getType() == ConversationType.WORKSPACE
                && workspaceAuthorizationService != null
                && !workspaceAuthorizationService.hasPermissionForConversation(
                        conversationId, userId, WorkspacePermission.SEND_MESSAGES)) {
            throw new IllegalStateException("Workspace SEND_MESSAGES permission is required");
        }
    }

    /**
     * Verifies that an attachment URL belongs to a message in a conversation the actor can access.
     *
     * @param attachmentUrl exact attachment URL requested by the client
     * @param userId authenticated account identifier
     * @return owning conversation identifier
     * @throws IllegalArgumentException when no active message owns the URL or ownership is ambiguous
     * @throws IllegalStateException when the account is not an active participant
     */
    @Transactional(readOnly = true)
    public String requireAttachmentAccess(String attachmentUrl, String userId) {
        java.util.List<String> conversationIds =
                messageRepository.findConversationIdsByAttachmentUrl(attachmentUrl);
        if (conversationIds.size() != 1) {
            throw new IllegalArgumentException("Attachment ownership is missing or ambiguous");
        }

        String conversationId = conversationIds.get(0);
        requireActiveParticipant(conversationId, userId);
        return conversationId;
    }

    /**
     * Loads a message only when it belongs to the route conversation and the actor is active.
     *
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param userId authenticated account identifier
     * @return authorized message aggregate
     * @throws IllegalArgumentException when the message does not exist or belongs elsewhere
     * @throws IllegalStateException when the account is not an active participant
     */
    @Transactional(readOnly = true)
    public Message requireMessageAccess(String conversationId, String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        if (!conversationId.equals(message.getConversationId())) {
            throw new IllegalArgumentException("Message does not belong to the requested conversation");
        }
        requireActiveParticipant(conversationId, userId);
        return message;
    }
    /**
     * Loads a message and verifies that the actor may edit or delete it.
     *
     * <p>The sender may modify their own message. Another active participant may modify
     * it only when their conversation role is {@link ParticipantRole#ADMIN}.
     *
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param userId authenticated actor account identifier
     * @return message authorized for modification
     * @throws IllegalArgumentException when the message does not exist or belongs elsewhere
     * @throws IllegalStateException when the actor is inactive or lacks sender/admin permission
     */
    @Transactional(readOnly = true)
    public Message requireMessageModificationAccess(
            String conversationId,
            String messageId,
            String userId) {
        Message message = requireMessageAccess(conversationId, messageId, userId);
        if (message.getSenderId().equals(userId)) {
            return message;
        }

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        boolean hasWorkspaceModerationPermission = conversation.getType() == ConversationType.WORKSPACE
                && workspaceAuthorizationService != null
                && workspaceAuthorizationService.hasPermissionForConversation(
                        conversationId, userId, WorkspacePermission.MANAGE_MESSAGES);
        boolean isActiveAdministrator = participantRepository
                .findByConversationIdAndUserId(conversationId, userId)
                .filter(participant -> participant.isActive()
                        && participant.getRole() == ParticipantRole.ADMIN)
                .isPresent();
        if (!isActiveAdministrator && !hasWorkspaceModerationPermission) {
            throw new IllegalStateException(
                    "Only the sender or an active conversation administrator can modify this message");
        }
        return message;
    }

}
