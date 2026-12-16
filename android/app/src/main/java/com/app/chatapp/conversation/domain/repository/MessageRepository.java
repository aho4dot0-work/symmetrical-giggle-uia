package com.app.chatapp.conversation.domain.repository;

import com.app.chatapp.conversation.domain.model.Attachment;
import com.app.chatapp.conversation.domain.model.Message;
import java.io.File;
import java.util.List;

/**
 * Defines the message repository boundary used by the application.
 */
public interface MessageRepository {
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
     * Receives upload progress and the final asynchronous upload result.
     */
    interface UploadCallback<T> extends Callback<T> {
        /**
         * Reports the current upload percentage.
         *
         * @param progress current upload percentage
         */
        void onProgress(int progress);
    }

    /**
     * Loads a paginated message history.
     *
     * @param conversationId target conversation identifier
     *
     * @param page zero-based page index
     *
     * @param size maximum number of items
     *
     * @param callback receives the operation result or failure
     */
    void getMessages(String conversationId, int page, int size, Callback<List<Message>> callback);
    /**
     * Retrieves messages changed after a composite synchronization cursor.
     *
     * @param conversationId target conversation identifier
     * @param after timestamp boundary
     * @param afterId optional identifier boundary for messages sharing the timestamp
     * @param callback receives the operation result or failure
     */
    void syncMessages(
            String conversationId,
            String after,
            String afterId,
            Callback<List<Message>> callback);

    /**
     * Retrieves messages changed after a timestamp-only cursor for compatibility.
     *
     * @param conversationId target conversation identifier
     * @param after timestamp boundary
     * @param callback receives the operation result or failure
     */
    default void syncMessages(
            String conversationId, String after, Callback<List<Message>> callback) {
        syncMessages(conversationId, after, null, callback);
    }
    /**
     * Validates and maps a versioned WebSocket event.
     *
     * @param expectedConversationId conversation currently subscribed by the client
     *
     * @param eventJson serialized real-time event envelope
     *
     * @param callback receives the operation result or failure
     */
    void handleRealtimeEvent(String expectedConversationId, String eventJson, Callback<Message> callback);
    /**
     * Submits a message with the requested reply, attachment, and idempotency metadata.
     *
     * @param conversationId target conversation identifier
     *
     * @param content message text
     *
     * @param callback receives the operation result or failure
     */
    void sendMessage(String conversationId, String content, Callback<Message> callback);
    /**
     * Submits a message with the requested reply, attachment, and idempotency metadata.
     *
     * @param conversationId target conversation identifier
     *
     * @param content message text
     *
     * @param attachments optional uploaded attachments
     *
     * @param callback receives the operation result or failure
     */
    void sendMessage(String conversationId, String content, List<Attachment> attachments, Callback<Message> callback);
    /**
     * Submits a message with the requested reply, attachment, and idempotency metadata.
     *
     * @param conversationId target conversation identifier
     *
     * @param content message text
     *
     * @param replyToId optional replied-to message identifier
     *
     * @param callback receives the operation result or failure
     */
    void sendMessage(String conversationId, String content, String replyToId, Callback<Message> callback);
    /**
     * Submits a message with the requested reply, attachment, and idempotency metadata.
     *
     * @param conversationId target conversation identifier
     *
     * @param content message text
     *
     * @param attachments optional uploaded attachments
     *
     * @param clientMessageId stable client idempotency identifier
     *
     * @param callback receives the operation result or failure
     */
    void sendMessage(String conversationId, String content, List<Attachment> attachments, String clientMessageId, Callback<Message> callback);
    /**
     * Submits a message with the requested reply, attachment, and idempotency metadata.
     *
     * @param conversationId target conversation identifier
     *
     * @param content message text
     *
     * @param replyToId optional replied-to message identifier
     *
     * @param attachments optional uploaded attachments
     *
     * @param clientMessageId stable client idempotency identifier
     *
     * @param callback receives the operation result or failure
     */
    void sendMessage(String conversationId, String content, String replyToId, List<Attachment> attachments, String clientMessageId, Callback<Message> callback);
    /**
     * Uploads an attachment and reports transfer progress.
     *
     * @param file local wallpaper or attachment file
     *
     * @param callback receives the operation result or failure
     */
    void uploadAttachment(File file, UploadCallback<Attachment> callback);
    /**
     * Updates the text of an existing message.
     *
     * @param conversationId target conversation identifier
     *
     * @param messageId target message identifier
     *
     * @param content message text
     *
     * @param callback receives the operation result or failure
     */
    void editMessage(String conversationId, String messageId, String content, Callback<Message> callback);
    /**
     * Deletes an existing message.
     *
     * @param conversationId target conversation identifier
     *
     * @param messageId target message identifier
     *
     * @param callback receives the operation result or failure
     */
    void deleteMessage(String conversationId, String messageId, Callback<Void> callback);
    /**
     * Adds or replaces a reaction on a message.
     *
     * @param conversationId target conversation identifier
     *
     * @param messageId target message identifier
     *
     * @param reaction reaction value
     *
     * @param callback receives the operation result or failure
     */
    void addReaction(String conversationId, String messageId, String reaction, Callback<Void> callback);
    /**
     * Removes the current account's reaction from a message.
     *
     * @param conversationId target conversation identifier
     *
     * @param messageId target message identifier
     *
     * @param callback receives the operation result or failure
     */
    void removeReaction(String conversationId, String messageId, Callback<Void> callback);
}
