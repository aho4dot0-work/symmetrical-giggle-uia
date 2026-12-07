package com.app.chatapp.conversation.infrastructure.network;

import com.app.chatapp.conversation.infrastructure.network.dto.MediaProviderResponseDto;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MediaProviderService {
    
    interface Giphy {
        @GET("v1/gifs/trending")
        Call<MediaProviderResponseDto> getTrendingGifs(@Query("api_key") String apiKey, @Query("limit") int limit, @Query("offset") int offset);

        @GET("v1/gifs/search")
        Call<MediaProviderResponseDto> searchGifs(@Query("api_key") String apiKey, @Query("q") String query, @Query("limit") int limit, @Query("offset") int offset);

        @GET("v1/stickers/trending")
        Call<MediaProviderResponseDto> getTrendingStickers(@Query("api_key") String apiKey, @Query("limit") int limit, @Query("offset") int offset);

        @GET("v1/stickers/search")
        Call<MediaProviderResponseDto> searchStickers(@Query("api_key") String apiKey, @Query("q") String query, @Query("limit") int limit, @Query("offset") int offset);
    }

    interface Klipy {
        @GET("v1/gif/trending")
        Call<MediaProviderResponseDto> getTrendingGifs(@Query("api_key") String apiKey, @Query("limit") int limit, @Query("offset") int offset);

        @GET("v1/gif/search")
        Call<MediaProviderResponseDto> searchGifs(@Query("api_key") String apiKey, @Query("q") String query, @Query("limit") int limit, @Query("offset") int offset);

        @GET("v1/sticker/trending")
        Call<MediaProviderResponseDto> getTrendingStickers(@Query("api_key") String apiKey, @Query("limit") int limit, @Query("offset") int offset);

        @GET("v1/sticker/search")
        Call<MediaProviderResponseDto> searchStickers(@Query("api_key") String apiKey, @Query("q") String query, @Query("limit") int limit, @Query("offset") int offset);
    }
}
