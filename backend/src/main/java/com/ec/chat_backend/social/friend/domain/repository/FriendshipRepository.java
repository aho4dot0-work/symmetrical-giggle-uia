package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.Friendship;
import java.util.Optional;

public interface FriendshipRepository {
    Friendship save(Friendship friendship);
    Optional<Friendship> findById(String id);
    boolean existsByUserPair(String userAId, String userBId);
    com.ec.chat_backend.social.friend.domain.model.FriendshipPage findByUserId(String userId, int page, int size);
    void deleteByUserPair(String userAId, String userBId);
    long countMutualFriends(String userAId, String userBId);
}
