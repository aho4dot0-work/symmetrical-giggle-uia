package com.app.chatapp.conversation.domain.repository;

import com.app.chatapp.conversation.domain.model.Attachment;
import com.app.chatapp.conversation.domain.model.Message;
import java.io.File;
import java.util.List;

public interface MessageRepository {
    interface Callback<T> {
        void onSuccess(T result);
        void onError(Throwable error);
    }

    interface UploadCallback<T> extends Callback<T> {
        void onProgress(int progress);
    }

    void getMessages(String conversationId, int page, int size, Callback<List<Message>> callback);
    void syncMessages(String conversationId, String after, Callback<List<Message>> callback);\n    void handleRealtimeEvent(String expectedConversationId, String eventJson, Callback<Message> callback);
    void sendMessage(String conversationId, String content, Callback<Message> callback);
    void sendMessage(String conversationId, String content, List<Attachment> attachments, Callback<Message> callback);
    void sendMessage(String conversationId, String content, String replyToId, Callback<Message> callback);
    void sendMessage(String conversationId, String content, List<Attachment> attachments, String clientMessageId, Callback<Message> callback);
    void sendMessage(String conversationId, String content, String replyToId, List<Attachment> attachments, String clientMessageId, Callback<Message> callback);
    void uploadAttachment(File file, UploadCallback<Attachment> callback);
    void editMessage(String conversationId, String messageId, String content, Callback<Message> callback);
    void deleteMessage(String conversationId, String messageId, Callback<Void> callback);
    void addReaction(String conversationId, String messageId, String reaction, Callback<Void> callback);
    void removeReaction(String conversationId, String messageId, Callback<Void> callback);
}
