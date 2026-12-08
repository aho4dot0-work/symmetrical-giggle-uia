package com.ec.chat_backend.communication.conversation.application.service;

import com.ec.chat_backend.api.error.BadRequestException;
import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationPage;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Optional;

/**
 * Coordinates conversation creation, membership changes, and conversation queries.
 *
 * <p>The service delegates persistence to domain repository ports and resolves account existence
 * through the identity repository. Authorization of the acting user is expected to be enforced
 * by the presentation/security boundary before invoking operations that mutate membership.
 */
@Service
public class ConversationApplicationService {

    /** Persistence port for conversation aggregates and conversation queries. */
    private final ConversationRepository conversationRepository;
    /** Persistence port for participant membership and role records. */
    private final ConversationParticipantRepository participantRepository;
    /** Identity lookup port used to validate conversation participants. */
    private final UserAccountRepository userAccountRepository;

    /**
     * Creates the conversation use-case service.
     *
     * @param conversationRepository conversation persistence port
     * @param participantRepository participant membership persistence port
     * @param userAccountRepository account lookup port
     */
    public ConversationApplicationService(ConversationRepository conversationRepository,
                                          ConversationParticipantRepository participantRepository,
                                          UserAccountRepository userAccountRepository) {
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * Creates a direct conversation between two existing accounts, or returns the existing one.
     *
     * @param userId1 identifier of the initiating account
     * @param userId2 identifier of the target account
     * @return the existing direct conversation or the newly persisted conversation
     * @throws BadRequestException if either account identifier is blank, both identifiers match,
     *                              or either account does not exist
     */
    @Transactional
    public Conversation createDirectConversation(String userId1, String userId2) {
        if (userId1 == null || userId1.isBlank() || userId2 == null || userId2.isBlank()) {
            throw new BadRequestException("INVALID_DIRECT_CONVERSATION_USER", "Direct conversation target must be provided.");
        }

        if (userId1.equals(userId2)) {
            throw new BadRequestException("INVALID_DIRECT_CONVERSATION_USER", "Cannot create a direct conversation with yourself.");
        }

        if (userAccountRepository.findById(userId2).isEmpty()) {
            throw new BadRequestException("TARGET_USER_NOT_FOUND", "Target user does not exist.");
        }

        if (userAccountRepository.findById(userId1).isEmpty()) {
            throw new BadRequestException("AUTHENTICATED_USER_NOT_FOUND", "Authenticated user does not exist.");
        }

        Optional<Conversation> existing = conversationRepository.findDirectConversation(userId1, userId2);
        if (existing.isPresent()) {
            return existing.get();
        }

        Conversation conversation = new Conversation(ConversationType.DIRECT, null, null, null, userId1);
        Conversation saved = conversationRepository.save(conversation);

        ConversationParticipant p1 = new ConversationParticipant(saved.getId(), userId1, ParticipantRole.MEMBER);
        ConversationParticipant p2 = new ConversationParticipant(saved.getId(), userId2, ParticipantRole.MEMBER);

        participantRepository.save(p1);
        participantRepository.save(p2);

        saved.addParticipant(p1);
        saved.addParticipant(p2);
        return saved;
    }

    /**
     * Creates a group conversation and adds its creator as an administrator.
     *
     * @param groupName display name of the group
     * @param description optional group description
     * @param avatarUrl optional group avatar URL
     * @param createdById identifier of the creating account
     * @param memberIds identifiers of the initial members; the creator is not added twice
     * @return the persisted group conversation with its initial participant collection
     */
    @Transactional
    public Conversation createGroupConversation(String groupName, String description, String avatarUrl, String createdById, java.util.List<String> memberIds) {
        Conversation conversation = new Conversation(ConversationType.GROUP, groupName, description, avatarUrl, createdById);
        Conversation saved = conversationRepository.save(conversation);

        ConversationParticipant admin = new ConversationParticipant(saved.getId(), createdById, ParticipantRole.ADMIN);
        participantRepository.save(admin);
        saved.addParticipant(admin);

        for (String memberId : memberIds) {
            if (!memberId.equals(createdById)) {
                ConversationParticipant member = new ConversationParticipant(saved.getId(), memberId, ParticipantRole.MEMBER);
                participantRepository.save(member);
                saved.addParticipant(member);
            }
        }

        return saved;
    }

    /**
     * Retrieves a conversation by its identifier.
     *
     * @param conversationId conversation identifier
     * @return matching conversation aggregate
     * @throws IllegalArgumentException if no conversation exists for the identifier
     */
    @Transactional(readOnly = true)
    public Conversation getConversation(String conversationId) {
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
    }

    /**
     * Finds the conversation currently associated with a persisted wallpaper URL.
     *
     * @param wallpaperUrl exact wallpaper URL stored by the conversation
     * @return owning conversation when the URL is assigned
     */
    @Transactional(readOnly = true)
    public Optional<Conversation> findByWallpaperUrl(String wallpaperUrl) {
        return conversationRepository.findByWallpaperUrl(wallpaperUrl);
    }

    /**
     * Finds a direct conversation shared by two accounts.
     *
     * @param userId1 first account identifier
     * @param userId2 second account identifier
     * @return matching conversation when one exists
     */
    @Transactional(readOnly = true)
    public Optional<Conversation> findDirectConversation(String userId1, String userId2) {
        return conversationRepository.findDirectConversation(userId1, userId2);
    }

    /**
     * Retrieves a page of conversations associated with an account.
     *
     * @param userId account identifier
     * @param page zero-based page index
     * @param size maximum number of conversations per page
     * @return page of conversations and pagination metadata
     */
    @Transactional(readOnly = true)
    public ConversationPage listConversations(String userId, int page, int size) {
        return conversationRepository.findByUserId(userId, page, size);
    }

    /**
     * Retrieves a page of an account's conversations filtered by conversation type.
     *
     * @param userId account identifier
     * @param type conversation type name accepted by the repository query
     * @param page zero-based page index
     * @param size maximum number of conversations per page
     * @return filtered page of conversations and pagination metadata
     */
    @Transactional(readOnly = true)
    public ConversationPage listConversationsByType(String userId, String type, int page, int size) {
        return conversationRepository.findByUserIdAndType(userId, type, page, size);
    }

    /**
     * Adds an account to a conversation or reactivates its existing inactive membership.
     *
     * @param conversationId target conversation identifier
     * @param userId account identifier to add
     * @param role participant role to assign to a newly created membership
     * @throws IllegalArgumentException if the conversation does not exist
     * @throws IllegalStateException if the account is already an active participant
     */
    @Transactional
    public void addParticipant(String conversationId, String userId, ParticipantRole role) {
        Conversation conversation = getConversation(conversationId);

        ConversationParticipant existing = conversation.findParticipant(userId);
        if (existing != null) {
            if (existing.isActive()) {
                throw new IllegalStateException("User is already a participant");
            } else {
                existing.rejoin();
                participantRepository.save(existing);
                return;
            }
        }

        ConversationParticipant participant = new ConversationParticipant(conversationId, userId, role);
        participantRepository.save(participant);
        conversation.addParticipant(participant);
    }

    /**
     * Removes a participant record from a conversation.
     *
     * @param conversationId conversation identifier
     * @param userId account identifier to remove
     */
    @Transactional
    public void removeParticipant(String conversationId, String userId) {
        participantRepository.deleteByConversationIdAndUserId(conversationId, userId);
    }

    /**
     * Marks a participant as having left the conversation when a membership record exists.
     *
     * @param conversationId conversation identifier
     * @param userId account identifier of the participant leaving
     */
    @Transactional
    public void leaveConversation(String conversationId, String userId) {
        Optional<ConversationParticipant> participant = participantRepository.findByConversationIdAndUserId(conversationId, userId);
        if (participant.isPresent()) {
            participant.get().leave();
            participantRepository.save(participant.get());
        }
    }

    /**
     * Updates a conversation's wallpaper and activity timestamp.
     *
     * @param conversationId conversation identifier
     * @param wallpaperUrl new wallpaper URL; null handling is delegated to the domain model
     * @throws IllegalArgumentException if the conversation does not exist
     */
    @Transactional
    public void updateWallpaper(String conversationId, String wallpaperUrl) {
        Conversation conversation = getConversation(conversationId);
        conversation.setWallpaperUrl(wallpaperUrl);
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
    }
}
