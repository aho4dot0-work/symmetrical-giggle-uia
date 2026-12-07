package com.app.chatapp.conversation.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import java.util.List;

public class ConversationListViewModel extends ViewModel {
    private final ConversationRepository conversationRepository;

    private final MutableLiveData<List<Conversation>> conversations = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public ConversationListViewModel(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    public LiveData<List<Conversation>> getConversations() { return conversations; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }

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

    public static class Factory implements ViewModelProvider.Factory {
        private final ConversationRepository conversationRepository;

        public Factory(ConversationRepository conversationRepository) {
            this.conversationRepository = conversationRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ConversationListViewModel(conversationRepository);
        }
    }
}
