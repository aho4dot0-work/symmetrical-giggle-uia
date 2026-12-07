package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FriendsPageResponseDto {
    @SerializedName("items")
    public List<FriendDto> items;
    @SerializedName("page")
    public int page;
    @SerializedName("size")
    public int size;
    @SerializedName("totalElements")
    public long totalElements;
}
