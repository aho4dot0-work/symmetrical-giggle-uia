package com.ec.chat_backend.communication.conversation.infrastructure.repository;

import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.conversation.infrastructure.persistence.ConversationParticipantEntity;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class ConversationParticipantRepositoryAdapter implements ConversationParticipantRepository {

    private final ConversationParticipantJpaRepository jpa;

    public ConversationParticipantRepositoryAdapter(ConversationParticipantJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public ConversationParticipant save(ConversationParticipant participant) {
        ConversationParticipantEntity entity = mapToEntity(participant);
        ConversationParticipantEntity saved = jpa.save(entity);
        participant.setId(saved.getId());
        return participant;
    }

    @Override
    public Optional<ConversationParticipant> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    @Override
    public List<ConversationParticipant> findByConversationId(String conversationId) {
        return jpa.findByConversationId(conversationId).stream().map(this::mapToDomain).toList();
    }

    @Override
    public List<ConversationParticipant> findActiveByConversationId(String conversationId) {
        return jpa.findActiveByConversationId(conversationId).stream().map(this::mapToDomain).toList();
    }

    @Override
    public Optional<ConversationParticipant> findByConversationIdAndUserId(String conversationId, String userId) {
        return jpa.findByConversationIdAndUserId(conversationId, userId).map(this::mapToDomain);
    }

    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    @Override
    public void deleteByConversationIdAndUserId(String conversationId, String userId) {
        jpa.deleteByConversationIdAndUserId(conversationId, userId);
    }

    @Override
    public int countActiveByConversationId(String conversationId) {
        return jpa.countActiveByConversationId(conversationId);
    }

    private ConversationParticipant mapToDomain(ConversationParticipantEntity entity) {
        return ConversationParticipant.builder()
                .id(entity.getId())
                .conversationId(entity.getConversationId())
                .userId(entity.getUserId())
                .role(entity.getRole())
                .joinedAt(entity.getJoinedAt())
                .leftAt(entity.getLeftAt())
                .build();
    }

    private ConversationParticipantEntity mapToEntity(ConversationParticipant participant) {
        ConversationParticipantEntity entity = new ConversationParticipantEntity();
        entity.setId(participant.getId());
        entity.setConversationId(participant.getConversationId());
        entity.setUserId(participant.getUserId());
        entity.setRole(participant.getRole());
        entity.setJoinedAt(participant.getJoinedAt());
        entity.setLeftAt(participant.getLeftAt());
        return entity;
    }
}
