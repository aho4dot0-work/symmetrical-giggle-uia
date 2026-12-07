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

public class MessageRepositoryImpl implements MessageRepository {
    private final MessageService messageService;

    public MessageRepositoryImpl(MessageService messageService) {
        this.messageService = messageService;
    }

    private static class ProgressRequestBody extends RequestBody {
        private final File file;
        private final String contentType;
        private final UploadCallback<?> callback;
        private static final int DEFAULT_BUFFER_SIZE = 4096;

        public ProgressRequestBody(File file, String contentType, UploadCallback<?> callback) {
            this.file = file;
            this.contentType = contentType;
            this.callback = callback;
        }

        @Override
        public MediaType contentType() {
            return MediaType.parse(contentType);
        }

        @Override
        public long contentLength() {
            return file.length();
        }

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

    @Override
    public void syncMessages(String conversationId, String after, Callback<List<Message>> callback) {
        Call<List<MessageResponseDto>> call = messageService.syncMessages(conversationId, after);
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

    @Override
    public void sendMessage(String conversationId, String content, Callback<Message> callback) {
        sendMessage(conversationId, content, (List<Attachment>) null, callback);
    }

    @Override
    public void sendMessage(String conversationId, String content, List<Attachment> attachments, Callback<Message> callback) {
        sendMessage(conversationId, content, attachments, "client-" + System.currentTimeMillis(), callback);
    }

    @Override
    public void sendMessage(String conversationId, String content, String replyToId, Callback<Message> callback) {
        sendMessage(conversationId, content, replyToId, null, "client-" + System.currentTimeMillis(), callback);
    }

    @Override
    public void sendMessage(String conversationId, String content, List<Attachment> attachments, String clientMessageId, Callback<Message> callback) {
        sendMessage(conversationId, content, null, attachments, clientMessageId, callback);
    }

    @Override
    public void sendMessage(String conversationId, String content, String replyToId, List<Attachment> attachments, String clientMessageId, Callback<Message> callback) {
        List<AttachmentRequestDto> attachmentDtos = null;
        if (attachments != null) {
            attachmentDtos = new ArrayList<>();
            for (Attachment a : attachments) {
                // Use a new ID for forwarded attachments to avoid unique constraint violations on the backend.
                // If it's a new upload, the ID returned by the upload API is also fine to replace.
                String newId = java.util.UUID.randomUUID().toString().replace("-", "");
                attachmentDtos.add(new AttachmentRequestDto(
                        newId,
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
