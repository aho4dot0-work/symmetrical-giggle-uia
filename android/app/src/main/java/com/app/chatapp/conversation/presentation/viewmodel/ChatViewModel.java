package com.app.chatapp.conversation.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.model.Message;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.conversation.infrastructure.realtime.ConversationRealtimeClient;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatViewModel extends ViewModel {
    /**
     * Message API boundary used to load, mutate, and reconcile conversation messages.
     */
    private final MessageRepository messageRepository;
    /**
     * Conversation metadata and wallpaper API boundary.
     */
    private final ConversationRepository conversationRepository;
    /**
     * Current-account identity and access-token lifecycle boundary.
     */
    private final AuthRepository authRepository;
    /**
     * Authenticated WebSocket transport for the active conversation.
     */
    private final ConversationRealtimeClient realtimeClient;
    /**
     * Background executor for access-token refresh work triggered by socket failures.
     */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /**
     * Observable, newest-first list of messages currently displayed.
     */
    private final MutableLiveData<List<Message>> messages = new MutableLiveData<>(new java.util.ArrayList<>());
    /**
     * Observable indicator for foreground conversation operations.
     */
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    /**
     * Observable user-facing error message for the latest failed operation.
     */
    private final MutableLiveData<String> error = new MutableLiveData<>();
    /**
     * Observable identifier of the authenticated account.
     */
    private final MutableLiveData<String> currentUserId = new MutableLiveData<>();
    /**
     * Observable result of the most recently sent message.
     */
    private final MutableLiveData<Message> sentMessage = new MutableLiveData<>();
    /**
     * Observable metadata for the active conversation.
     */
    private final MutableLiveData<Conversation> conversationData = new MutableLiveData<>();
    /**
     * Observable wallpaper URL for the active conversation.
     */
    private final MutableLiveData<String> wallpaperUrl = new MutableLiveData<>();
    /**
     * Observable message selected as the reply target.
     */
    private final MutableLiveData<Message> replyToMessage = new MutableLiveData<>();

    /** Conversation currently displayed by the chat screen. */
    private String activeConversationId;

    /** Conversation whose current message list was loaded successfully from REST. */
    private String loadedMessagesConversationId;

    /** Conversation currently subscribed through the WebSocket transport. */
    private String realtimeConversationId;

    /** Whether the current WebSocket subscription is active. */
    private boolean isRealtimeActive;

    /**
     * Creates the chat view model and its real-time conversation transport.
     * @param messageRepository message API and event payload mapper
     * @param conversationRepository conversation metadata repository
     * @param authRepository current account and token refresh boundary
     * @param realtimeClient authenticated WebSocket client
     */
    public ChatViewModel(MessageRepository messageRepository, ConversationRepository conversationRepository, AuthRepository authRepository, ConversationRealtimeClient realtimeClient) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.authRepository = authRepository;
        this.realtimeClient = realtimeClient;
        loadCurrentUserId();
    }

    /**
     * Returns the observable message list.
     */
    public LiveData<List<Message>> getMessages() { return messages; }
    /**
     * Returns the observable foreground loading state.
     */
    public LiveData<Boolean> getLoading() { return loading; }
    /**
     * Returns the observable latest error.
     */
    public LiveData<String> getError() { return error; }
    /**
     * Returns the observable authenticated account identifier.
     */
    public LiveData<String> getCurrentUserId() { return currentUserId; }
    /**
     * Returns the observable most recently sent message.
     */
    public LiveData<Message> getSentMessage() { return sentMessage; }
    /**
     * Returns the observable conversation metadata.
     */
    public MutableLiveData<Conversation> getConversation() { return conversationData; }
    /**
     * Returns the observable conversation wallpaper URL.
     */
    public LiveData<String> getWallpaperUrl() { return wallpaperUrl; }
    /**
     * Returns the observable reply target.
     */
    public LiveData<Message> getReplyToMessage() { return replyToMessage; }

    /**
     * Sets the message that the next send operation should quote.
     */
    public void setReplyToMessage(Message message) {
        replyToMessage.postValue(message);
    }

    /**
     * Clears the current reply target.
     */
    public void cancelReply() {
        replyToMessage.postValue(null);
    }

    /**
     * Loads the current account identifier from the authentication repository.
     */
    private void loadCurrentUserId() {
        String userId = authRepository.getCurrentUserId();
        currentUserId.postValue(userId);
    }

    /**
     * Loads conversation metadata and updates the foreground loading state.
     */
    public void loadConversation(String conversationId) {
        loading.setValue(true);
        loadConversationMetadata(conversationId, false);
    }

    /**
     * Refreshes conversation metadata, optionally without changing loading or error indicators.
     *
     * @param conversationId conversation to load
     * @param silent whether foreground loading and error state should remain unchanged
     */
    private void loadConversationMetadata(String conversationId, boolean silent) {
        conversationRepository.getConversation(conversationId, new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                conversationData.postValue(result);
                wallpaperUrl.postValue(result.getWallpaperUrl());
                if (!silent) {
                    loading.postValue(false);
                }
                
                if (conversationId.equals(realtimeConversationId) && shouldStopRealtime(result)) {
                    stopRealtime();
                }
            }

            @Override
            public void onError(Throwable error) {
                if (!silent) {
                    ChatViewModel.this.error.postValue(error.getMessage());
                    loading.postValue(false);
                }
            }
        });
    }

    /**
     * Loads a page of messages from REST; the silent overload avoids foreground loading changes.
     *
     * @param conversationId conversation whose messages are requested
     */
    public void loadMessages(String conversationId) {
        loadMessages(conversationId, false);
    }

    /**
     * Loads a page of messages from REST; the silent overload avoids foreground loading changes.
     *
     * @param conversationId conversation whose messages are requested
     * @param silent whether foreground loading and error state should remain unchanged
     */
    private void loadMessages(String conversationId, boolean silent) {
        if (!conversationId.equals(activeConversationId)) {
            loadedMessagesConversationId = null;
        }
        this.activeConversationId = conversationId;
        if (!silent) {
            loading.setValue(true);
            error.setValue(null);
        }
        messageRepository.getMessages(conversationId, 0, 50, new MessageRepository.Callback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> result) {
                if (!conversationId.equals(activeConversationId)) return;
                loadedMessagesConversationId = conversationId;
                messages.postValue(result);
                if (!silent) {
                    loading.postValue(false);
                }
            }

            @Override
            public void onError(Throwable t) {
                if (!silent) {
                    error.postValue(t.getMessage());
                    loading.postValue(false);
                }
            }
        });
    }

    /**
     * Opens the conversation WebSocket and reconciles recent messages after every
     * successful connection. REST remains the source of truth for recovery.
     * @param conversationId active conversation identifier
     */
    public void startRealtime(String conversationId) {
        if (conversationId == null || conversationId.trim().isEmpty()) return;
        if (isRealtimeActive && conversationId.equals(realtimeConversationId)) return;
        realtimeClient.disconnect();
        if (!conversationId.equals(activeConversationId)) {
            loadedMessagesConversationId = null;
        }
        activeConversationId = conversationId;
        realtimeConversationId = conversationId;
        isRealtimeActive = true;
        realtimeClient.connect(conversationId, new ConversationRealtimeClient.Listener() {
            @Override
            public void onConnected() {
                if (!isRealtimeActive || !conversationId.equals(realtimeConversationId)) return;
                loadConversationMetadata(conversationId, true);
                reconcileRecentMessages(conversationId);
            }
            @Override
            public void onEvent(String eventJson) {
                if (!isRealtimeActive || !conversationId.equals(realtimeConversationId)) return;
                messageRepository.handleRealtimeEvent(conversationId, eventJson, new MessageRepository.Callback<Message>() {
                    @Override
                    public void onSuccess(Message result) {
                        if (isRealtimeActive && conversationId.equals(realtimeConversationId)) {
                            messages.postValue(mergeMessages(messages.getValue(), java.util.Collections.singletonList(result)));
                        }
                    }
                    @Override
                    public void onError(Throwable eventError) {
                        // Unknown event versions are ignored; REST reconciliation remains the recovery path.
                    }
                });
            }
            @Override
            public void onDisconnected() {
                // The client reconnects automatically and reconciles after the next handshake.
            }
            @Override
            public void onFailure(Throwable connectionError, int responseCode) {
                if (responseCode == 401) {
                    executor.execute(() -> {
                        try {
                            authRepository.refreshAccessToken();
                        } catch (Exception refreshError) {
                            // The next reconnect retries with the latest locally stored token.
                        }
                    });
                }
                // Transient connection errors are handled by the client's bounded backoff.
            }
        });
    }

    /** Closes the active conversation transport when the chat screen is no longer visible. */
    public void stopRealtime() {
        isRealtimeActive = false;
        realtimeConversationId = null;
        realtimeClient.disconnect();
    }

    /**
     * Reconciles messages missed while the socket was offline using the latest persisted cursor.
     * Falls back to the newest history page when no persisted cursor is available.
     *
     * @param conversationId active conversation identifier
     */
    private void reconcileRecentMessages(String conversationId) {
        Message cursor = findLatestPersistedMessage(conversationId);
        if (cursor == null) {
            loadRecentMessages(conversationId);
            return;
        }

        String after = java.time.Instant.ofEpochMilli(cursor.getCreatedAt()).toString();
        messageRepository.syncMessages(
                conversationId, after, cursor.getId(), new MessageRepository.Callback<List<Message>>() {
                    @Override
                    public void onSuccess(List<Message> result) {
                        if (isRealtimeActive && conversationId.equals(realtimeConversationId)) {
                            loadedMessagesConversationId = conversationId;
                            messages.postValue(mergeMessages(messages.getValue(), result));
                        }
                    }

                    @Override
                    public void onError(Throwable reconciliationError) {
                        loadRecentMessages(conversationId);
                    }
                });
    }

    /**
     * Finds the greatest persisted message cursor for the currently loaded conversation.
     * Optimistic messages are excluded because they do not have a server identifier.
     *
     * @param conversationId conversation whose messages are currently displayed
     * @return latest persisted message, or null when the conversation has no loaded cursor
     */
    private Message findLatestPersistedMessage(String conversationId) {
        if (!conversationId.equals(loadedMessagesConversationId)) return null;
        List<Message> current = messages.getValue();
        if (current == null) return null;

        Message latest = null;
        for (Message candidate : current) {
            if (candidate == null || candidate.getId() == null || candidate.getId().startsWith("temp-")) {
                continue;
            }
            if (latest == null
                    || candidate.getCreatedAt() > latest.getCreatedAt()
                    || (candidate.getCreatedAt() == latest.getCreatedAt()
                    && candidate.getId().compareTo(latest.getId()) > 0)) {
                latest = candidate;
            }
        }
        return latest;
    }

    /** Loads the newest history page when incremental synchronization has no usable cursor. */
    private void loadRecentMessages(String conversationId) {
        messageRepository.getMessages(conversationId, 0, 50, new MessageRepository.Callback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> result) {
                if (isRealtimeActive && conversationId.equals(realtimeConversationId)) {
                    loadedMessagesConversationId = conversationId;
                    messages.postValue(mergeMessages(messages.getValue(), result));
                }
            }

            @Override
            public void onError(Throwable reconciliationError) {
                // Keep the socket alive; the next reconnect performs another reconciliation.
            }
        });
    }
    /**
     * Determines whether the current account has lost access to a direct conversation.
     *
     * @param conversation latest conversation metadata
     * @return true when the current user's direct-conversation participant is deleted
     */
    private boolean shouldStopRealtime(Conversation conversation) {
        if (conversation == null) return false;
        if ("DIRECT".equals(conversation.getType())) {
            String myId = authRepository.getCurrentUserId();
            if (conversation.getParticipants() != null) {
                for (Conversation.Participant p : conversation.getParticipants()) {
                    if (!p.getUserId().equals(myId)) {
                        return "DELETED".equals(p.getStatus());
                    }
                }
            }
        }
        return false;
    }

    /**
     * Creates and sends a text message, including an optimistic local representation.
     *
     * @param conversationId destination conversation
     * @param content message text
     */
    public void sendMessage(String conversationId, String content) {
        sendMessage(conversationId, content, null);
    }

    /**
     * Creates and sends a text message, including an optimistic local representation.
     *
     * @param conversationId destination conversation
     * @param content message text
     * @param attachments optional attachments to send
     */
    public void sendMessage(String conversationId, String content, java.util.List<com.app.chatapp.conversation.domain.model.Attachment> attachments) {
        String clientMessageId = java.util.UUID.randomUUID().toString();
        String currentUserId = authRepository.getCurrentUserId();
        Message replyingTo = replyToMessage.getValue();
        String replyToId = replyingTo != null ? replyingTo.getId() : null;

        // Create temporary message for immediate display
        Message tempMessage = new Message(
                "temp-" + clientMessageId,
                content,
                currentUserId,
                clientMessageId,
                System.currentTimeMillis(),
                "SENDING",
                null,
                null,
                replyToId,
                replyingTo,
                attachments,
                null
        );

        // Add to local list immediately
        java.util.List<Message> currentList = messages.getValue();
        messages.postValue(mergeMessages(currentList, java.util.Collections.singletonList(tempMessage)));
        
        // Clear reply state
        cancelReply();

        messageRepository.sendMessage(conversationId, content, replyToId, attachments, clientMessageId, new MessageRepository.Callback<Message>() {
            @Override
            public void onSuccess(Message result) {
                sentMessage.postValue(result);
                // Merge the new message into the list locally, it will replace the temp one
                java.util.List<Message> current = messages.getValue();
                messages.postValue(mergeMessages(current, java.util.Collections.singletonList(result)));
            }

            @Override
            public void onError(Throwable t) {
                // Update temp message to show error
                updateTempMessageProgress(clientMessageId, 0, false, t);
                error.postValue(t.getMessage());
            }
        });
    }

    /**
     * Uploads an attachment and updates the optimistic message with progress and final state.
     *
     * @param conversationId destination conversation
     * @param file local attachment file
     * @param originalFileName display name of the attachment
     * @param type attachment media category
     */
    public void uploadAttachment(String conversationId, java.io.File file, String originalFileName, com.app.chatapp.conversation.domain.model.Attachment.Type type) {
        String clientMessageId = java.util.UUID.randomUUID().toString();
        String currentUserId = authRepository.getCurrentUserId();
        
        // Create temporary attachment
        com.app.chatapp.conversation.domain.model.Attachment tempAttachment = new com.app.chatapp.conversation.domain.model.Attachment(
                "temp-att-" + System.currentTimeMillis(),
                type,
                com.app.chatapp.core.utils.FileUtils.getMimeType(file),
                file.getAbsolutePath(), // local path for preview
                file.getAbsolutePath(),
                originalFileName,
                file.length()
        );

        // Create temporary message
        Message tempMessage = new Message(
                "temp-" + clientMessageId,
                "",
                currentUserId,
                clientMessageId,
                System.currentTimeMillis(),
                "UPLOADING",
                null,
                null,
                null,
                null,
                java.util.Collections.singletonList(tempAttachment),
                null
        );
        tempMessage.setUploading(true);
        tempMessage.setUploadProgress(0);

        // Add to local list
        java.util.List<Message> currentList = messages.getValue();
        java.util.List<Message> updatedList = mergeMessages(currentList, java.util.Collections.singletonList(tempMessage));
        messages.postValue(updatedList);

        messageRepository.uploadAttachment(file, new MessageRepository.UploadCallback<com.app.chatapp.conversation.domain.model.Attachment>() {
            @Override
            public void onProgress(int progress) {
                updateTempMessageProgress(clientMessageId, progress, true, null);
            }

            @Override
            public void onSuccess(com.app.chatapp.conversation.domain.model.Attachment result) {
                // Attach the original filename to the result for consistency
                com.app.chatapp.conversation.domain.model.Attachment finalAttachment = new com.app.chatapp.conversation.domain.model.Attachment(
                        result.getId(), result.getType(), result.getMediaType(), result.getUrl(),
                        result.getThumbnailUrl(), originalFileName, result.getFileSize()
                );
                
                messageRepository.sendMessage(conversationId, "", null, java.util.Collections.singletonList(finalAttachment), clientMessageId, new MessageRepository.Callback<Message>() {
                    @Override
                    public void onSuccess(Message result) {
                        // Real message arrived, merge will deduplicate by clientMessageId
                        java.util.List<Message> current = messages.getValue();
                        messages.postValue(mergeMessages(current, java.util.Collections.singletonList(result)));
                    }

                    @Override
                    public void onError(Throwable t) {
                        updateTempMessageProgress(clientMessageId, 100, false, t);
                    }
                });
            }

            @Override
            public void onError(Throwable error) {
                updateTempMessageProgress(clientMessageId, 0, false, error);
            }
        });
    }

    /**
     * Updates the local optimistic message's upload progress or failure state.
     */
    private void updateTempMessageProgress(String clientMessageId, int progress, boolean isUploading, Throwable error) {
        java.util.List<Message> currentList = messages.getValue();
        if (currentList == null) return;

        java.util.List<Message> newList = new java.util.ArrayList<>();
        for (Message m : currentList) {
            if (clientMessageId.equals(m.getClientMessageId()) && m.getId().startsWith("temp-")) {
                newList.add(new Message(
                        m.getId(), m.getContent(), m.getSenderId(), m.getClientMessageId(),
                        m.getCreatedAt(), m.getStatus(), m.getEditedAt(), m.getDeletedAt(),
                        m.getReplyToId(), m.getReplyTo(), m.getAttachments(), m.getReactions(), progress, isUploading, error
                ));
            } else {
                newList.add(m);
            }
        }
        messages.postValue(newList);
    }

    /**
     * Retries uploading an attachment for a previously failed optimistic message.
     *
     * @param conversationId destination conversation
     * @param message failed optimistic message
     */
    public void retryUpload(String conversationId, Message message) {
        if (message.getAttachments() == null || message.getAttachments().isEmpty()) return;
        com.app.chatapp.conversation.domain.model.Attachment att = message.getAttachments().get(0);
        java.io.File file = new java.io.File(att.getUrl());
        if (file.exists()) {
            // Remove the failed message first or just reuse it
            message.setUploadError(null);
            message.setUploading(true);
            message.setUploadProgress(0);
            messages.postValue(messages.getValue());
            
            uploadAttachment(conversationId, file, att.getFileName(), att.getType());
            // Need to remove the old failed message from the list
            deleteLocalMessage(message.getId());
        }
    }

    /**
     * Removes an optimistic or locally displayed message by identifier.
     *
     * @param messageId local message identifier
     */
    public void deleteLocalMessage(String messageId) {
        java.util.List<Message> currentList = messages.getValue();
        if (currentList != null) {
            java.util.List<Message> newList = new java.util.ArrayList<>();
            for (Message m : currentList) {
                if (!m.getId().equals(messageId)) {
                    newList.add(m);
                }
            }
            messages.postValue(newList);
        }
    }

    /**
     * Edits a persisted message and merges the server representation into the displayed list.
     *
     * @param conversationId destination conversation
     * @param messageId message to edit
     * @param newContent replacement message text
     */
    public void editMessage(String conversationId, String messageId, String newContent) {
        messageRepository.editMessage(conversationId, messageId, newContent, new MessageRepository.Callback<Message>() {
            @Override
            public void onSuccess(Message result) {
                java.util.List<Message> currentList = messages.getValue();
                java.util.List<Message> updatedList = mergeMessages(currentList, java.util.Collections.singletonList(result));
                messages.postValue(updatedList);
            }

            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to edit message: " + t.getMessage());
            }
        });
    }

    /**
     * Deletes a persisted message and updates its local tombstone representation.
     *
     * @param conversationId destination conversation
     * @param messageId message to delete
     */
    public void deleteMessage(String conversationId, String messageId) {
        messageRepository.deleteMessage(conversationId, messageId, new MessageRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                java.util.List<Message> currentList = messages.getValue();
                if (currentList != null) {
                    java.util.List<Message> updatedList = new java.util.ArrayList<>();
                    for (Message m : currentList) {
                        if (m.getId().equals(messageId)) {
                            updatedList.add(new Message(
                                    m.getId(),
                                    "This message was deleted",
                                    m.getSenderId(),
                                    m.getClientMessageId(),
                                    m.getCreatedAt(),
                                    m.getStatus(),
                                    m.getEditedAt(),
                                    System.currentTimeMillis(),
                                    m.getReplyToId(),
                                    m.getReplyTo(),
                                    null,
                                    null
                            ));
                        } else {
                            updatedList.add(m);
                        }
                    }
                    messages.postValue(updatedList);
                }
            }

            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to delete message: " + t.getMessage());
            }
        });
    }

    /**
     * Uploads and applies a conversation wallpaper.
     *
     * @param conversationId destination conversation
     * @param file local wallpaper image
     */
    public void uploadWallpaper(String conversationId, java.io.File file) {
        loading.setValue(true);
        conversationRepository.uploadWallpaper(conversationId, file, new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                conversationData.postValue(result);
                wallpaperUrl.postValue(result.getWallpaperUrl());
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable error) {
                ChatViewModel.this.error.postValue("Failed to upload wallpaper: " + error.getMessage());
                loading.postValue(false);
            }
        });
    }

    /**
     * Adds or replaces the current user's reaction using an optimistic local update.
     *
     * @param conversationId destination conversation
     * @param messageId target message
     * @param reaction reaction value
     */
    public void addReaction(String conversationId, String messageId, String reaction) {
        String myId = authRepository.getCurrentUserId();
        if (myId == null) return;

        // Optimistic update
        updateLocalMessageReaction(messageId, reaction, myId, true);

        messageRepository.addReaction(conversationId, messageId, reaction, new MessageRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
            }
            @Override
            public void onError(Throwable error) {
                ChatViewModel.this.error.postValue("Failed to add reaction: " + error.getMessage());
            }
        });
    }

    /**
     * Removes the current user's reaction using an optimistic local update.
     *
     * @param conversationId destination conversation
     * @param messageId target message
     */
    public void removeReaction(String conversationId, String messageId) {
        String myId = authRepository.getCurrentUserId();
        if (myId == null) return;

        // Optimistic update
        updateLocalMessageReaction(messageId, null, myId, false);

        messageRepository.removeReaction(conversationId, messageId, new MessageRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
            }
            @Override
            public void onError(Throwable error) {
                ChatViewModel.this.error.postValue("Failed to remove reaction: " + error.getMessage());
            }
        });
    }

    /**
     * Applies a reaction change to the local message snapshot.
     *
     * @param messageId target message
     * @param reaction reaction value, or null when removing
     * @param userId account whose reaction changes
     * @param isAdd whether the reaction should be added
     */
    private void updateLocalMessageReaction(String messageId, String reaction, String userId, boolean isAdd) {
        java.util.List<Message> currentList = messages.getValue();
        if (currentList == null) return;

        java.util.List<Message> newList = new java.util.ArrayList<>();
        for (Message m : currentList) {
            if (m.getId().equals(messageId)) {
                java.util.List<com.app.chatapp.conversation.domain.model.Reaction> reactions = m.getReactions();
                java.util.List<com.app.chatapp.conversation.domain.model.Reaction> updatedReactions = new java.util.ArrayList<>();
                if (reactions != null) updatedReactions.addAll(reactions);

                updatedReactions.removeIf(r -> r.getUserId().equals(userId));

                if (isAdd) {
                    updatedReactions.add(new com.app.chatapp.conversation.domain.model.Reaction(userId, reaction, System.currentTimeMillis()));
                }

                newList.add(new Message(
                        m.getId(), m.getContent(), m.getSenderId(), m.getClientMessageId(),
                        m.getCreatedAt(), m.getStatus(), m.getEditedAt(), m.getDeletedAt(),
                        m.getReplyToId(), m.getReplyTo(), m.getAttachments(), updatedReactions
                ));
            } else {
                newList.add(m);
            }
        }
        messages.postValue(newList);
    }

    @Override
    /**
     * Stops transport and background work when the ViewModel is permanently destroyed.
     */
    protected void onCleared() {
        super.onCleared();
        stopRealtime();
        realtimeClient.shutdown();
        executor.shutdownNow();
    }

    /**
     * Merges REST, realtime, and optimistic messages while deduplicating server and client identifiers.
     *
     * @param existing currently displayed messages
     * @param newOnes incoming REST or realtime messages
     * @return merged newest-first list without duplicate message identities
     */
    private List<Message> mergeMessages(List<Message> existing, List<Message> newOnes) {
        java.util.Map<String, Message> idMap = new java.util.LinkedHashMap<>();
        java.util.Map<String, Message> clientMsgIdMap = new java.util.HashMap<>();
        
        java.util.List<Message> all = new java.util.ArrayList<>();
        if (existing != null) all.addAll(existing);
        if (newOnes != null) all.addAll(newOnes);
        
        java.util.Collections.sort(all, (m1, m2) -> Long.compare(m1.getCreatedAt(), m2.getCreatedAt()));

        for (Message m : all) {
            if (!m.getId().startsWith("temp-") && m.getClientMessageId() != null) {
                Message temp = clientMsgIdMap.get(m.getClientMessageId());
                if (temp != null && temp.getId().startsWith("temp-")) {
                    idMap.remove(temp.getId());
                }
            }
            
            idMap.put(m.getId(), m);
            if (m.getClientMessageId() != null) {
                clientMsgIdMap.put(m.getClientMessageId(), m);
            }
        }
        
        java.util.List<Message> merged = new java.util.ArrayList<>(idMap.values());
        java.util.Collections.sort(merged, (m1, m2) -> 
            Long.compare(m2.getCreatedAt(), m1.getCreatedAt()));
            
        return merged;
    }

    /**
     * Creates ChatViewModel instances with the application's conversation dependencies.
     */
    public static class Factory implements ViewModelProvider.Factory {
        /**
         * Message API boundary used to load, mutate, and reconcile conversation messages.
         */
        private final MessageRepository messageRepository;
        /**
         * Conversation metadata and wallpaper API boundary.
         */
        private final ConversationRepository conversationRepository;
        /**
         * Current-account identity and access-token lifecycle boundary.
         */
        private final AuthRepository authRepository;
        /**
         * Authenticated WebSocket transport for the active conversation.
         */
        private final ConversationRealtimeClient realtimeClient;

        /**
         * Creates a factory with the dependencies required by each chat view model.
         *
         * @param messageRepository message API boundary
         * @param conversationRepository conversation metadata API boundary
         * @param authRepository authentication and token lifecycle boundary
         * @param realtimeClient authenticated WebSocket transport
         */
        public Factory(
                MessageRepository messageRepository,
                ConversationRepository conversationRepository,
                AuthRepository authRepository,
                ConversationRealtimeClient realtimeClient) {
            this.messageRepository = messageRepository;
            this.conversationRepository = conversationRepository;
            this.authRepository = authRepository;
            this.realtimeClient = realtimeClient;
        }

        /**
         * Creates a ChatViewModel for the requested ViewModel class.
         *
         * @param modelClass requested ViewModel class
         * @param <T> ViewModel subtype
         * @return initialized ViewModel instance
         */
        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ChatViewModel(messageRepository, conversationRepository, authRepository, realtimeClient);
        }
    }
}
