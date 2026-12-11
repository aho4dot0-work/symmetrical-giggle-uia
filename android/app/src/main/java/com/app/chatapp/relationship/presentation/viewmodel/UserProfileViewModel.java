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

/** Coordinates profile loading and social relationship actions for the profile screen. */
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
    private final MutableLiveData<Boolean> blockedByCurrentUser = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> blockedByOtherUser = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> mutedByCurrentUser = new MutableLiveData<>(false);
    private final MutableLiveData<String> mutedUntil = new MutableLiveData<>();
    private final MutableLiveData<Boolean> relationshipStatusLoaded = new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Conversation> navigateToChat = new MutableLiveData<>();
    private final MutableLiveData<Boolean> friendRemoved = new MutableLiveData<>(false);

    public UserProfileViewModel(
            AuthRepository authRepository,
            SocialRepository socialRepository,
            ConversationRepository conversationRepository) {
        this.authRepository = authRepository;
        this.socialRepository = socialRepository;
        this.conversationRepository = conversationRepository;
        socialRepository.addRelationshipListener(relationshipListener);
    }

    private void handleRelationshipUpdate(RelationshipStatusUpdate update) {
        UserProfile current = profile.getValue();
        if (current == null || update == null || !update.getUserId().equals(current.getUserId())) {
            return;
        }
        friendshipStatus.postValue(update.getStatus());
        isFriend.postValue(update.isFriend());
        if (update.getRequestId() != null || !"PENDING".equalsIgnoreCase(update.getStatus())) {
            requestId.postValue(update.getRequestId());
        }
        if (update.getBlockedByCurrentUser() != null) {
            blockedByCurrentUser.postValue(update.getBlockedByCurrentUser());
        }
        if (update.getBlockedByOtherUser() != null) {
            blockedByOtherUser.postValue(update.getBlockedByOtherUser());
        }
        if (update.getMutedByCurrentUser() != null) {
            mutedByCurrentUser.postValue(update.getMutedByCurrentUser());
            mutedUntil.postValue(update.getMutedUntil());
        }
    }

    public LiveData<UserProfile> getProfile() { return profile; }
    public LiveData<String> getFriendshipStatus() { return friendshipStatus; }
    public LiveData<String> getRequestId() { return requestId; }
    public LiveData<Boolean> getIsFriend() { return isFriend; }
    public LiveData<Boolean> getBlockedByCurrentUser() { return blockedByCurrentUser; }
    public LiveData<Boolean> getBlockedByOtherUser() { return blockedByOtherUser; }
    public LiveData<Boolean> getMutedByCurrentUser() { return mutedByCurrentUser; }
    public LiveData<String> getMutedUntil() { return mutedUntil; }
    public LiveData<Boolean> getRelationshipStatusLoaded() { return relationshipStatusLoaded; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Conversation> getNavigateToChat() { return navigateToChat; }
    public LiveData<Boolean> getFriendRemoved() { return friendRemoved; }

    public void loadProfile(String userId) {
        loading.setValue(true);
        relationshipStatusLoaded.setValue(false);
        executor.execute(() -> {
            try {
                profile.postValue(authRepository.getUserProfile(userId));
                loadRelationshipStatus(userId, null);
            } catch (Exception exception) {
                error.postValue("Failed to load profile: " + exception.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    private void loadRelationshipStatus(String userId, Runnable onComplete) {
        socialRepository.getRelationshipStatus(userId, new SocialRepository.Callback<RelationshipStatusUpdate>() {
            @Override
            public void onSuccess(RelationshipStatusUpdate result, long total) {
                applyRelationshipStatus(result);
                if (onComplete != null) {
                    onComplete.run();
                }
            }

            @Override
            public void onError(Throwable throwable) {
                relationshipStatusLoaded.postValue(false);
                error.postValue("Failed to load relationship status: " + throwable.getMessage());
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
    }

    private void applyRelationshipStatus(RelationshipStatusUpdate update) {
        friendshipStatus.postValue(update.getStatus());
        requestId.postValue(update.getRequestId());
        isFriend.postValue(update.isFriend());
        blockedByCurrentUser.postValue(Boolean.TRUE.equals(update.getBlockedByCurrentUser()));
        blockedByOtherUser.postValue(Boolean.TRUE.equals(update.getBlockedByOtherUser()));
        mutedByCurrentUser.postValue(Boolean.TRUE.equals(update.getMutedByCurrentUser()));
        mutedUntil.postValue(update.getMutedUntil());
        relationshipStatusLoaded.postValue(true);
    }

    private interface SocialCommand {
        void execute(SocialRepository.Callback<Void> callback);
    }

    private void executeModerationCommand(
            String userId, String errorMessage, SocialCommand command) {
        loading.postValue(true);
        command.execute(new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loadRelationshipStatus(userId, () -> loading.postValue(false));
            }

            @Override
            public void onError(Throwable throwable) {
                error.postValue(errorMessage + ": " + throwable.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void blockUser(String userId) {
        executeModerationCommand(
                userId, "Failed to block user",
                callback -> socialRepository.blockUser(userId, null, callback));
    }

    public void unblockUser(String userId) {
        executeModerationCommand(
                userId, "Failed to unblock user",
                callback -> socialRepository.unblockUser(userId, callback));
    }

    public void muteUser(String userId, String mutedUntilValue) {
        executeModerationCommand(
                userId, "Failed to mute user",
                callback -> socialRepository.muteUser(userId, mutedUntilValue, callback));
    }

    public void unmuteUser(String userId) {
        executeModerationCommand(
                userId, "Failed to unmute user",
                callback -> socialRepository.unmuteUser(userId, callback));
    }

    public void sendRequest(String userId, String message) {
        loading.setValue(true);
        socialRepository.sendFriendRequest(userId, message, new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable throwable) {
                error.postValue("Failed to send request: " + throwable.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void cancelRequest(String userId) {
        String currentRequestId = requestId.getValue();
        if (currentRequestId == null) {
            error.setValue("No pending request to cancel");
            return;
        }
        loading.setValue(true);
        socialRepository.cancelFriendRequest(userId, currentRequestId, new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable throwable) {
                error.postValue("Failed to cancel: " + throwable.getMessage());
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
            public void onError(Throwable throwable) {
                error.postValue("Failed to start chat: " + throwable.getMessage());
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
            public void onError(Throwable throwable) {
                error.postValue("Failed to remove friend: " + throwable.getMessage());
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

        public Factory(
                AuthRepository authRepository,
                SocialRepository socialRepository,
                ConversationRepository conversationRepository) {
            this.authRepository = authRepository;
            this.socialRepository = socialRepository;
            this.conversationRepository = conversationRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new UserProfileViewModel(authRepository, socialRepository, conversationRepository);
        }
    }
}
