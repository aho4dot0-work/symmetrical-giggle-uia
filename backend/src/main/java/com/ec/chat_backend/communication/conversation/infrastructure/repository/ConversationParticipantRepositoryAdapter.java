package com.ec.chat_backend.communication.conversation.infrastructure.repository;

import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.conversation.infrastructure.persistence.ConversationParticipantEntity;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

/**
 * Adapts the conversation-participant domain repository to Spring Data JPA.
 */
@Component
public class ConversationParticipantRepositoryAdapter implements ConversationParticipantRepository {

    /** Spring Data repository used for membership persistence. */
    private final ConversationParticipantJpaRepository jpa;

    /**
     * Creates the adapter with its JPA repository dependency.
     * @param jpa Spring Data repository for participant entities
     */
    public ConversationParticipantRepositoryAdapter(ConversationParticipantJpaRepository jpa) {
        this.jpa = jpa;
    }

    /**
     * Persists a participant and copies the generated identifier to the domain object.
     * @param participant membership record to save
     * @return supplied domain object with its persisted identifier
     */
    @Override
    public $3ConversationParticipant save(ConversationParticipant participant) {
        ConversationParticipantEntity entity = mapToEntity(participant);
        ConversationParticipantEntity saved = jpa.save(entity);
        participant.setId(saved.getId());
        return participant;
    }

    /**
     * Retrieves a membership record by its identifier.
     * @param id membership identifier
     * @return mapped membership when present
     */
    @Override
    public $3Optional<ConversationParticipant> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    /**
     * Retrieves all membership records for a conversation.
     * @param conversationId conversation identifier
     * @return mapped participant records
     */
    @Override
    public $3List<ConversationParticipant> findByConversationId(String conversationId) {
        return jpa.findByConversationId(conversationId).stream().map(this::mapToDomain).toList();
    }

    /**
     * Retrieves active membership records for a conversation.
     * @param conversationId conversation identifier
     * @return mapped active participant records
     */
    @Override
    public $3List<ConversationParticipant> findActiveByConversationId(String conversationId) {
        return jpa.findActiveByConversationId(conversationId).stream().map(this::mapToDomain).toList();
    }

    /**
     * Finds a participant record by conversation and account identifiers.
     * @param conversationId conversation identifier
     * @param userId account identifier
     * @return mapped participant when present
     */
    @Override
    public $3Optional<ConversationParticipant> findByConversationIdAndUserId(String conversationId, String userId) {
        return jpa.findByConversationIdAndUserId(conversationId, userId).map(this::mapToDomain);
    }

    /** @param id membership record identifier to delete */
    @Override
    public $3void delete(String id) {
        jpa.deleteById(id);
    }

    /**
     * Deletes the membership record for a conversation and account pair.
     * @param conversationId conversation identifier
     * @param userId account identifier
     */
    @Override
    public $3void deleteByConversationIdAndUserId(String conversationId, String userId) {
        jpa.deleteByConversationIdAndUserId(conversationId, userId);
    }

    /**
     * Counts active participants in the specified conversation.
     * @param conversationId conversation identifier
     * @return number of active participant records
     */
    @Override
    public $3int countActiveByConversationId(String conversationId) {
        return jpa.countActiveByConversationId(conversationId);
    }

    /**
     * Maps a persistence entity to the participant domain model.
     * @param entity JPA entity to map
     * @return participant domain object
     */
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

    /**
     * Maps a participant domain object to its JPA entity representation.
     * @param participant domain membership record to map
     * @return persistence entity containing the membership values
     */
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
