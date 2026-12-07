package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.domain.model.Friendship;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.social.friend.infrastructure.persistence.FriendshipEntity;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class FriendshipRepositoryAdapter implements FriendshipRepository {

    private final FriendshipJpaRepository jpa;

    public FriendshipRepositoryAdapter(FriendshipJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Friendship save(Friendship friendship) {
        FriendshipEntity e = new FriendshipEntity();
        e.setId(friendship.getId());
        e.setUserAId(friendship.getUserAId());
        e.setUserBId(friendship.getUserBId());
        e.setCreatedAt(friendship.getCreatedAt());
        FriendshipEntity saved = jpa.save(e);
        friendship.setId(saved.getId());
        return friendship;
    }

    @Override
    public Optional<Friendship> findById(String id) {
        return jpa.findById(id).map(e -> new Friendship(e.getId(), e.getUserAId(), e.getUserBId(), e.getCreatedAt()));
    }

    @Override
    public boolean existsByUserPair(String userAId, String userBId) {
        return jpa.existsByUserPair(userAId, userBId);
    }

    @Override
    public com.ec.chat_backend.social.friend.domain.model.FriendshipPage findByUserId(String userId, int page, int size) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(Math.max(0, page), Math.max(1, size), org.springframework.data.domain.Sort.by("createdAt").descending());
        org.springframework.data.domain.Page<com.ec.chat_backend.social.friend.infrastructure.persistence.FriendshipEntity> result = jpa.findByUserAIdOrUserBId(userId, userId, pageRequest);
        java.util.List<com.ec.chat_backend.social.friend.domain.model.Friendship> items = result.stream()
                .map(e -> new com.ec.chat_backend.social.friend.domain.model.Friendship(e.getId(), e.getUserAId(), e.getUserBId(), e.getCreatedAt()))
                .toList();
        return new com.ec.chat_backend.social.friend.domain.model.FriendshipPage(items, result.getTotalElements(), page, size);
    }

    @Override
    public void deleteByUserPair(String userAId, String userBId) {
        jpa.deleteByUserPair(userAId, userBId);
    }

    @Override
    public long countMutualFriends(String userAId, String userBId) {
        java.util.List<FriendshipEntity> aFriends = jpa.findByUserAIdOrUserBId(userAId, userAId);
        java.util.List<FriendshipEntity> bFriends = jpa.findByUserAIdOrUserBId(userBId, userBId);

        java.util.Set<String> aFriendIds = aFriends.stream()
                .map(e -> e.getUserAId().equals(userAId) ? e.getUserBId() : e.getUserAId())
                .filter(id -> !id.equals(userBId))
                .collect(java.util.stream.Collectors.toSet());

        java.util.Set<String> bFriendIds = bFriends.stream()
                .map(e -> e.getUserAId().equals(userBId) ? e.getUserBId() : e.getUserAId())
                .filter(id -> !id.equals(userAId))
                .collect(java.util.stream.Collectors.toSet());

        aFriendIds.retainAll(bFriendIds);
        return aFriendIds.size();
    }
}
