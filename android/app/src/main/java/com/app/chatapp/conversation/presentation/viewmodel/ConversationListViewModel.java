package com.app.chatapp.conversation.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import java.util.List;

/**
 * Coordinates conversation list loading.
 */
public class ConversationListViewModel extends ViewModel {
    /**
     * Conversation data access boundary.
     */
    private final ConversationRepository conversationRepository;

    /**
     * Observable conversation list.
     */
    private final MutableLiveData<List<Conversation>> conversations = new MutableLiveData<>();
    /**
     * Observable foreground loading state.
     */
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    /**
     * Observable latest operation error.
     */
    private final MutableLiveData<String> error = new MutableLiveData<>();

    /**
     * Creates a conversationlistviewmodel instance.
     *
     * @param conversationRepository conversation repository dependency
     */
    public ConversationListViewModel(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    /**
     * Returns the observable conversation list.
     *
     * @return observable value exposed by this ViewModel
     */
    public LiveData<List<Conversation>> getConversations() { return conversations; }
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
     * Loads the first page of conversations, optionally filtered by type.
     *
     * @param type optional conversation type filter
     */
    public void loadConversations(String type) {
        loading.setValue(true);
        error.setValue(null);
        conversationRepository.getConversations(0, 50, type, new ConversationRepository.Callback<List<Conversation>>() {
            @Override
            public void onSuccess(List<Conversation> result) {
                conversations.postValue(result);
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
     * Creates the associated ViewModel with repository dependencies.
     */
    public static class Factory implements ViewModelProvider.Factory {
        /**
         * Conversation data access boundary.
         */
        private final ConversationRepository conversationRepository;

        /**
         * Creates a ViewModel factory.
         *
         * @param conversationRepository conversation repository dependency
         */
        public Factory(ConversationRepository conversationRepository) {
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
            return (T) new ConversationListViewModel(conversationRepository);
        }
    }
}
