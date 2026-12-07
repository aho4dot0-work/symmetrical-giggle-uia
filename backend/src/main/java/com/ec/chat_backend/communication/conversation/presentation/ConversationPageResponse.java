package com.ec.chat_backend.communication.conversation.presentation;

import java.util.List;

public class ConversationPageResponse {
    private List<ConversationDto> items;
    private int page;
    private int size;
    private long totalElements;

    public ConversationPageResponse() {}

    public ConversationPageResponse(List<ConversationDto> items, int page, int size, long totalElements) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
    }

    public List<ConversationDto> getItems() { return items; }
    public void setItems(List<ConversationDto> items) { this.items = items; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
}
