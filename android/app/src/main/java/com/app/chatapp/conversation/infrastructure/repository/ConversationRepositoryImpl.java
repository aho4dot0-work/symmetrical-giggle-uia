package com.app.chatapp.conversation.infrastructure.repository;

import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.infrastructure.network.ConversationService;
import com.app.chatapp.conversation.infrastructure.network.dto.ConversationResponseDto;
import com.app.chatapp.conversation.infrastructure.network.dto.ParticipantResponseDto;
import com.app.chatapp.core.utils.DateUtils;
import com.app.chatapp.shared.network.PaginatedResponse;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;

public class ConversationRepositoryImpl implements ConversationRepository {
    private final ConversationService conversationService;
    private final AuthRepository authRepository;

    public ConversationRepositoryImpl(ConversationService conversationService, AuthRepository authRepository) {
        this.conversationService = conversationService;
        this.authRepository = authRepository;
    }

    @Override
    public void getConversations(int page, int size, String type, Callback<List<Conversation>> callback) {
        String currentUserId = authRepository.getCurrentUserId();

        conversationService.getConversations(page, size, type).enqueue(new retrofit2.Callback<PaginatedResponse<ConversationResponseDto>>() {
            @Override
            public void onResponse(Call<PaginatedResponse<ConversationResponseDto>> call, Response<PaginatedResponse<ConversationResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Conversation> conversations = new ArrayList<>();
                    for (ConversationResponseDto dto : response.body().getItems()) {
                        conversations.add(mapDtoToModel(dto, currentUserId));
                    }
                    callback.onSuccess(conversations);
                } else {
                    callback.onError(new Exception("API Error"));
                }
            }

            @Override
            public void onFailure(Call<PaginatedResponse<ConversationResponseDto>> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void createDirectConversation(String userId, Callback<Conversation> callback) {
        String currentUserId = authRepository.getCurrentUserId();
        conversationService.createDirectConversation(userId).enqueue(new retrofit2.Callback<ConversationResponseDto>() {
            @Override
            public void onResponse(Call<ConversationResponseDto> call, Response<ConversationResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(mapDtoToModel(response.body(), currentUserId));
                } else {
                    callback.onError(new Exception("API Error creating conversation"));
                }
            }

            @Override
            public void onFailure(Call<ConversationResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void checkDirectConversation(String userId, Callback<Conversation> callback) {
        String currentUserId = authRepository.getCurrentUserId();
        conversationService.checkDirectConversation(userId).enqueue(new retrofit2.Callback<ConversationResponseDto>() {
            @Override
            public void onResponse(Call<ConversationResponseDto> call, Response<ConversationResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(mapDtoToModel(response.body(), currentUserId));
                } else {
                    callback.onSuccess(null); // Not found is success but null
                }
            }

            @Override
            public void onFailure(Call<ConversationResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void getConversation(String conversationId, Callback<Conversation> callback) {
        String currentUserId = authRepository.getCurrentUserId();
        conversationService.getConversation(conversationId).enqueue(new retrofit2.Callback<ConversationResponseDto>() {
            @Override
            public void onResponse(Call<ConversationResponseDto> call, Response<ConversationResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(mapDtoToModel(response.body(), currentUserId));
                } else {
                    callback.onError(new Exception("API Error fetching conversation"));
                }
            }

            @Override
            public void onFailure(Call<ConversationResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void uploadWallpaper(String conversationId, java.io.File file, Callback<Conversation> callback) {
        String currentUserId = authRepository.getCurrentUserId();
        RequestBody requestFile = RequestBody.create(file, MediaType.parse("image/*"));
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        conversationService.uploadWallpaper(conversationId, body).enqueue(new retrofit2.Callback<ConversationResponseDto>() {
            @Override
            public void onResponse(Call<ConversationResponseDto> call, Response<ConversationResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(mapDtoToModel(response.body(), currentUserId));
                } else {
                    callback.onError(new Exception("API Error uploading wallpaper"));
                }
            }

            @Override
            public void onFailure(Call<ConversationResponseDto> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    private Conversation mapDtoToModel(ConversationResponseDto dto, String currentUserId) {
        String title = dto.getTitle();
        String avatarUrl = dto.getAvatarUrl();
        boolean isOnline = dto.isOnline();

        if (dto.getType().equals("DIRECT") && dto.getParticipants() != null) {
            for (ParticipantResponseDto p : dto.getParticipants()) {
                if (!p.getUserId().equals(currentUserId)) {
                    if (title == null || title.isEmpty()) title = p.getDisplayName();
                    if (avatarUrl == null || avatarUrl.isEmpty()) avatarUrl = p.getAvatarUrl();
                    isOnline = p.isOnline();
                    break;
                }
            }
        }

        List<Conversation.Participant> participants = new ArrayList<>();
        if (dto.getParticipants() != null) {
            for (ParticipantResponseDto p : dto.getParticipants()) {
                participants.add(new Conversation.Participant(
                        p.getUserId(),
                        p.getDisplayName(),
                        p.getAvatarUrl(),
                        p.isOnline(),
                        p.getStatus(),
                        p.isFriend()
                ));
            }
        }

        return new Conversation(
                dto.getId(),
                title,
                avatarUrl,
                dto.getWallpaperUrl(),
                formatLastMessageSummary(dto.getLastMessage()),
                DateUtils.parseIso(dto.getUpdatedAt()),
                dto.getUnreadCount(),
                dto.getType(),
                isOnline,
                dto.getLastMessageStatus(),
                participants
        );
    }

    private String formatLastMessageSummary(com.app.chatapp.conversation.infrastructure.network.dto.MessageResponseDto lastMessage) {
        if (lastMessage == null) return "";

        String content = lastMessage.getContent();
        if (content != null && !content.isEmpty()) {
            return content;
        }

        if (lastMessage.getAttachments() != null && !lastMessage.getAttachments().isEmpty()) {
            com.app.chatapp.conversation.infrastructure.network.dto.AttachmentResponseDto att = lastMessage.getAttachments().get(0);
            String type = att.getType();
            if ("MEDIA".equals(type)) {
                if (att.getMediaType() != null && att.getMediaType().startsWith("video/")) return "🎥 Video";
                return "🖼 Photo";
            }
            if ("GIF".equals(type)) return "GIF";
            if ("STICKER".equals(type)) return "Sticker";
            if ("FILE".equals(type)) return "📄 " + (att.getFileName() != null ? att.getFileName() : "file");
        }

        return "";
    }
}
