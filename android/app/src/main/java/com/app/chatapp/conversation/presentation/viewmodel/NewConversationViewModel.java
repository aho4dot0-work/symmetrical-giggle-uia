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

public class NewConversationViewModel extends ViewModel {
    private final SocialRepository socialRepository;
    private final ConversationRepository conversationRepository;

    private final MutableLiveData<List<Friend>> friends = new MutableLiveData<>();
    private final MutableLiveData<Map<String, Conversation>> existingConversations = new MutableLiveData<>(new HashMap<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Conversation> navigateToChat = new MutableLiveData<>();

    public NewConversationViewModel(SocialRepository socialRepository, ConversationRepository conversationRepository) {
        this.socialRepository = socialRepository;
        this.conversationRepository = conversationRepository;
    }

    public LiveData<List<Friend>> getFriends() { return friends; }
    public LiveData<Map<String, Conversation>> getExistingConversations() { return existingConversations; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Conversation> getNavigateToChat() { return navigateToChat; }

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

    public void resetNavigation() {
        navigateToChat.postValue(null);
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final SocialRepository socialRepository;
        private final ConversationRepository conversationRepository;

        public Factory(SocialRepository socialRepository, ConversationRepository conversationRepository) {
            this.socialRepository = socialRepository;
            this.conversationRepository = conversationRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new NewConversationViewModel(socialRepository, conversationRepository);
        }
    }
}
