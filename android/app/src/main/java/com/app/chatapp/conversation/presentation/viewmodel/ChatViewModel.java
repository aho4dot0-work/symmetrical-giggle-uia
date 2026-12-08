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
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final AuthRepository authRepository;
    private final ConversationRealtimeClient realtimeClient;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<Message>> messages = new MutableLiveData<>(new java.util.ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> currentUserId = new MutableLiveData<>();
    private final MutableLiveData<Message> sentMessage = new MutableLiveData<>();
    private final MutableLiveData<Conversation> conversationData = new MutableLiveData<>();
    private final MutableLiveData<String> wallpaperUrl = new MutableLiveData<>();
    private final MutableLiveData<Message> replyToMessage = new MutableLiveData<>();

    private String activeConversationId;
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

    public LiveData<List<Message>> getMessages() { return messages; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<String> getCurrentUserId() { return currentUserId; }
    public LiveData<Message> getSentMessage() { return sentMessage; }
    public MutableLiveData<Conversation> getConversation() { return conversationData; }
    public LiveData<String> getWallpaperUrl() { return wallpaperUrl; }
    public LiveData<Message> getReplyToMessage() { return replyToMessage; }

    public void setReplyToMessage(Message message) {
        replyToMessage.postValue(message);
    }

    public void cancelReply() {
        replyToMessage.postValue(null);
    }

    private void loadCurrentUserId() {
        String userId = authRepository.getCurrentUserId();
        currentUserId.postValue(userId);
    }

    public void loadConversation(String conversationId) {
        loading.setValue(true);
        loadConversationMetadata(conversationId, false);
    }

    private void loadConversationMetadata(String conversationId, boolean silent) {
        conversationRepository.getConversation(conversationId, new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                conversationData.postValue(result);
                wallpaperUrl.postValue(result.getWallpaperUrl());
                if (!silent) {
                    loading.postValue(false);
                }
                
                if (shouldStopRealtime(result)) {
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

    public void loadMessages(String conversationId) {
        loadMessages(conversationId, false);
    }

    private void loadMessages(String conversationId, boolean silent) {
        this.activeConversationId = conversationId;
        if (!silent) {
            loading.setValue(true);
            error.setValue(null);
        }
        messageRepository.getMessages(conversationId, 0, 50, new MessageRepository.Callback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> result) {
                messages.postValue(mergeMessages(messages.getValue(), result));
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
        if (conversationId == null || conversationId.isBlank()) return;
        if (isRealtimeActive && conversationId.equals(activeConversationId)) return;
        realtimeClient.disconnect();
        activeConversationId = conversationId;
        isRealtimeActive = true;
        realtimeClient.connect(conversationId, new ConversationRealtimeClient.Listener() {
            @Override
            public void onConnected() {
                if (!isRealtimeActive || !conversationId.equals(activeConversationId)) return;
                loadConversationMetadata(conversationId, true);
                reconcileRecentMessages(conversationId);
            }
            @Override
            public void onEvent(String eventJson) {
                if (!isRealtimeActive || !conversationId.equals(activeConversationId)) return;
                messageRepository.handleRealtimeEvent(eventJson, new MessageRepository.Callback<Message>() {
                    @Override
                    public void onSuccess(Message result) {
                        if (isRealtimeActive && conversationId.equals(activeConversationId)) {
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
        realtimeClient.disconnect();
    }

    /** Reloads the latest REST page to recover events missed while the socket was offline. */
    private void reconcileRecentMessages(String conversationId) {
        messageRepository.getMessages(conversationId, 0, 50, new MessageRepository.Callback<List<Message>>() {
            @Override
            public void onSuccess(List<Message> result) {
                if (isRealtimeActive && conversationId.equals(activeConversationId)) {
                    messages.postValue(mergeMessages(messages.getValue(), result));
                }
            }
            @Override
            public void onError(Throwable reconciliationError) {
                // Keep the socket alive; the next reconnect performs another reconciliation.
            }
        });
    }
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

    public void sendMessage(String conversationId, String content) {
        sendMessage(conversationId, content, null);
    }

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
    protected void onCleared() {
        super.onCleared();
        stopRealtime();
        realtimeClient.shutdown();
        executor.shutdownNow();
    }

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

    public static class Factory implements ViewModelProvider.Factory {
        private final MessageRepository messageRepository;
        private final ConversationRepository conversationRepository;
        private final AuthRepository authRepository;
        private final ConversationRealtimeClient realtimeClient;

        public Factory(MessageRepository messageRepository, ConversationRepository conversationRepository, AuthRepository authRepository, ConversationRealtimeClient realtimeClient) {
            this.messageRepository = messageRepository;
            this.conversationRepository = conversationRepository;
            this.authRepository = authRepository;
            this.realtimeClient = realtimeClient;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ChatViewModel(messageRepository, conversationRepository, authRepository, realtimeClient);
        }
    }
}
