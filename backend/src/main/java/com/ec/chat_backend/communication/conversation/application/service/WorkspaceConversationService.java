package com.ec.chat_backend.communication.conversation.application.service;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import java.util.Optional;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Workspace-facing application contract for synchronizing workspace chat membership. */
@Service
public class WorkspaceConversationService {
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;

    public WorkspaceConversationService(
            ConversationRepository conversationRepository,
            ConversationParticipantRepository participantRepository) {
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional
    public Conversation createWorkspaceConversation(String name, String description,
            String avatarUrl, String ownerId) {
        Conversation conversation = new Conversation(
                ConversationType.WORKSPACE, name, description, avatarUrl, ownerId);
        Conversation saved = conversationRepository.save(conversation);
        ConversationParticipant owner = new ConversationParticipant(
                saved.getId(), ownerId, ParticipantRole.ADMIN);
        participantRepository.save(owner);

        saved.addParticipant(owner);
        return saved;
    }

    @Transactional
    public void addMember(String conversationId, String userId) {
        Optional<ConversationParticipant> existing =
                participantRepository.findByConversationIdAndUserId(conversationId, userId);
        if (existing.isPresent()) {
            if (!existing.get().isActive()) {
                existing.get().rejoin();
                participantRepository.save(existing.get());
            }
            return;
        }
        participantRepository.save(new ConversationParticipant(
                conversationId, userId, ParticipantRole.MEMBER));
    }

    @Transactional
    public void updateWorkspaceMetadata(
            String conversationId, String name, String description, String avatarUrl, String wallpaperUrl) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Workspace conversation was not found."));
        conversation.setName(name);
        conversation.setDescription(description);
        conversation.setAvatarUrl(avatarUrl);
        conversation.setWallpaperUrl(wallpaperUrl);
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
    }

    @Transactional
    public void removeMember(String conversationId, String userId) {
        participantRepository.findByConversationIdAndUserId(conversationId, userId)
                .ifPresent(participant -> {
                    participant.leave();
                    participantRepository.save(participant);
                });
    }
}
