package com.ec.chat_backend.social.friend.presentation;

public class MutualFriendsResponse {
    private long count;

    public MutualFriendsResponse() {}

    public MutualFriendsResponse(long count) {
        this.count = count;
    }

    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
