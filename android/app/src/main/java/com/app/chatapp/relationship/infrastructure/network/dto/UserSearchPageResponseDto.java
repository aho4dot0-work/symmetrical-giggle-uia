package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UserSearchPageResponseDto {
    @SerializedName("items")
    public List<UserSearchResultDto> items;
    @SerializedName("page")
    public int page;
    @SerializedName("size")
    public int size;
    @SerializedName("totalElements")
    public long totalElements;

    public UserSearchPageResponseDto(List<UserSearchResultDto> items, int page, int size, long totalElements) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
    }
}
