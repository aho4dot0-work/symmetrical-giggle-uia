package com.app.chatapp.relationship.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.relationship.domain.model.RelationshipStatusUpdate;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserProfileViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final SocialRepository socialRepository;
    private final ConversationRepository conversationRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final SocialRepository.RelationshipListener relationshipListener = this::handleRelationshipUpdate;

    private final MutableLiveData<UserProfile> profile = new MutableLiveData<>();
    private final MutableLiveData<String> friendshipStatus = new MutableLiveData<>();
    private final MutableLiveData<String> requestId = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isFriend = new MutableLiveData<>(false);
    
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Conversation> navigateToChat = new MutableLiveData<>();
    private final MutableLiveData<Boolean> friendRemoved = new MutableLiveData<>(false);

    public UserProfileViewModel(AuthRepository authRepository, SocialRepository socialRepository, ConversationRepository conversationRepository) {
        this.authRepository = authRepository;
        this.socialRepository = socialRepository;
        this.conversationRepository = conversationRepository;
        this.socialRepository.addRelationshipListener(relationshipListener);
    }

    private void handleRelationshipUpdate(RelationshipStatusUpdate update) {
        UserProfile current = profile.getValue();
        if (current != null && update != null && update.getUserId().equals(current.getUserId())) {
            friendshipStatus.postValue(update.getStatus());
            isFriend.postValue(update.isFriend());
            if (update.getRequestId() != null) {
                requestId.postValue(update.getRequestId());
            }
        }
    }

    public LiveData<UserProfile> getProfile() { return profile; }
    public LiveData<String> getFriendshipStatus() { return friendshipStatus; }
    public LiveData<String> getRequestId() { return requestId; }
    public LiveData<Boolean> getIsFriend() { return isFriend; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Conversation> getNavigateToChat() { return navigateToChat; }
    public LiveData<Boolean> getFriendRemoved() { return friendRemoved; }

    public void loadProfile(String userId) {
        loading.setValue(true);
        executor.execute(() -> {
            try {
                UserProfile up = authRepository.getUserProfile(userId);
                profile.postValue(up);
                
                // Also load relationship status
                socialRepository.getRelationshipStatus(userId, new SocialRepository.Callback<RelationshipStatusUpdate>() {
                    @Override
                    public void onSuccess(RelationshipStatusUpdate result, long total) {
                        friendshipStatus.postValue(result.getStatus());
                        isFriend.postValue(result.isFriend());
                        requestId.postValue(result.getRequestId());
                    }
                    @Override
                    public void onError(Throwable t) { /* Ignore status load error */ }
                });

            } catch (Exception e) {
                error.postValue("Failed to load profile: " + e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void sendRequest(String userId, String message) {
        loading.setValue(true);
        socialRepository.sendFriendRequest(userId, message, new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loading.postValue(false);
            }
            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to send request: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void cancelRequest(String userId) {
        String reqId = requestId.getValue();
        if (reqId == null) {
            // If we don't have it, fetch it first or handle error
            error.setValue("No pending request to cancel");
            return;
        }
        loading.setValue(true);
        socialRepository.cancelFriendRequest(userId, reqId, new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loading.postValue(false);
            }
            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to cancel: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void startChat(String userId) {
        loading.setValue(true);
        conversationRepository.createDirectConversation(userId, new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                navigateToChat.postValue(result);
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to start chat: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void onNavigatedToChat() {
        navigateToChat.setValue(null);
    }

    public void unfriend(String userId) {
        loading.setValue(true);
        socialRepository.removeFriend(userId, new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                friendRemoved.postValue(true);
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to remove friend: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        socialRepository.removeRelationshipListener(relationshipListener);
        executor.shutdownNow();
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final AuthRepository authRepository;
        private final SocialRepository socialRepository;
        private final ConversationRepository conversationRepository;

        public Factory(AuthRepository authRepository, SocialRepository socialRepository, ConversationRepository conversationRepository) {
            this.authRepository = authRepository;
            this.socialRepository = socialRepository;
            this.conversationRepository = conversationRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new UserProfileViewModel(authRepository, socialRepository, conversationRepository);
        }
    }
}
