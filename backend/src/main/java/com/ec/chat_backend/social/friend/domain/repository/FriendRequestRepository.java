package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import java.util.Optional;

/**
 * Domain persistence port for connection-request aggregates.
 * Implementations provide pending-request lookup across both participant directions.
 */
public interface FriendRequestRepository {
    /**
     * Persists the supplied request aggregate.
     * @param request request to create or update
     * @return persisted request, including any persistence-generated identifier
     */
    FriendRequest save(FriendRequest request);
    /**
     * Looks up a request by its identifier.
     * @param id request identifier
     * @return matching request, or empty when it does not exist
     */
    Optional<FriendRequest> findById(String id);
    /**
     * Retrieves the sender's pending requests in a page.
     * @param senderId initiating account identifier
     * @param page zero-based page index
     * @param size requested page size
     * @return pending requests and pagination metadata
     */
    com.ec.chat_backend.social.friend.domain.model.FriendRequestPage findBySenderId(String senderId, int page, int size);
    /**
     * Retrieves the receiver's pending requests in a page.
     * @param receiverId recipient account identifier
     * @param page zero-based page index
     * @param size requested page size
     * @return pending requests and pagination metadata
     */
    com.ec.chat_backend.social.friend.domain.model.FriendRequestPage findByReceiverId(String receiverId, int page, int size);
    /**
     * Finds a pending request between two accounts regardless of which one sent it.
     * @param userA identifier of the first account
     * @param userB identifier of the second account
     * @return pending request in either direction, or empty when none exists
     */
    Optional<FriendRequest> findPendingBetween(String userA, String userB);
}
