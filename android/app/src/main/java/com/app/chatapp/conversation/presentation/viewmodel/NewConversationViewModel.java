package com.app.chatapp.conversation.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Coordinates direct conversation creation.
 */
public class NewConversationViewModel extends ViewModel {
    /**
     * Friend and relationship data access boundary.
     */
    private final SocialRepository socialRepository;
    /**
     * Conversation data access boundary.
     */
    private final ConversationRepository conversationRepository;

    /**
     * Observable list of friends.
     */
    private final MutableLiveData<List<Friend>> friends = new MutableLiveData<>();
    /**
     * Map of friends with an existing direct conversation.
     */
    private final MutableLiveData<Map<String, Conversation>> existingConversations = new MutableLiveData<>(new HashMap<>());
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
     * Creates a newconversationviewmodel instance.
     *
     * @param socialRepository social repository dependency
     *
     * @param conversationRepository conversation repository dependency
     */
    public NewConversationViewModel(SocialRepository socialRepository, ConversationRepository conversationRepository) {
        this.socialRepository = socialRepository;
        this.conversationRepository = conversationRepository;
    }

    /**
     * Returns the observable friend list.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<List<Friend>> getFriends() { return friends; }
    /**
     * Returns the map of existing direct conversations.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<Map<String, Conversation>> getExistingConversations() { return existingConversations; }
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
     * Loads the current account's friends.
     */
    public void loadFriends() {
        loading.setValue(true);
        socialRepository.getFriends(0, 100, new SocialRepository.Callback<List<Friend>>() {
            @Override
            public void onSuccess(List<Friend> result, long total) {
                friends.postValue(result);
                loading.postValue(false);
                for (Friend friend : result) {
                    checkExistingConversation(friend.getUserId());
                }
            }

            @Override
            public void onError(Throwable t) {
                error.postValue(t.getMessage());
                loading.postValue(false);
            }
        });
    }

    /**
     * Checks whether a direct conversation already exists for a friend.
     *
     * @param userId target account identifier
     */
    private void checkExistingConversation(String userId) {
        conversationRepository.checkDirectConversation(userId, new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                if (result != null) {
                    Map<String, Conversation> current = existingConversations.getValue();
                    if (current != null) {
                        current.put(userId, result);
                        existingConversations.postValue(current);
                    }
                }
            }

            @Override
            public void onError(Throwable error) {
                // Ignore errors for individual checks
            }
        });
    }

    /**
     * Creates a direct conversation and publishes its navigation target.
     *
     * @param userId target account identifier
     */
    public void createChat(String userId) {
        loading.setValue(true);
        conversationRepository.createDirectConversation(userId, new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                loading.postValue(false);
                navigateToChat.postValue(result);
            }

            @Override
            public void onError(Throwable error) {
                NewConversationViewModel.this.error.postValue(error.getMessage());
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
         * Creates a ViewModel factory.
         *
         * @param socialRepository social repository dependency
         *
         * @param conversationRepository conversation repository dependency
         */
        public Factory(SocialRepository socialRepository, ConversationRepository conversationRepository) {
            this.socialRepository = socialRepository;
            this.conversationRepository = conversationRepository;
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
            return (T) new NewConversationViewModel(socialRepository, conversationRepository);
        }
    }
}
