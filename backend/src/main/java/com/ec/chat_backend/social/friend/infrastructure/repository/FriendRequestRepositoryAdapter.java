package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import com.ec.chat_backend.social.friend.domain.model.FriendRequestStatus;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.infrastructure.persistence.FriendRequestEntity;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class FriendRequestRepositoryAdapter implements FriendRequestRepository {

    private final FriendRequestJpaRepository jpa;

    public FriendRequestRepositoryAdapter(FriendRequestJpaRepository jpa) {
        this.jpa = jpa;
    }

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
