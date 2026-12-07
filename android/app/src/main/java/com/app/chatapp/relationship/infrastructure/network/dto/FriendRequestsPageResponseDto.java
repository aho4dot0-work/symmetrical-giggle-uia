package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FriendRequestsPageResponseDto {
    @SerializedName("items")
    public List<FriendRequestDto> items;
    @SerializedName("page")
    public int page;
    @SerializedName("size")
    public int size;
    @SerializedName("totalElements")
    public long totalElements;

    public FriendRequestsPageResponseDto(List<FriendRequestDto> items, int page, int size, long totalElements) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
    }
}
