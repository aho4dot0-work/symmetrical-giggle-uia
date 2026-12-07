package com.app.chatapp.relationship.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.model.FriendRequest;
import com.app.chatapp.relationship.domain.model.UserSearchResult;
import com.app.chatapp.relationship.domain.model.RelationshipStatusUpdate;
import com.app.chatapp.relationship.domain.repository.SocialRepository;

import java.util.ArrayList;
import java.util.List;

public class FriendsListViewModel extends ViewModel {
    private final SocialRepository socialRepository;
    private final ConversationRepository conversationRepository;
    private final SocialRepository.RelationshipListener relationshipListener = this::handleStatusUpdate;

    private final MutableLiveData<List<Friend>> friends = new MutableLiveData<>();
    private final MutableLiveData<List<Friend>> filteredFriends = new MutableLiveData<>();
    private final MutableLiveData<List<FriendRequest>> incomingRequests = new MutableLiveData<>();
    private final MutableLiveData<List<UserSearchResult>> searchResults = new MutableLiveData<>();
    
    private final MutableLiveData<Long> totalConnections = new MutableLiveData<>(0L);
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Conversation> navigateToChat = new MutableLiveData<>();

    public FriendsListViewModel(SocialRepository socialRepository, ConversationRepository conversationRepository) {
        this.socialRepository = socialRepository;
        this.conversationRepository = conversationRepository;
        this.socialRepository.addRelationshipListener(relationshipListener);
    }

    private void handleStatusUpdate(RelationshipStatusUpdate update) {
        // Update Search Results
        List<UserSearchResult> currentSearch = searchResults.getValue();
        if (currentSearch != null) {
            List<UserSearchResult> updatedSearch = new ArrayList<>();
            for (UserSearchResult res : currentSearch) {
                if (res.getUserId().equals(update.getUserId())) {
                    updatedSearch.add(new UserSearchResult(
                            res.getUserId(), res.getDisplayName(), res.getUsername(), res.getAvatarUrl(),
                            res.getProfessionalStatus(), res.getMutualFriendsCount(),
                            update.isFriend(), update.getStatus(), update.getRequestId()
                    ));
                } else {
                    updatedSearch.add(res);
                }
            }
            searchResults.postValue(updatedSearch);
        }

        // If something was accepted or removed, refresh friends list
        if ("ACCEPTED".equals(update.getStatus()) || update.getStatus() == null) {
            loadFriends();
        }

        // Refresh incoming requests if someone responded
        if ("ACCEPTED".equals(update.getStatus()) || "REJECTED".equals(update.getStatus())) {
            loadRequests();
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        socialRepository.removeRelationshipListener(relationshipListener);
    }

    public LiveData<List<Friend>> getFriends() { return filteredFriends; }
    public LiveData<List<FriendRequest>> getIncomingRequests() { return incomingRequests; }
    public LiveData<List<UserSearchResult>> getSearchResults() { return searchResults; }
    
    public LiveData<Long> getTotalConnections() { return totalConnections; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Conversation> getNavigateToChat() { return navigateToChat; }

    public void loadData() {
        loadFriends();
        loadRequests();
    }

    public void loadFriends() {
        loading.setValue(true);
        socialRepository.getFriends(0, 1000, new SocialRepository.Callback<List<Friend>>() {
            @Override
            public void onSuccess(List<Friend> result, long total) {
                friends.postValue(result);
                filteredFriends.postValue(result);
                totalConnections.postValue(total);
                loading.postValue(false);
            }
            @Override
            public void onError(Throwable t) {
                error.postValue(t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void loadRequests() {
        socialRepository.getFriendRequests("incoming", 0, 50, new SocialRepository.Callback<List<FriendRequest>>() {
            @Override
            public void onSuccess(List<FriendRequest> result, long total) {
                incomingRequests.postValue(result);
            }
            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to load requests: " + t.getMessage());
            }
        });
    }

    public void searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchResults.setValue(null);
            return;
        }
        loading.setValue(true);
        socialRepository.searchUsers(query, 0, 50, new SocialRepository.Callback<List<UserSearchResult>>() {
            @Override
            public void onSuccess(List<UserSearchResult> result, long total) {
                searchResults.postValue(result);
                loading.postValue(false);
            }
            @Override
            public void onError(Throwable t) {
                error.postValue("Search failed: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void acceptRequest(FriendRequest request) {
        loading.setValue(true);
        socialRepository.acceptFriendRequest(request.getSenderId(), request.getId(), new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loadData();
            }
            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to accept: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void rejectRequest(FriendRequest request) {
        loading.setValue(true);
        socialRepository.rejectFriendRequest(request.getSenderId(), request.getId(), new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loadRequests();
                loading.postValue(false);
            }
            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to reject: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void cancelRequest(UserSearchResult result) {
        if (result.getRequestId() == null) return;
        cancelRequest(result.getUserId(), result.getRequestId());
    }

    public void cancelRequest(FriendRequest request) {
        cancelRequest(request.getReceiverId(), request.getId());
    }

    public void cancelRequest(String userId, String requestId) {
        loading.setValue(true);
        socialRepository.cancelFriendRequest(userId, requestId, new SocialRepository.Callback<Void>() {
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

    public void sendRequest(String userId, String message) {
        loading.setValue(true);
        socialRepository.sendFriendRequest(userId, message, new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                loadData();
                loading.postValue(false);
            }
            @Override
            public void onError(Throwable t) {
                error.postValue("Failed to send request: " + t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void filterFriends(String query) {
        List<Friend> allFriends = friends.getValue();
        if (allFriends == null) return;
        if (query == null || query.isEmpty()) {
            filteredFriends.setValue(allFriends);
            return;
        }
        String lowerQuery = query.toLowerCase();
        List<Friend> filtered = new java.util.ArrayList<>();
        for (Friend friend : allFriends) {
            if (friend.getDisplayName().toLowerCase().contains(lowerQuery) ||
                (friend.getProfessionalStatus() != null && friend.getProfessionalStatus().toLowerCase().contains(lowerQuery))) {
                filtered.add(friend);
            }
        }
        filteredFriends.setValue(filtered);
    }

    public void startChat(String userId) {
        if (Boolean.TRUE.equals(loading.getValue())) return;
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

    public static class Factory implements ViewModelProvider.Factory {
        private final SocialRepository socialRepository;
        private final ConversationRepository conversationRepository;
        public Factory(SocialRepository socialRepository, ConversationRepository conversationRepository) {
            this.socialRepository = socialRepository;
            this.conversationRepository = conversationRepository;
        }
        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new FriendsListViewModel(socialRepository, conversationRepository);
        }
    }
}
