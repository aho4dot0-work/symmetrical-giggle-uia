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

/**
 * Declares the authenticated REST endpoints for message and attachment operations.
 */
public interface MessageService {
    /**
     * Retrieves one page of messages from a conversation.
     *
     * @param conversationId conversation whose messages are requested
     *
     * @param page zero-based page index
     *
     * @param size maximum number of messages returned
     * @return Retrofit call representing the HTTP request
     */
    @GET("api/v1/communication/conversations/{id}/messages")
    Call<PaginatedResponse<MessageResponseDto>> getMessages(
            @Path("id") String conversationId,
            @Query("page") int page,
            @Query("size") int size
    );

    /**
     * Retrieves messages changed after a synchronization cursor.
     *
     * @param conversationId conversation to synchronize
     *
     * @param after server timestamp boundary
     * @param afterId optional identifier boundary for messages sharing the timestamp
     * @return Retrofit call representing the HTTP request
     */
    @GET("api/v1/communication/conversations/{id}/messages/sync")
    Call<List<MessageResponseDto>> syncMessages(
            @Path("id") String conversationId,
            @Query("after") String after,
            @Query("afterId") String afterId
    );

    /**
     * Creates a message in a conversation.
     *
     * @param conversationId destination conversation
     *
     * @param request message body and idempotency metadata
     * @return Retrofit call representing the HTTP request
     */
    @POST("api/v1/communication/conversations/{id}/messages")
    Call<MessageResponseDto> sendMessage(
            @Path("id") String conversationId,
            @Body SendMessageRequestDto request
    );

    /**
     * Uploads an attachment using multipart form data.
     *
     * @param file multipart attachment payload
     * @return Retrofit call representing the HTTP request
     */
    @Multipart
    @POST("api/v1/communication/attachments")
    Call<AttachmentResponseDto> uploadAttachment(
            @Part MultipartBody.Part file
    );

    /**
     * Edits an existing message.
     *
     * @param conversationId conversation containing the message
     *
     * @param messageId message to edit
     *
     * @param request replacement message content
     * @return Retrofit call representing the HTTP request
     */
    @PUT("api/v1/communication/conversations/{conversationId}/messages/{messageId}")
    Call<MessageResponseDto> editMessage(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId,
            @Body EditMessageRequestDto request
    );

    /**
     * Deletes an existing message.
     *
     * @param conversationId conversation containing the message
     *
     * @param messageId message to delete
     * @return Retrofit call representing the HTTP request
     */
    @DELETE("api/v1/communication/conversations/{conversationId}/messages/{messageId}")
    Call<Void> deleteMessage(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId
    );

    /**
     * Adds or replaces the current account's message reaction.
     *
     * @param conversationId conversation containing the message
     *
     * @param messageId target message
     *
     * @param request reaction value
     * @return Retrofit call representing the HTTP request
     */
    @POST("api/v1/communication/conversations/{conversationId}/messages/{messageId}/reactions")
    Call<Void> addReaction(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId,
            @Body com.app.chatapp.conversation.infrastructure.network.dto.ReactionRequestDto request
    );

    /**
     * Removes the current account's reaction from a message.
     *
     * @param conversationId conversation containing the message
     *
     * @param messageId target message
     * @return Retrofit call representing the HTTP request
     */
    @DELETE("api/v1/communication/conversations/{conversationId}/messages/{messageId}/reactions")
    Call<Void> removeReaction(
            @Path("conversationId") String conversationId,
            @Path("messageId") String messageId
    );
}
