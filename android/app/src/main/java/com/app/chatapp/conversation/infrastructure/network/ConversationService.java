package com.app.chatapp.conversation.infrastructure.network;

import com.app.chatapp.conversation.infrastructure.network.dto.ConversationResponseDto;
import com.app.chatapp.shared.network.PaginatedResponse;
import java.util.List;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Path;
import retrofit2.http.Part;
import retrofit2.http.Multipart;

public interface ConversationService {
    @GET("api/v1/communication/conversations")
    Call<PaginatedResponse<ConversationResponseDto>> getConversations(
            @Query("page") int page,
            @Query("size") int size,
            @Query("type") String type
    );

    @POST("api/v1/communication/conversations/direct")
    Call<ConversationResponseDto> createDirectConversation(@Query("with") String userId);

    @GET("api/v1/communication/conversations/direct/exists")
    Call<ConversationResponseDto> checkDirectConversation(@Query("with") String userId);

    @GET("api/v1/communication/conversations/{conversationId}")
    Call<ConversationResponseDto> getConversation(@Path("conversationId") String conversationId);

    @Multipart
    @POST("api/v1/communication/conversations/{conversationId}/wallpaper")
    Call<ConversationResponseDto> uploadWallpaper(
            @Path("conversationId") String conversationId,
            @Part MultipartBody.Part file
    );
}
