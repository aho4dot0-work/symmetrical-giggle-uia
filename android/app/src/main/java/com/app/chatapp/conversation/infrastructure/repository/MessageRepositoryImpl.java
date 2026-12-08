package com.app.chatapp.conversation.infrastructure.repository;

import com.app.chatapp.conversation.domain.model.Attachment;
import com.app.chatapp.conversation.domain.model.Message;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.conversation.infrastructure.network.MessageService;
import com.app.chatapp.conversation.infrastructure.network.dto.AttachmentRequestDto;
import com.app.chatapp.conversation.infrastructure.network.dto.AttachmentResponseDto;
import com.app.chatapp.conversation.infrastructure.network.dto.EditMessageRequestDto;
import com.app.chatapp.conversation.infrastructure.network.dto.MessageResponseDto;
import com.app.chatapp.conversation.infrastructure.network.dto.SendMessageRequestDto;
import com.app.chatapp.core.utils.DateUtils;
import com.app.chatapp.shared.network.PaginatedResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okio.BufferedSink;
import retrofit2.Call;
import retrofit2.Response;

/**
 * Implements message persistence operations through the authenticated REST service.
 */
public class MessageRepositoryImpl implements MessageRepository {
    /**
     * Sends a message to REST and maps the persisted server representation.
     *
     * @param conversationId destination conversation.
     * @param content message text.
     * @param callback receives the persisted message or request failure.
     */

    @Override
    public void sendMessage(String conversationId, String content, Callback<Message> callback) {
        sendMessage(conversationId, content, (List<Attachment>) null, callback);
    }
    /**
     * Sends a message to REST and maps the persisted server representation.
     *
     * @param conversationId destination conversation.
     * @param content message text.
     * @param attachments optional uploaded attachments to include.
     * @param callback receives the persisted message or request failure.
     */

    @Override
    public void sendMessage(String conversationId, String content, List<Attachment> attachments, Callback<Message> callback) {
        sendMessage(conversationId, content, attachments, "client-" + System.currentTimeMillis(), callback);
    }
    /**
     * Sends a message to REST and maps the persisted server representation.
     *
     * @param conversationId destination conversation.
     * @param content message text.
     * @param replyToId optional message identifier being replied to.
     * @param callback receives the persisted message or request failure.
     */

    @Override
    public void sendMessage(String conversationId, String content, String replyToId, Callback<Message> callback) {
        sendMessage(conversationId, content, replyToId, null, "client-" + System.currentTimeMillis(), callback);
    }
    /**
     * Sends a message to REST and maps the persisted server representation.
     *
     * @param conversationId destination conversation.
     * @param content message text.
     * @param attachments optional uploaded attachments to include.
     * @param clientMessageId stable client-generated identifier used for idempotent submission.
     * @param callback receives the persisted message or request failure.
     */

    @Override
    public void sendMessage(String conversationId, String content, List<Attachment> attachments, String clientMessageId, Callback<Message> callback) {
        sendMessage(conversationId, content, null, attachments, clientMessageId, callback);
    }
    /**
     * Sends a message to REST and maps the persisted server representation.
     *
     * @param conversationId destination conversation.
     * @param content message text.
     * @param replyToId optional message identifier being replied to.
     * @param attachments optional uploaded attachments to include.
     * @param clientMessageId stable client-generated identifier used for idempotent submission.
     * @param callback receives the persisted message or request failure.
     */

    @Override
    public void sendMessage(String conversationId, String content, String replyToId, List<Attachment> attachments, String clientMessageId, Callback<Message> callback) {
        List<AttachmentRequestDto> attachmentDtos = null;
        if (attachments != null) {
            attachmentDtos = new ArrayList<>();
            for (Attachment a : attachments) {
                // Preserve the server-issued pending upload ID; the backend uses it to verify ownership.
                // Existing message attachments must be uploaded again before they can be sent as new attachments.
                attachmentDtos.add(new AttachmentRequestDto(
                        a.getId(),
                        a.getType().name(),
                        a.getMediaType(),
                        a.getUrl(),
                        a.getThumbnailUrl(),
                        a.getFileName(),
                        a.getFileSize()
                ));
            }
        }

        SendMessageRequestDto request = new SendMessageRequestDto(content, clientMessageId, replyToId, attachmentDtos);
        messageService.sendMessage(conversationId, request).enqueue(new retrofit2.Callback<MessageResponseDto>() {
            @Override
            public void onResponse(Call<MessageResponseDto> call, Response<MessageResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(mapDto(response.body()));
                } else {
                    callback.onError(new Exception("API Error"));
                }
            }

            @Override
            public void onFailure(Call<MessageResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
    /**
     * Uploads a local file as multipart data and reports transfer progress.
     *
     * @param file local attachment file.
     *
     * @param callback receives progress, the uploaded attachment, or failure.
     */

    @Override
    public void uploadAttachment(File file, UploadCallback<Attachment> callback) {
        String contentType = "application/octet-stream";
        if (file.getName().endsWith(".jpg") || file.getName().endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (file.getName().endsWith(".png")) {
            contentType = "image/png";
        } else if (file.getName().endsWith(".mp4")) {
            contentType = "video/mp4";
        }
        
        RequestBody requestFile = new ProgressRequestBody(file, contentType, callback);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        messageService.uploadAttachment(body).enqueue(new retrofit2.Callback<AttachmentResponseDto>() {
            @Override
            public void onResponse(Call<AttachmentResponseDto> call, Response<AttachmentResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(mapAttachment(response.body()));
                } else {
                    callback.onError(new Exception("Upload failed with code: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<AttachmentResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
    /**
     * Updates a persisted message through REST.
     *
     * @param conversationId conversation containing the message.
     *
     * @param messageId identifier of the message to edit.
     *
     * @param content replacement message text.
     *
     * @param callback receives the updated message or request failure.
     */

    @Override
    public void editMessage(String conversationId, String messageId, String content, Callback<Message> callback) {
        messageService.editMessage(conversationId, messageId, new EditMessageRequestDto(content)).enqueue(new retrofit2.Callback<MessageResponseDto>() {
            @Override
            public void onResponse(Call<MessageResponseDto> call, Response<MessageResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(mapDto(response.body()));
                } else {
                    callback.onError(new Exception("API Error"));
                }
            }

            @Override
            public void onFailure(Call<MessageResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
    /**
     * Deletes a persisted message through REST.
     *
     * @param conversationId conversation containing the message.
     *
     * @param messageId identifier of the message to delete.
     *
     * @param callback receives completion or request failure.
     */

    @Override
    public void deleteMessage(String conversationId, String messageId, Callback<Void> callback) {
        messageService.deleteMessage(conversationId, messageId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(new Exception("API Error"));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
    /**
     * Adds or replaces the current user's reaction to a message.
     *
     * @param conversationId conversation containing the message.
     *
     * @param messageId target message identifier.
     *
     * @param reaction reaction value to add.
     *
     * @param callback receives completion or request failure.
     */

    @Override
    public void addReaction(String conversationId, String messageId, String reaction, Callback<Void> callback) {
        messageService.addReaction(conversationId, messageId, new com.app.chatapp.conversation.infrastructure.network.dto.ReactionRequestDto(reaction)).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(new Exception("API Error: " + response.code()));
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
    /**
     * Removes the current user's reaction from a message.
     *
     * @param conversationId conversation containing the message.
     *
     * @param messageId target message identifier.
     *
     * @param callback receives completion or request failure.
     */

    @Override
    public void removeReaction(String conversationId, String messageId, Callback<Void> callback) {
        messageService.removeReaction(conversationId, messageId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(new Exception("API Error: " + response.code()));
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
}
