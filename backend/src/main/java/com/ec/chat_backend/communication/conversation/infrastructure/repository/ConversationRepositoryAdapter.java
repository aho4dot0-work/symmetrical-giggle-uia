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

/**
 * Adapts conversation domain queries and aggregates to Spring Data JPA entities.
 *
 * <p>The adapter also hydrates participant membership records and reconciles duplicate
 * direct-conversation rows when a lookup returns more than one match.
 */
@Component
public class ConversationRepositoryAdapter implements ConversationRepository {

    /** Logger used when duplicate direct-conversation records are reconciled. */
    private static final Logger log = LoggerFactory.getLogger(ConversationRepositoryAdapter.class);

    /** Spring Data repository for conversation rows. */
    private final ConversationJpaRepository jpa;
    /** Spring Data repository for conversation membership rows. */
    private final ConversationParticipantJpaRepository participantJpa;

    /**
     * Creates the adapter with repositories for conversations and participants.
     * @param jpa repository for conversation entities
     * @param participantJpa repository for participant entities
     */
    public ConversationRepositoryAdapter(ConversationJpaRepository jpa, ConversationParticipantJpaRepository participantJpa) {
        this.jpa = jpa;
        this.participantJpa = participantJpa;
    }

    /**
     * Persists the conversation metadata and copies the saved identifier to the aggregate.
     * @param conversation conversation aggregate to persist
     * @return supplied aggregate with its persisted identifier
     */
    @Override
    public Conversation save(Conversation conversation) {
        ConversationEntity entity = mapToEntity(conversation);
        // Flush the parent row before a caller persists dependent participant rows.
        // Keep this ordering guarantee inside the persistence adapter rather than exposing
        // EntityManager or flush semantics to application services.
        ConversationEntity saved = jpa.saveAndFlush(entity);
        conversation.setId(saved.getId());
        return conversation;
    }

    /**
     * Retrieves a conversation and hydrates its participant records.
     * @param id conversation identifier
     * @return hydrated conversation when present
     */
    @Override
    public Optional<Conversation> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    /**
     * Finds and hydrates the conversation that currently owns the supplied wallpaper URL.
     *
     * @param wallpaperUrl persisted wallpaper retrieval URL
     * @return owning conversation with participant membership records when found
     */
    @Override
    public Optional<Conversation> findByWallpaperUrl(String wallpaperUrl) {
        return jpa.findByWallpaperUrl(wallpaperUrl).map(this::mapToDomain);
    }

    /**
     * Retrieves a page of active conversations visible to the specified account.
     * @param userId account identifier
     * @param page zero-based page index
     * @param size requested page size
     * @return conversation page with total-result metadata
     */
    @Override
    public ConversationPage findByUserId(String userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("updatedAt").descending());
        Page<ConversationEntity> result = jpa.findActiveByUserId(userId, pageRequest);
        java.util.List<Conversation> items = result.stream().map(this::mapToDomain).toList();
        return new ConversationPage(items, result.getTotalElements(), page, size);
    }

    /**
     * Retrieves a page of active conversations filtered by the supplied type name.
     * @param userId account identifier
     * @param type conversation type name
     * @param page zero-based page index
     * @param size requested page size
     * @return conversation page with total-result metadata
     */
    @Override
    public ConversationPage findByUserIdAndType(String userId, String type, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("updatedAt").descending());
        ConversationType convType = ConversationType.valueOf(type.toUpperCase());
        Page<ConversationEntity> result = jpa.findActiveByUserIdAndType(userId, convType, pageRequest);
        java.util.List<Conversation> items = result.stream().map(this::mapToDomain).toList();
        return new ConversationPage(items, result.getTotalElements(), page, size);
    }

    /**
     * Finds the direct conversation shared by two users and removes duplicate rows when found.
     * @param userId1 identifier of the first account
     * @param userId2 identifier of the second account
     * @return newest matching direct conversation, or empty when none exists
     */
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

    /** @param id conversation identifier to delete */
    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    /**
     * Deletes participant rows before deleting their parent conversation row.
     * @param conversationId conversation identifier to remove
     */
    private void deleteConversationAndParticipants(String conversationId) {
        participantJpa.deleteByConversationId(conversationId);
        jpa.deleteById(conversationId);
    }

    /**
     * Maps a conversation entity to the domain aggregate and loads its participants.
     * @param entity conversation persistence entity
     * @return hydrated conversation aggregate
     */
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

    /**
     * Maps a participant persistence entity to its domain representation.
     * @param entity participant persistence entity
     * @return participant domain object
     */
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

    /**
     * Maps conversation aggregate metadata to its persistence entity.
     * @param conversation domain aggregate to map
     * @return conversation persistence entity
     */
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
