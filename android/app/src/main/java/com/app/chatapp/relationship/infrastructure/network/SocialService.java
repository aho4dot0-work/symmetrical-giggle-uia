package com.app.chatapp.relationship.infrastructure.network;

import com.app.chatapp.relationship.infrastructure.network.dto.BlockUserRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendRequestsPageResponseDto;
import com.app.chatapp.relationship.infrastructure.network.dto.FriendsPageResponseDto;
import com.app.chatapp.relationship.infrastructure.network.dto.MuteUserRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.RelationshipStatusDto;
import com.app.chatapp.relationship.infrastructure.network.dto.SendFriendRequestDto;
import com.app.chatapp.relationship.infrastructure.network.dto.UserSearchPageResponseDto;
import com.app.chatapp.relationship.infrastructure.network.dto.UserSearchResultDto;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/** Retrofit contract for social graph, friendship, block, and mute operations. */
public interface SocialService {
    @GET("/api/v1/social/friends")
    Call<FriendsPageResponseDto> getFriends(@Query("page") int page, @Query("size") int size);

    @DELETE("/api/v1/social/friends/{userId}")
    Call<Void> removeFriend(@Path("userId") String userId);

    @GET("/api/v1/social/friend-requests")
    Call<FriendRequestsPageResponseDto> getFriendRequests(
            @Query("direction") String direction,
            @Query("page") int page,
            @Query("size") int size);

    @POST("/api/v1/social/friend-requests")
    Call<FriendRequestDto> sendFriendRequest(@Body SendFriendRequestDto request);

    @POST("/api/v1/social/friend-requests/{id}/accept")
    Call<Void> acceptFriendRequest(@Path("id") String requestId);

    @POST("/api/v1/social/friend-requests/{id}/reject")
    Call<Void> rejectFriendRequest(@Path("id") String requestId);

    @GET("/api/v1/social/friend-requests/status/{userId}")
    Call<RelationshipStatusDto> getRelationshipStatus(@Path("userId") String userId);

    @DELETE("/api/v1/social/friend-requests/{id}")
    Call<Void> cancelFriendRequest(@Path("id") String requestId);

    @GET("/api/v1/social/friends/suggestions")
    Call<List<UserSearchResultDto>> getSuggestions(@Query("limit") int limit);

    @GET("/api/v1/social/users/search")
    Call<UserSearchPageResponseDto> searchUsers(
            @Query("q") String query,
            @Query("page") int page,
            @Query("size") int size);

    @POST("/api/v1/social/blocks")
    Call<Void> blockUser(@Body BlockUserRequestDto request);

    @DELETE("/api/v1/social/blocks/{blockedId}")
    Call<Void> unblockUser(@Path("blockedId") String blockedId);

    @POST("/api/v1/social/mutes")
    Call<Void> muteUser(@Body MuteUserRequestDto request);

    @DELETE("/api/v1/social/mutes/{mutedId}")
    Call<Void> unmuteUser(@Path("mutedId") String mutedId);
}
