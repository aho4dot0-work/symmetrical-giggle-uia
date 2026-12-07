package com.ec.chat_backend.communication.conversation.infrastructure.repository;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationPage;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.conversation.infrastructure.persistence.ConversationEntity;
import com.ec.chat_backend.communication.conversation.infrastructure.persistence.ConversationParticipantEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class ConversationRepositoryAdapter implements ConversationRepository {

    private static final Logger log = LoggerFactory.getLogger(ConversationRepositoryAdapter.class);

    private final ConversationJpaRepository jpa;
    private final ConversationParticipantJpaRepository participantJpa;

    public ConversationRepositoryAdapter(ConversationJpaRepository jpa, ConversationParticipantJpaRepository participantJpa) {
        this.jpa = jpa;
        this.participantJpa = participantJpa;
    }

    @Override
    public Conversation save(Conversation conversation) {
        ConversationEntity entity = mapToEntity(conversation);
        ConversationEntity saved = jpa.save(entity);
        conversation.setId(saved.getId());
        return conversation;
    }

    @Override
    public Optional<Conversation> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    @Override
    public ConversationPage findByUserId(String userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("updatedAt").descending());
        Page<ConversationEntity> result = jpa.findActiveByUserId(userId, pageRequest);
        java.util.List<Conversation> items = result.stream().map(this::mapToDomain).toList();
        return new ConversationPage(items, result.getTotalElements(), page, size);
    }

    @Override
    public ConversationPage findByUserIdAndType(String userId, String type, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("updatedAt").descending());
        ConversationType convType = ConversationType.valueOf(type.toUpperCase());
        Page<ConversationEntity> result = jpa.findActiveByUserIdAndType(userId, convType, pageRequest);
        java.util.List<Conversation> items = result.stream().map(this::mapToDomain).toList();
        return new ConversationPage(items, result.getTotalElements(), page, size);
    }

    @Override
    public Optional<Conversation> findDirectConversation(String userId1, String userId2) {
        java.util.List<ConversationEntity> matches = jpa.findDirectConversations(userId1, userId2);
        if (matches.isEmpty()) {
            return Optional.empty();
        }
        if (matches.size() > 1) {
            log.warn("Found {} direct conversation records for users {} and {}. Keeping the newest and removing duplicates.", matches.size(), userId1, userId2);
            ConversationEntity newest = matches.get(0);
            for (int i = 1; i < matches.size(); i++) {
                deleteConversationAndParticipants(matches.get(i).getId());
            }
            return Optional.of(mapToDomain(newest));
        }
        return Optional.of(mapToDomain(matches.get(0)));
    }

    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    private void deleteConversationAndParticipants(String conversationId) {
        participantJpa.deleteByConversationId(conversationId);
        jpa.deleteById(conversationId);
    }

    private Conversation mapToDomain(ConversationEntity entity) {
        Conversation conv = new Conversation();
        conv.setId(entity.getId());
        conv.setType(entity.getConversationType());
        conv.setName(entity.getName());
        conv.setDescription(entity.getDescription());
        conv.setAvatarUrl(entity.getAvatarUrl());
        conv.setWallpaperUrl(entity.getWallpaperUrl());
        conv.setCreatedById(entity.getCreatedById());
        conv.setCreatedAt(entity.getCreatedAt());
        conv.setUpdatedAt(entity.getUpdatedAt());
        
        var participants = participantJpa.findByConversationId(entity.getId())
                .stream()
                .map(this::mapParticipantToDomain)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        conv.setParticipants(participants);
        
        return conv;
    }

    private com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant mapParticipantToDomain(ConversationParticipantEntity entity) {
        return com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant.builder()
                .id(entity.getId())
                .conversationId(entity.getConversationId())
                .userId(entity.getUserId())
                .role(entity.getRole())
                .joinedAt(entity.getJoinedAt())
                .leftAt(entity.getLeftAt())
                .build();
    }

    private ConversationEntity mapToEntity(Conversation conversation) {
        ConversationEntity entity = new ConversationEntity();
        entity.setId(conversation.getId());
        entity.setConversationType(conversation.getType());
        entity.setName(conversation.getName());
        entity.setDescription(conversation.getDescription());
        entity.setAvatarUrl(conversation.getAvatarUrl());
        entity.setWallpaperUrl(conversation.getWallpaperUrl());
        entity.setCreatedById(conversation.getCreatedById());
        entity.setCreatedAt(conversation.getCreatedAt());
        entity.setUpdatedAt(conversation.getUpdatedAt());
        return entity;
    }
}
