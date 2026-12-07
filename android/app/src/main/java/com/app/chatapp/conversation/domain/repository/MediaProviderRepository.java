package com.app.chatapp.conversation.domain.repository;

import java.util.List;

public interface MediaProviderRepository {
    interface Callback<T> {
        void onSuccess(T result);
        void onError(Throwable error);
    }

    void getTrendingGifs(int limit, int offset, Callback<List<String>> callback);
    void searchGifs(String query, int limit, int offset, Callback<List<String>> callback);
    void getTrendingStickers(int limit, int offset, Callback<List<String>> callback);
    void searchStickers(String query, int limit, int offset, Callback<List<String>> callback);
}
