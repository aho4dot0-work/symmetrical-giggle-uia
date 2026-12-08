package com.app.chatapp.conversation.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import java.util.List;

/**
 * Coordinates message forwarding workflows.
 */
public class ForwardViewModel extends ViewModel {
    /**
     * Friend and relationship data access boundary.
     */
    private final SocialRepository socialRepository;
    /**
     * Conversation data access boundary.
     */
    private final ConversationRepository conversationRepository;
    /**
     * Message data access boundary.
     */
    private final MessageRepository messageRepository;

    /**
     * Observable list of available chats.
     */
    private final MutableLiveData<List<Conversation>> chats = new MutableLiveData<>();
    /**
     * Observable list of friends.
     */
    private final MutableLiveData<List<Friend>> friends = new MutableLiveData<>();
    /**
     * Observable foreground loading state.
     */
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    /**
     * Observable latest operation error.
     */
    private final MutableLiveData<String> error = new MutableLiveData<>();
    /**
     * One-shot navigation target for the chat screen.
     */
    private final MutableLiveData<Conversation> navigateToChat = new MutableLiveData<>();

    /**
     * Creates a forwardviewmodel instance.
     *
     * @param socialRepository social repository dependency
     *
     * @param conversationRepository conversation repository dependency
     *
     * @param messageRepository message repository dependency
     */
    public ForwardViewModel(SocialRepository socialRepository, ConversationRepository conversationRepository, MessageRepository messageRepository) {
        this.socialRepository = socialRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    /**
     * Returns the observable chat list.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<List<Conversation>> getChats() { return chats; }
    /**
     * Returns the observable friend list.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<List<Friend>> getFriends() { return friends; }
    /**
     * Returns the observable loading state.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<Boolean> getLoading() { return loading; }
    /**
     * Returns the observable latest error.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<String> getError() { return error; }
    /**
     * Returns the pending navigation target.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<Conversation> getNavigateToChat() { return navigateToChat; }

    /**
     * Loads the first page of conversations for forwarding.
     */
    public void loadChats() {
        loading.setValue(true);
        conversationRepository.getConversations(0, 50, null, new ConversationRepository.Callback<List<Conversation>>() {
            @Override
            public void onSuccess(List<Conversation> result) {
                chats.postValue(result);
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable error) {
                ForwardViewModel.this.error.postValue(error.getMessage());
                loading.postValue(false);
            }
        });
    }

    /**
     * Loads the current account's friends.
     */
    public void loadFriends() {
        loading.setValue(true);
        socialRepository.getFriends(0, 100, new SocialRepository.Callback<List<Friend>>() {
            @Override
            public void onSuccess(List<Friend> result, long total) {
                friends.postValue(result);
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable t) {
                error.postValue(t.getMessage());
                loading.postValue(false);
            }
        });
    }

    /**
     * Forwards a message to an existing conversation.
     *
     * @param conversation destination conversation
     *
     * @param content message content to forward
     *
     * @param attachments attachments to forward
     *
     * @param messageId source message identifier
     */
    public void forwardToConversation(Conversation conversation, String content, List<com.app.chatapp.conversation.domain.model.Attachment> attachments, String messageId) {
        loading.setValue(true);
        messageRepository.sendMessage(conversation.getId(), content, null, attachments, "fwd-" + System.currentTimeMillis(), new MessageRepository.Callback<com.app.chatapp.conversation.domain.model.Message>() {
            @Override
            public void onSuccess(com.app.chatapp.conversation.domain.model.Message result) {
                loading.postValue(false);
                navigateToChat.postValue(conversation);
            }

            @Override
            public void onError(Throwable error) {
                ForwardViewModel.this.error.postValue(error.getMessage());
                loading.postValue(false);
            }
        });
    }

    /**
     * Finds or creates a direct conversation, then forwards the message.
     *
     * @param friend friend who will receive the forwarded message
     *
     * @param content message content to forward
     *
     * @param attachments attachments to forward
     *
     * @param messageId source message identifier
     */
    public void forwardToFriend(Friend friend, String content, List<com.app.chatapp.conversation.domain.model.Attachment> attachments, String messageId) {
        loading.setValue(true);
        conversationRepository.checkDirectConversation(friend.getUserId(), new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                if (result != null) {
                    forwardToConversation(result, content, attachments, messageId);
                } else {
                    conversationRepository.createDirectConversation(friend.getUserId(), new ConversationRepository.Callback<Conversation>() {
                        @Override
                        public void onSuccess(Conversation newConv) {
                            forwardToConversation(newConv, content, attachments, messageId);
                        }

                        @Override
                        public void onError(Throwable error) {
                            ForwardViewModel.this.error.postValue(error.getMessage());
                            loading.postValue(false);
                        }
                    });
                }
            }

            @Override
            public void onError(Throwable error) {
                ForwardViewModel.this.error.postValue(error.getMessage());
                loading.postValue(false);
            }
        });
    }

    /**
     * Clears the one-shot navigation event.
     */
    public void resetNavigation() {
        navigateToChat.postValue(null);
    }

    /**
     * Creates the associated ViewModel with repository dependencies.
     */
    public static class Factory implements ViewModelProvider.Factory {
        /**
         * Friend and relationship data access boundary.
         */
        private final SocialRepository socialRepository;
        /**
         * Conversation data access boundary.
         */
        private final ConversationRepository conversationRepository;
        /**
         * Message data access boundary.
         */
        private final MessageRepository messageRepository;

        /**
         * Creates a ViewModel factory.
         *
         * @param socialRepository social repository dependency
         *
         * @param conversationRepository conversation repository dependency
         *
         * @param messageRepository message repository dependency
         */
        public Factory(SocialRepository socialRepository, ConversationRepository conversationRepository, MessageRepository messageRepository) {
            this.socialRepository = socialRepository;
            this.conversationRepository = conversationRepository;
            this.messageRepository = messageRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        /**
         * Creates a ViewModel instance with the configured repository dependencies.
         *
         * @param modelClass requested ViewModel class
         *
         * @param <T> ViewModel subtype
         * @return initialized ViewModel instance
         */
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ForwardViewModel(socialRepository, conversationRepository, messageRepository);
        }
    }
}
