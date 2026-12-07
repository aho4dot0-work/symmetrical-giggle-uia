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

@Service
public class ConversationApplicationService {

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final UserAccountRepository userAccountRepository;

    public ConversationApplicationService(ConversationRepository conversationRepository,
                                          ConversationParticipantRepository participantRepository,
                                          UserAccountRepository userAccountRepository) {
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.userAccountRepository = userAccountRepository;
    }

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

        // Check if direct conversation already exists
        Optional<Conversation> existing = conversationRepository.findDirectConversation(userId1, userId2);
        if (existing.isPresent()) {
            return existing.get();
        }

        Conversation conversation = new Conversation(ConversationType.DIRECT, null, null, null, userId1);
        Conversation saved = conversationRepository.save(conversation);

        // Add both users as MEMBER
        ConversationParticipant p1 = new ConversationParticipant(saved.getId(), userId1, ParticipantRole.MEMBER);
        ConversationParticipant p2 = new ConversationParticipant(saved.getId(), userId2, ParticipantRole.MEMBER);
        
        participantRepository.save(p1);
        participantRepository.save(p2);

        saved.addParticipant(p1);
        saved.addParticipant(p2);
        return saved;
    }

    @Transactional
    public Conversation createGroupConversation(String groupName, String description, String avatarUrl, String createdById, java.util.List<String> memberIds) {
        Conversation conversation = new Conversation(ConversationType.GROUP, groupName, description, avatarUrl, createdById);
        Conversation saved = conversationRepository.save(conversation);

        // Add creator as ADMIN
        ConversationParticipant admin = new ConversationParticipant(saved.getId(), createdById, ParticipantRole.ADMIN);
        participantRepository.save(admin);
        saved.addParticipant(admin);

        // Add other members
        for (String memberId : memberIds) {
            if (!memberId.equals(createdById)) {
                ConversationParticipant member = new ConversationParticipant(saved.getId(), memberId, ParticipantRole.MEMBER);
                participantRepository.save(member);
                saved.addParticipant(member);
            }
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public Conversation getConversation(String conversationId) {
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
    }

    @Transactional(readOnly = true)
    public Optional<Conversation> findDirectConversation(String userId1, String userId2) {
        return conversationRepository.findDirectConversation(userId1, userId2);
    }

    @Transactional(readOnly = true)
    public ConversationPage listConversations(String userId, int page, int size) {
        return conversationRepository.findByUserId(userId, page, size);
    }

    @Transactional(readOnly = true)
    public ConversationPage listConversationsByType(String userId, String type, int page, int size) {
        return conversationRepository.findByUserIdAndType(userId, type, page, size);
    }

    @Transactional
    public void addParticipant(String conversationId, String userId, ParticipantRole role) {
        Conversation conversation = getConversation(conversationId);
        
        com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant existing = conversation.findParticipant(userId);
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

    @Transactional
    public void removeParticipant(String conversationId, String userId) {
        participantRepository.deleteByConversationIdAndUserId(conversationId, userId);
    }

    @Transactional
    public void leaveConversation(String conversationId, String userId) {
        Optional<ConversationParticipant> participant = participantRepository.findByConversationIdAndUserId(conversationId, userId);
        if (participant.isPresent()) {
            participant.get().leave();
            participantRepository.save(participant.get());
        }
    }

    @Transactional
    public void updateWallpaper(String conversationId, String wallpaperUrl) {
        Conversation conversation = getConversation(conversationId);
        conversation.setWallpaperUrl(wallpaperUrl);
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
    }
}
