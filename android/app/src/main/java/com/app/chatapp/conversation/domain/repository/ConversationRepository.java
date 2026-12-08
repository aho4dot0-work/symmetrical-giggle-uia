package com.app.chatapp.conversation.domain.repository;

import com.app.chatapp.conversation.domain.model.Conversation;
import java.util.List;

/**
 * Defines the conversation repository boundary used by the application.
 */
public interface ConversationRepository {
    /**
     * Receives the result of an asynchronous repository operation.
     */
    interface Callback<T> {
        /**
         * Delivers a successful repository result.
         *
         * @param result successful operation result
         */
        void onSuccess(T result);
        /**
         * Delivers a repository operation failure.
         *
         * @param error operation failure
         */
        void onError(Throwable error);
    }
    /**
     * Retrieves a paginated list of conversations, optionally filtered by type.
     *
     * @param page zero-based page index
     *
     * @param size maximum number of items
     *
     * @param type optional conversation category filter
     *
     * @param callback receives the operation result or failure
     */
    void getConversations(int page, int size, String type, Callback<List<Conversation>> callback);

    /**
     * Creates a direct conversation with another account.
     *
     * @param userId account identifier for the direct conversation
     *
     * @param callback receives the operation result or failure
     */
    void createDirectConversation(String userId, Callback<Conversation> callback);

    /**
     * Looks up an existing direct conversation with another account.
     *
     * @param userId account identifier for the direct conversation
     *
     * @param callback receives the operation result or failure
     */
    void checkDirectConversation(String userId, Callback<Conversation> callback);

    /**
     * Retrieves metadata for a single conversation.
     *
     * @param conversationId target conversation identifier
     *
     * @param callback receives the operation result or failure
     */
    void getConversation(String conversationId, Callback<Conversation> callback);

    /**
     * Uploads and applies a conversation wallpaper.
     *
     * @param conversationId target conversation identifier
     *
     * @param file local wallpaper or attachment file
     *
     * @param callback receives the operation result or failure
     */
    void uploadWallpaper(String conversationId, java.io.File file, Callback<Conversation> callback);
}
