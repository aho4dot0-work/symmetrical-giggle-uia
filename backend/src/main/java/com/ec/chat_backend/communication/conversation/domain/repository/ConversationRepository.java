package com.ec.chat_backend.communication.conversation.domain.repository;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationPage;
import java.util.Optional;

/**
 * Persistence port for conversation aggregates and user-scoped conversation queries.
 */
public interface ConversationRepository {
    /**
     * Persists a conversation aggregate.
     * @param conversation conversation to save
     * @return saved conversation
     */
    Conversation save(Conversation conversation);
    /**
     * Looks up a conversation by its identifier.
     * @param id conversation identifier
     * @return conversation when present
     */
    Optional<Conversation> findById(String id);
    /**
     * Finds a conversation by the exact wallpaper URL stored in its metadata.
     *
     * @param wallpaperUrl persisted wallpaper retrieval URL
     * @return owning conversation when the URL is currently assigned
     */
    Optional<Conversation> findByWallpaperUrl(String wallpaperUrl);

    /**
     * Retrieves a page of conversations visible to the specified user.
     * @param userId account identifier
     * @param page zero-based page index
     * @param size maximum number of results
     * @return page of conversations and total-result metadata
     */
    ConversationPage findByUserId(String userId, int page, int size);
    /**
     * Retrieves a page of the user's conversations filtered by conversation type.
     * @param userId account identifier
     * @param type conversation type filter
     * @param page zero-based page index
     * @param size maximum number of results
     * @return page of matching conversations and total-result metadata
     */
    ConversationPage findByUserIdAndType(String userId, String type, int page, int size);
    /**
     * Finds a direct conversation shared by the two supplied accounts.
     * @param userId1 identifier of the first account
     * @param userId2 identifier of the second account
     * @return shared direct conversation when one exists
     */
    Optional<Conversation> findDirectConversation(String userId1, String userId2);
    /**
     * Deletes the conversation identified by the supplied id.
     * @param id conversation identifier
     */
    void delete(String id);
}
