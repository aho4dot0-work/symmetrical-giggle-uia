package com.app.chatapp.relationship.infrastructure.repository;

import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.model.FriendRequest;
import com.app.chatapp.relationship.domain.model.UserSearchResult;
import com.app.chatapp.relationship.domain.model.RelationshipStatusUpdate;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import com.app.chatapp.relationship.infrastructure.network.SocialService;
import com.app.chatapp.relationship.infrastructure.network.dto.BlockUserRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendRequestsPageResponseDto;
import com.app.chatapp.relationship.infrastructure.network.dto.MuteUserRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendsPageResponseDto;
import com.app.chatapp.relationship.infrastructure.network.dto.RelationshipStatusDto;
import com.app.chatapp.relationship.infrastructure.network.dto.SendFriendRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.UserSearchPageResponseDto;
import com.app.chatapp.relationship.infrastructure.network.dto.UserSearchResultDto;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import retrofit2.Call;
import retrofit2.Response;

public class SocialRepositoryImpl implements SocialRepository {
    private final SocialService socialService;
    private final List<RelationshipListener> listeners = new CopyOnWriteArrayList<>();

    public SocialRepositoryImpl(SocialService socialService) {
        this.socialService = socialService;
    }

    @Override
    public void addRelationshipListener(RelationshipListener listener) {
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    @Override
    public void removeRelationshipListener(RelationshipListener listener) {
        listeners.remove(listener);
    }

    private void notifyUpdate(String userId, String status, boolean isFriend) {
        notifyUpdate(userId, status, null, isFriend);
    }
    
    private void notifyUpdate(String userId, String status, String requestId, boolean isFriend) {
        RelationshipStatusUpdate update = new RelationshipStatusUpdate(userId, status, requestId, isFriend);
        for (RelationshipListener listener : listeners) {
            listener.onRelationshipChanged(update);
        }
    }

    @Override
    public void getFriends(int page, int size, Callback<List<Friend>> callback) {
        socialService.getFriends(page, size).enqueue(new retrofit2.Callback<FriendsPageResponseDto>() {
            @Override
            public void onResponse(Call<FriendsPageResponseDto> call, Response<FriendsPageResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Friend> friends = new ArrayList<>();
                    for (FriendDto dto : response.body().items) {
                        friends.add(new Friend(
                                dto.id,
                                dto.friendId,
                                dto.displayName,
                                dto.professionalStatus,
                                dto.avatarUrl,
                                dto.status,
                                dto.online
                        ));
                    }
                    callback.onSuccess(friends, response.body().totalElements);
                } else {
                    callback.onError(new Exception("API error"));
                }
            }

            @Override
            public void onFailure(Call<FriendsPageResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void removeFriend(String userId, Callback<Void> callback) {
        socialService.removeFriend(userId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    notifyUpdate(userId, null, false);
                    callback.onSuccess(null, 0);
                } else {
                    callback.onError(new Exception("API error removing friend"));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void getFriendRequests(String direction, int page, int size, Callback<List<FriendRequest>> callback) {
        socialService.getFriendRequests(direction, page, size).enqueue(new retrofit2.Callback<FriendRequestsPageResponseDto>() {
            @Override
            public void onResponse(Call<FriendRequestsPageResponseDto> call, Response<FriendRequestsPageResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<FriendRequest> requests = new ArrayList<>();
                    for (FriendRequestDto dto : response.body().items) {
                        requests.add(new FriendRequest(
                                dto.id,
                                dto.senderId,
                                dto.senderDisplayName,
                                dto.message,
                                dto.createdAt,
                                dto.senderProfessionalStatus,
                                dto.senderAvatarUrl,
                                dto.receiverId,
                                dto.receiverDisplayName,
                                dto.receiverProfessionalStatus,
                                dto.receiverAvatarUrl
                        ));
                    }
                    callback.onSuccess(requests, response.body().totalElements);
                } else {
                    callback.onError(new Exception("API error fetching requests"));
                }
            }

            @Override
            public void onFailure(Call<FriendRequestsPageResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void getRelationshipStatus(String userId, Callback<RelationshipStatusUpdate> callback) {
        socialService.getRelationshipStatus(userId).enqueue(new retrofit2.Callback<RelationshipStatusDto>() {
            @Override
            public void onResponse(Call<RelationshipStatusDto> call, Response<RelationshipStatusDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RelationshipStatusUpdate update = new RelationshipStatusUpdate(
                            userId, 
                            response.body().requestStatus, 
                            response.body().requestId,
                            response.body().isFriend,
                            response.body().blockedByCurrentUser,
                            response.body().blockedByOtherUser,
                            response.body().mutedByCurrentUser,
                            response.body().mutedUntil);
                    callback.onSuccess(update, 0);
                } else {
                    callback.onError(new Exception("API error fetching relationship status"));
                }
            }

            @Override
            public void onFailure(Call<RelationshipStatusDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void acceptFriendRequest(String userId, String requestId, Callback<Void> callback) {
        socialService.acceptFriendRequest(requestId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    notifyUpdate(userId, "ACCEPTED", true);
                    callback.onSuccess(null, 0);
                }
                else callback.onError(new Exception("API error accepting request"));
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) { callback.onError(t); }
        });
    }

    @Override
    public void rejectFriendRequest(String userId, String requestId, Callback<Void> callback) {
        socialService.rejectFriendRequest(requestId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    notifyUpdate(userId, "REJECTED", false);
                    callback.onSuccess(null, 0);
                }
                else callback.onError(new Exception("API error rejecting request"));
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) { callback.onError(t); }
        });
    }

    @Override
    public void cancelFriendRequest(String userId, String requestId, Callback<Void> callback) {
        socialService.cancelFriendRequest(requestId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    notifyUpdate(userId, "CANCELLED", false);
                    callback.onSuccess(null, 0);
                }
                else callback.onError(new Exception("API error cancelling request"));
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) { callback.onError(t); }
        });
    }

    @Override
    public void getSuggestions(int limit, Callback<List<UserSearchResult>> callback) {
        socialService.getSuggestions(limit).enqueue(new retrofit2.Callback<List<UserSearchResultDto>>() {
            @Override
            public void onResponse(Call<List<UserSearchResultDto>> call, Response<List<UserSearchResultDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<UserSearchResult> results = new ArrayList<>();
                    for (UserSearchResultDto dto : response.body()) {
                        results.add(new UserSearchResult(dto.id, dto.displayName, dto.username, dto.avatarUrl, dto.professionalStatus, dto.mutualFriendsCount, dto.friend, dto.requestStatus, dto.requestId));
                    }
                    callback.onSuccess(results, results.size());
                } else {
                    callback.onError(new Exception("API error fetching suggestions"));
                }
            }

            @Override
            public void onFailure(Call<List<UserSearchResultDto>> call, Throwable t) { callback.onError(t); }
        });
    }

    @Override
    public void searchUsers(String query, int page, int size, Callback<List<UserSearchResult>> callback) {
        socialService.searchUsers(query, page, size).enqueue(new retrofit2.Callback<UserSearchPageResponseDto>() {
            @Override
            public void onResponse(Call<UserSearchPageResponseDto> call, Response<UserSearchPageResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<UserSearchResult> results = new ArrayList<>();
                    for (UserSearchResultDto dto : response.body().items) {
                        results.add(new UserSearchResult(dto.id, dto.displayName, dto.username, dto.avatarUrl, dto.professionalStatus, dto.mutualFriendsCount, dto.friend, dto.requestStatus, dto.requestId));
                    }
                    callback.onSuccess(results, response.body().totalElements);
                } else {
                    callback.onError(new Exception("API error searching users"));
                }
            }

            @Override
            public void onFailure(Call<UserSearchPageResponseDto> call, Throwable t) { callback.onError(t); }
        });
    }

    @Override
    public void sendFriendRequest(String userId, String message, Callback<Void> callback) {
        socialService.sendFriendRequest(new SendFriendRequestDto(userId, message)).enqueue(new retrofit2.Callback<FriendRequestDto>() {
            @Override
            public void onResponse(Call<FriendRequestDto> call, Response<FriendRequestDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    notifyUpdate(userId, "PENDING", response.body().id, false);
                    callback.onSuccess(null, 0);
                }
                else callback.onError(new Exception("API error sending request"));
            }

            @Override
            public void onFailure(Call<FriendRequestDto> call, Throwable t) { callback.onError(t); }
        });
    }
    @Override
    public void blockUser(String userId, String reason, Callback<Void> callback) {
        executeVoidCall(
                socialService.blockUser(new BlockUserRequestDto(userId, reason)),
                "API error blocking user",
                callback);
    }

    @Override
    public void unblockUser(String userId, Callback<Void> callback) {
        executeVoidCall(socialService.unblockUser(userId), "API error unblocking user", callback);
    }

    @Override
    public void muteUser(String userId, String mutedUntil, Callback<Void> callback) {
        executeVoidCall(
                socialService.muteUser(new MuteUserRequestDto(userId, null, mutedUntil)),
                "API error muting user",
                callback);
    }

    @Override
    public void unmuteUser(String userId, Callback<Void> callback) {
        executeVoidCall(socialService.unmuteUser(userId), "API error unmuting user", callback);
    }

    private void executeVoidCall(Call<Void> call, String errorMessage, Callback<Void> callback) {
        call.enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> request, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null, 0);
                } else {
                    callback.onError(new Exception(errorMessage + " (HTTP " + response.code() + ")"));
                }
            }

            @Override
            public void onFailure(Call<Void> request, Throwable error) {
                callback.onError(error);
            }
        });
    }
}
