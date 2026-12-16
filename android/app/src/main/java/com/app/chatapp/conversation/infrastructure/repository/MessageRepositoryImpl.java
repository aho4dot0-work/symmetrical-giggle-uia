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
    /** Retrofit service for message and attachment endpoints. */
    private final MessageService messageService;

    /**
     * Creates the repository with its REST service.
     *
     * @param messageService Retrofit service used for message operations
     */
    public MessageRepositoryImpl(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Streams an attachment file to OkHttp while reporting upload progress.
     */
    private static class ProgressRequestBody extends RequestBody {
        /** Local file streamed as the multipart request body. */
        private final File file;
        /** MIME type assigned to the uploaded file. */
        private final String contentType;
        /** Optional listener receiving upload progress updates. */
        private final UploadCallback<?> callback;
        /** Maximum number of file bytes read per streaming iteration. */
        private static final int DEFAULT_BUFFER_SIZE = 4096;

        /**
         * Creates a streaming request body for an attachment upload.
         *
         * @param file local file to stream
         * @param contentType MIME type sent to the server
         * @param callback optional upload progress listener
         */
        public ProgressRequestBody(File file, String contentType, UploadCallback<?> callback) {
            this.file = file;
            this.contentType = contentType;
            this.callback = callback;
        }

        /** @return parsed media type for the attachment */
        @Override
        public MediaType contentType() {
            return MediaType.parse(contentType);
        }

        /** @return number of bytes in the attachment */
        @Override
        public long contentLength() {
            return file.length();
        }

        /**
         * Streams file bytes to the request sink and reports upload progress.
         *
         * @param sink destination request-body sink
         * @throws IOException when reading the file or writing to the sink fails
         */
        @Override
        public void writeTo(BufferedSink sink) throws IOException {
            long fileLength = file.length();
            byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
            long uploaded = 0;

            try (FileInputStream in = new FileInputStream(file)) {
                int read;
                while ((read = in.read(buffer)) != -1) {
                    uploaded += read;
                    sink.write(buffer, 0, read);
                    if (callback != null) {
                        int progress = (int) (100 * uploaded / fileLength);
                        callback.onProgress(progress);
                    }
                }
            }
        }
    }

    /**
     * Maps an attachment response DTO to the domain model.
     *
     * @param dto attachment response received from the API
     * @return mapped attachment
     */
    private Attachment mapAttachment(AttachmentResponseDto dto) {
        return new Attachment(
                dto.getId(),
                Attachment.Type.valueOf(dto.getType()),
                dto.getMediaType(),
                dto.getUrl(),
                dto.getThumbnailUrl(),
                dto.getFileName(),
                dto.getFileSize()
        );
    }

    /**
     * Maps a message response DTO, including reply, attachments, and reactions.
     *
     * @param dto message response received from the API
     * @return mapped message, or null when the DTO is null
     */
    private Message mapDto(MessageResponseDto dto) {
        if (dto == null) return null;

        List<Attachment> attachments = null;
        if (dto.getAttachments() != null) {
            attachments = new ArrayList<>();
            for (AttachmentResponseDto adto : dto.getAttachments()) {
                attachments.add(mapAttachment(adto));
            }
        }

        List<com.app.chatapp.conversation.domain.model.Reaction> reactions = null;
        if (dto.getReactions() != null) {
            reactions = new ArrayList<>();
            for (com.app.chatapp.conversation.infrastructure.network.dto.ReactionResponseDto rdto : dto.getReactions()) {
                reactions.add(new com.app.chatapp.conversation.domain.model.Reaction(
                        rdto.getUserId(),
                        rdto.getReaction(),
                        DateUtils.parseIso(rdto.getCreatedAt())
                ));
            }
        }

        return new Message(
                dto.getId(),
                dto.getContent(),
                dto.getSenderId(),
                dto.getClientMessageId(),
                DateUtils.parseIso(dto.getCreatedAt()),
                dto.getStatus(),
                dto.getEditedAt() != null ? DateUtils.parseIso(dto.getEditedAt()) : null,
                dto.getDeletedAt() != null ? DateUtils.parseIso(dto.getDeletedAt()) : null,
                dto.getReplyToId(),
                mapDto(dto.getReplyTo()),
                attachments,
                reactions
        );
    }

    /**
     * Loads a paginated message list from REST.
     *
     * @param conversationId conversation whose messages are requested
     * @param page zero-based page index
     * @param size maximum number of messages in the page
     * @param callback receives mapped messages or request failure
     */
    @Override
    public void getMessages(String conversationId, int page, int size, Callback<List<Message>> callback) {
        messageService.getMessages(conversationId, page, size).enqueue(new retrofit2.Callback<PaginatedResponse<MessageResponseDto>>() {
            @Override
            public void onResponse(Call<PaginatedResponse<MessageResponseDto>> call, Response<PaginatedResponse<MessageResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Message> messages = new ArrayList<>();
                    for (MessageResponseDto dto : response.body().getItems()) {
                        messages.add(mapDto(dto));
                    }
                    callback.onSuccess(messages);
                } else {
                    callback.onError(new Exception("API Error"));
                }
            }

            @Override
            public void onFailure(Call<PaginatedResponse<MessageResponseDto>> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    /**
     * Loads messages changed after the supplied composite synchronization cursor.
     *
     * @param conversationId conversation to synchronize
     * @param after timestamp boundary used as the lower bound
     * @param afterId optional identifier boundary for messages sharing the timestamp
     * @param callback receives changed messages or request failure
     */
    @Override
    public void syncMessages(
            String conversationId, String after, String afterId, Callback<List<Message>> callback) {
        Call<List<MessageResponseDto>> call =
                messageService.syncMessages(conversationId, after, afterId);
        call.enqueue(new retrofit2.Callback<List<MessageResponseDto>>() {
            @Override
            public void onResponse(Call<List<MessageResponseDto>> call, Response<List<MessageResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Message> messages = new ArrayList<>();
                    for (MessageResponseDto dto : response.body()) {
                        messages.add(mapDto(dto));
                    }
                    callback.onSuccess(messages);
                } else {
                    callback.onError(new Exception("API Error"));
                }
            }

            @Override
            public void onFailure(Call<List<MessageResponseDto>> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    /**
     * Parses a versioned server event and maps its message payload into the domain model.
     *
     * @param eventJson serialized event envelope received from the WebSocket
     * @param callback receives the mapped message or a parsing error
     */
    /**
     * Validates a versioned real-time event and maps its payload to a message.
     *
     * @param expectedConversationId conversation currently subscribed by the client
     * @param eventJson serialized server event envelope
     * @param callback receives the mapped message or validation failure
     */
    @Override
    public void handleRealtimeEvent(String expectedConversationId, String eventJson, Callback<Message> callback) {
        try {
            JsonObject event = JsonParser.parseString(eventJson).getAsJsonObject();
            int schemaVersion = event.has("schemaVersion") ? event.get("schemaVersion").getAsInt() : 0;
            if (schemaVersion != 1) {
                callback.onError(new IllegalArgumentException("Unsupported real-time event schema version"));
                return;
            }
            String eventType = event.has("eventType") ? event.get("eventType").getAsString() : "";
            if (!"MESSAGE_CREATED".equals(eventType)
                    && !"MESSAGE_UPDATED".equals(eventType)
                    && !"MESSAGE_DELETED".equals(eventType)) {
                callback.onError(new IllegalArgumentException("Unsupported real-time event type"));
                return;
            }
            String eventConversationId = event.has("conversationId") ? event.get("conversationId").getAsString() : "";
            if (!expectedConversationId.equals(eventConversationId)) {
                callback.onError(new IllegalArgumentException("Real-time event conversation does not match subscription"));
                return;
            }
            JsonObject payload = event.getAsJsonObject("payload");
            if (payload == null) {
                callback.onError(new IllegalArgumentException("Real-time event payload is missing"));
                return;
            }
            MessageResponseDto dto = new Gson().fromJson(payload, MessageResponseDto.class);
            Message message = mapDto(dto);
            if (message == null || message.getId() == null) {
                callback.onError(new IllegalArgumentException("Real-time event has no message identifier"));
                return;
            }
            callback.onSuccess(message);
        } catch (RuntimeException exception) {
            callback.onError(exception);
        }
    }

    /**
     * Sends a text message without attachments or a reply target.
     *
     * @param conversationId destination conversation
     * @param content message text
     * @param callback receives the persisted message or request failure
     */
    @Override
    public void sendMessage(String conversationId, String content, Callback<Message> callback) {
        sendMessage(conversationId, content, (List<Attachment>) null, callback);
    }

    /**
     * Sends a message with attachments and a generated idempotency identifier.
     *
     * @param conversationId destination conversation
     * @param content message text
     * @param attachments uploaded attachments to include
     * @param callback receives the persisted message or request failure
     */
    @Override
    public void sendMessage(String conversationId, String content, List<Attachment> attachments, Callback<Message> callback) {
        sendMessage(conversationId, content, attachments, "client-" + System.currentTimeMillis(), callback);
    }

    /**
     * Sends a reply without attachments using a generated idempotency identifier.
     *
     * @param conversationId destination conversation
     * @param content message text
     * @param replyToId identifier of the message being replied to
     * @param callback receives the persisted message or request failure
     */
    @Override
    public void sendMessage(String conversationId, String content, String replyToId, Callback<Message> callback) {
        sendMessage(conversationId, content, replyToId, null, "client-" + System.currentTimeMillis(), callback);
    }

    /**
     * Sends a message with attachments and a caller-supplied idempotency identifier.
     *
     * @param conversationId destination conversation
     * @param content message text
     * @param attachments uploaded attachments to include
     * @param clientMessageId stable client-generated identifier for idempotent submission
     * @param callback receives the persisted message or request failure
     */
    @Override
    public void sendMessage(String conversationId, String content, List<Attachment> attachments, String clientMessageId, Callback<Message> callback) {
        sendMessage(conversationId, content, null, attachments, clientMessageId, callback);
    }

    /**
     * Sends a message with optional reply and attachments using the supplied idempotency identifier.
     *
     * @param conversationId destination conversation
     * @param content message text
     * @param replyToId optional identifier of the message being replied to
     * @param attachments uploaded attachments to include
     * @param clientMessageId stable client-generated identifier for idempotent submission
     * @param callback receives the persisted message or request failure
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
     * @param file local attachment file
     * @param callback receives progress, uploaded attachment, or failure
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
     * @param conversationId conversation containing the message
     * @param messageId identifier of the message to edit
     * @param content replacement message text
     * @param callback receives the updated message or request failure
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
     * @param conversationId conversation containing the message
     * @param messageId identifier of the message to delete
     * @param callback receives completion or request failure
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
     * @param conversationId conversation containing the message
     * @param messageId target message identifier
     * @param reaction reaction value to add
     * @param callback receives completion or request failure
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
     * @param conversationId conversation containing the message
     * @param messageId target message identifier
     * @param callback receives completion or request failure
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
