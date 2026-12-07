package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.Friendship;
import java.util.Optional;

/**
 * Domain persistence port for undirected friendships and connection queries.
 */
public interface FriendshipRepository {
    /**
     * Persists a friendship.
     * @param friendship friendship to create or update
     * @return persisted friendship
     */
    Friendship save(Friendship friendship);
    /**
     * Finds a friendship by its identifier.
     * @param id friendship identifier
     * @return matching friendship when present
     */
    Optional<Friendship> findById(String id);
    /**
     * Checks whether a friendship exists between the two accounts, independent of pair ordering.
     * @param userAId first account identifier
     * @param userBId second account identifier
     * @return {@code true} when the accounts are connected
     */
    boolean existsByUserPair(String userAId, String userBId);
    /**
     * Retrieves one page of friendships containing the specified account.
     * @param userId account identifier whose connections are requested
     * @param page zero-based page index
     * @param size requested page size
     * @return friendships and pagination metadata
     */
    com.ec.chat_backend.social.friend.domain.model.FriendshipPage findByUserId(String userId, int page, int size);
    /**
     * Deletes the friendship between two accounts regardless of participant ordering.
     * @param userAId first account identifier
     * @param userBId second account identifier
     */
    void deleteByUserPair(String userAId, String userBId);
    /**
     * Counts accounts connected to both supplied accounts.
     * @param userAId first account identifier
     * @param userBId second account identifier
     * @return number of mutual friends
     */
    long countMutualFriends(String userAId, String userBId);
}
