package com.app.chatapp.relationship.domain.repository;

import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.model.FriendRequest;
import com.app.chatapp.relationship.domain.model.UserSearchResult;
import com.app.chatapp.relationship.domain.model.RelationshipStatusUpdate;

import java.util.List;

public interface SocialRepository {
    interface Callback<T> {
        void onSuccess(T result, long total);
        void onError(Throwable t);
    }

    interface RelationshipListener {
        void onRelationshipChanged(RelationshipStatusUpdate update);
    }

    void addRelationshipListener(RelationshipListener listener);
    void removeRelationshipListener(RelationshipListener listener);

    void getFriends(int page, int size, Callback<List<Friend>> callback);

    void removeFriend(String userId, Callback<Void> callback);

    void getFriendRequests(String direction, int page, int size, Callback<List<FriendRequest>> callback);

    void getRelationshipStatus(String userId, Callback<RelationshipStatusUpdate> callback);

    void acceptFriendRequest(String userId, String requestId, Callback<Void> callback);

    void rejectFriendRequest(String userId, String requestId, Callback<Void> callback);

    void cancelFriendRequest(String userId, String requestId, Callback<Void> callback);

    void getSuggestions(int limit, Callback<List<UserSearchResult>> callback);

    void searchUsers(String query, int page, int size, Callback<List<UserSearchResult>> callback);
    
    void sendFriendRequest(String userId, String message, Callback<Void> callback);
}
