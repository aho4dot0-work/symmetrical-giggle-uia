package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import com.ec.chat_backend.social.friend.domain.model.FriendRequestStatus;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.infrastructure.persistence.FriendRequestEntity;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Maps friend-request domain objects to the JPA persistence model and delegates database queries.
 */
@Component
public class FriendRequestRepositoryAdapter implements FriendRequestRepository {

    /** Spring Data repository that performs friend-request database operations. */
    private final FriendRequestJpaRepository jpa;

    /**
     * Creates the adapter with its Spring Data repository.
     * @param jpa repository for persisted friend-request entities
     */
    public FriendRequestRepositoryAdapter(FriendRequestJpaRepository jpa) {
        this.jpa = jpa;
    }

    /**
     * Converts and persists a domain request, then synchronizes its identifier from the saved entity.
     * @param request domain request to persist
     * @return the supplied request with its identifier updated from persistence
     */
    @Override
    public FriendRequest save(FriendRequest request) {
        FriendRequestEntity e = new FriendRequestEntity();
        e.setId(request.getId());
        e.setSenderId(request.getSenderId());
        e.setReceiverId(request.getReceiverId());
        e.setStatus(request.getStatus().name());
        e.setMessage(request.getMessage());
        e.setCreatedAt(request.getCreatedAt());
        e.setUpdatedAt(request.getUpdatedAt());
        e.setExpiresAt(request.getExpiresAt());
        FriendRequestEntity saved = jpa.save(e);
        request.setId(saved.getId());
        return request;
    }

    /**
     * Loads a request and maps its persistence entity to the domain representation.
     * @param id request identifier
     * @return mapped request when present
     */
    @Override
    public Optional<FriendRequest> findById(String id) {
        return jpa.findById(id).map(e -> {
            FriendRequest r = new FriendRequest();
            r.setId(e.getId());
            r.setSenderId(e.getSenderId());
            r.setReceiverId(e.getReceiverId());
            r.setStatus(FriendRequestStatus.valueOf(e.getStatus()));
            r.setMessage(e.getMessage());
            r.setCreatedAt(e.getCreatedAt());
            r.setUpdatedAt(e.getUpdatedAt());
            r.setExpiresAt(e.getExpiresAt());
            return r;
        });
    }

    /**
     * Loads pending requests created by the specified sender, ordered newest first.
     * The query clamps negative page indexes to zero and page sizes to at least one.
     * @param senderId initiating account identifier
     * @param page requested zero-based page index
     * @param size requested page size
     * @return mapped domain page and total matching count
     */
    @Override
    public com.ec.chat_backend.social.friend.domain.model.FriendRequestPage findBySenderId(String senderId, int page, int size) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(Math.max(0, page), Math.max(1, size), org.springframework.data.domain.Sort.by("createdAt").descending());
        org.springframework.data.domain.Page<com.ec.chat_backend.social.friend.infrastructure.persistence.FriendRequestEntity> result = jpa.findBySenderIdAndStatus(senderId, "PENDING", pageRequest);
        java.util.List<com.ec.chat_backend.social.friend.domain.model.FriendRequest> items = result.stream().map(e -> {
            FriendRequest r = new FriendRequest();
            r.setId(e.getId()); r.setSenderId(e.getSenderId()); r.setReceiverId(e.getReceiverId());
            r.setStatus(FriendRequestStatus.valueOf(e.getStatus())); r.setMessage(e.getMessage());
            r.setCreatedAt(e.getCreatedAt()); r.setUpdatedAt(e.getUpdatedAt()); r.setExpiresAt(e.getExpiresAt());
            return r;
        }).toList();
        return new com.ec.chat_backend.social.friend.domain.model.FriendRequestPage(items, result.getTotalElements(), page, size);
    }

    /**
     * Loads pending requests addressed to the specified receiver, ordered newest first.
     * The query clamps negative page indexes to zero and page sizes to at least one.
     * @param receiverId recipient account identifier
     * @param page requested zero-based page index
     * @param size requested page size
     * @return mapped domain page and total matching count
     */
    @Override
    public com.ec.chat_backend.social.friend.domain.model.FriendRequestPage findByReceiverId(String receiverId, int page, int size) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(Math.max(0, page), Math.max(1, size), org.springframework.data.domain.Sort.by("createdAt").descending());
        org.springframework.data.domain.Page<com.ec.chat_backend.social.friend.infrastructure.persistence.FriendRequestEntity> result = jpa.findByReceiverIdAndStatus(receiverId, "PENDING", pageRequest);
        java.util.List<com.ec.chat_backend.social.friend.domain.model.FriendRequest> items = result.stream().map(e -> {
            FriendRequest r = new FriendRequest();
            r.setId(e.getId()); r.setSenderId(e.getSenderId()); r.setReceiverId(e.getReceiverId());
            r.setStatus(FriendRequestStatus.valueOf(e.getStatus())); r.setMessage(e.getMessage());
            r.setCreatedAt(e.getCreatedAt()); r.setUpdatedAt(e.getUpdatedAt()); r.setExpiresAt(e.getExpiresAt());
            return r;
        }).toList();
        return new com.ec.chat_backend.social.friend.domain.model.FriendRequestPage(items, result.getTotalElements(), page, size);
    }

    /**
     * Finds a pending request between the supplied accounts in either direction.
     * @param userA identifier of the first account
     * @param userB identifier of the second account
     * @return mapped pending request when the database finds one
     */
    @Override
    public Optional<FriendRequest> findPendingBetween(String userA, String userB) {
        return jpa.findPendingBetween(userA, userB).map(e -> {
            FriendRequest r = new FriendRequest();
            r.setId(e.getId());
            r.setSenderId(e.getSenderId());
            r.setReceiverId(e.getReceiverId());
            r.setStatus(FriendRequestStatus.valueOf(e.getStatus()));
            r.setMessage(e.getMessage());
            r.setCreatedAt(e.getCreatedAt());
            r.setUpdatedAt(e.getUpdatedAt());
            r.setExpiresAt(e.getExpiresAt());
            return r;
        });
    }
}
