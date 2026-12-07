package com.app.chatapp.conversation.infrastructure.network;

import com.app.chatapp.conversation.infrastructure.network.dto.AttachmentResponseDto;
import com.app.chatapp.conversation.infrastructure.network.dto.EditMessageRequestDto;
import com.app.chatapp.conversation.infrastructure.network.dto.MessageResponseDto;
import com.app.chatapp.conversation.infrastructure.network.dto.SendMessageRequestDto;
import com.app.chatapp.shared.network.PaginatedResponse;
import java.util.List;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MessageService {
    @GET("api/v1/communication/conversations/{id}/messages")
    Call<PaginatedResponse<MessageResponseDto>> getMessages(
            @Path("id") String conversationId,
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("api/v1/communication/conversations/{id}/messages/sync")
    Call<List<MessageResponseDto>> syncMessages(
            @Path("id") String conversationId,
            @Query("after") String after
    );

    @POST("api/v1/communication/conversations/{id}/messages")
    Call<MessageResponseDto> sendMessage(
            @Path("id") String conversationId,
            @Body SendMessageRequestDto request
    );

    @Multipart
    @POST("api/v1/communication/attachments")
    Call<AttachmentResponseDto> uploadAttachment(
            @Part MultipartBody.Part file
    );

    @PUT("api/v1/communication/conversations/{conversationId}/messages/{messageId}")
    Call<MessageResponseDto> editMessage(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId,
            @Body EditMessageRequestDto request
    );

    @DELETE("api/v1/communication/conversations/{conversationId}/messages/{messageId}")
    Call<Void> deleteMessage(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId
    );

    @POST("api/v1/communication/conversations/{conversationId}/messages/{messageId}/reactions")
    Call<Void> addReaction(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId,
            @Body com.app.chatapp.conversation.infrastructure.network.dto.ReactionRequestDto request
    );

    @DELETE("api/v1/communication/conversations/{conversationId}/messages/{messageId}/reactions")
    Call<Void> removeReaction(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId
    );
}
