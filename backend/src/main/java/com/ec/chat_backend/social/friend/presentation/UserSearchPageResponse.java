package com.ec.chat_backend.social.friend.presentation;

import java.util.List;

public class UserSearchPageResponse {
    private List<UserSearchResultDto> items;
    private int page;
    private int size;
    private long totalElements;

    public UserSearchPageResponse() {}

    public UserSearchPageResponse(List<UserSearchResultDto> items, int page, int size, long totalElements) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
    }

    public List<UserSearchResultDto> getItems() { return items; }
    public void setItems(List<UserSearchResultDto> items) { this.items = items; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
}
