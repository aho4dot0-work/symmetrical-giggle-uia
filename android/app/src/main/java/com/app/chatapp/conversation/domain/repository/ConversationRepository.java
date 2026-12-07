package com.app.chatapp.conversation.domain.repository;

import com.app.chatapp.conversation.domain.model.Conversation;
import java.util.List;

public interface ConversationRepository {
    interface Callback<T> {
        void onSuccess(T result);
        void onError(Throwable error);
    }
    void getConversations(int page, int size, String type, Callback<List<Conversation>> callback);

    void createDirectConversation(String userId, Callback<Conversation> callback);

    void checkDirectConversation(String userId, Callback<Conversation> callback);

    void getConversation(String conversationId, Callback<Conversation> callback);

    void uploadWallpaper(String conversationId, java.io.File file, Callback<Conversation> callback);
}
