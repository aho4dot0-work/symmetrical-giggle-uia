package com.app.chatapp.conversation.infrastructure.repository;

import com.app.chatapp.BuildConfig;
import com.app.chatapp.conversation.domain.repository.MediaProviderRepository;
import com.app.chatapp.conversation.infrastructure.network.MediaProviderService;
import com.app.chatapp.conversation.infrastructure.network.dto.MediaProviderResponseDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Response;

public class MediaProviderRepositoryImpl implements MediaProviderRepository {
    private final MediaProviderService.Giphy giphyService;
    private final MediaProviderService.Klipy klipyService;
    private final String giphyApiKey = BuildConfig.GIPHY_API_KEY;
    private final String klipyApiKey = BuildConfig.KLIPY_API_KEY;

    public MediaProviderRepositoryImpl(MediaProviderService.Giphy giphyService, MediaProviderService.Klipy klipyService) {
        this.giphyService = giphyService;
        this.klipyService = klipyService;
    }

    @Override
    public void getTrendingGifs(int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (giphyApiKey == null || giphyApiKey.isEmpty()) {
            fetchTrendingGifsKlipy(limit, offset, callback);
            return;
        }
        giphyService.getTrendingGifs(giphyApiKey, limit, offset).enqueue(new retrofit2.Callback<MediaProviderResponseDto>() {
            @Override
            public void onResponse(Call<MediaProviderResponseDto> call, Response<MediaProviderResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(parseGiphyUrls(response.body()));
                } else if (shouldFallback(response.code())) {
                    fetchTrendingGifsKlipy(limit, offset, callback);
                } else {
                    callback.onError(new Exception("Giphy error: " + response.code()));
                }
            }
            @Override
            public void onFailure(Call<MediaProviderResponseDto> call, Throwable t) {
                fetchTrendingGifsKlipy(limit, offset, callback);
            }
        });
    }

    @Override
    public void searchGifs(String query, int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (giphyApiKey == null || giphyApiKey.isEmpty()) {
            fetchSearchGifsKlipy(query, limit, offset, callback);
            return;
        }
        giphyService.searchGifs(giphyApiKey, query, limit, offset).enqueue(new retrofit2.Callback<MediaProviderResponseDto>() {
            @Override
            public void onResponse(Call<MediaProviderResponseDto> call, Response<MediaProviderResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(parseGiphyUrls(response.body()));
                } else if (shouldFallback(response.code())) {
                    fetchSearchGifsKlipy(query, limit, offset, callback);
                } else {
                    callback.onError(new Exception("Giphy error: " + response.code()));
                }
            }
            @Override
            public void onFailure(Call<MediaProviderResponseDto> call, Throwable t) {
                fetchSearchGifsKlipy(query, limit, offset, callback);
            }
        });
    }

    @Override
    public void getTrendingStickers(int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (giphyApiKey == null || giphyApiKey.isEmpty()) {
            fetchTrendingStickersKlipy(limit, offset, callback);
            return;
        }
        giphyService.getTrendingStickers(giphyApiKey, limit, offset).enqueue(new retrofit2.Callback<MediaProviderResponseDto>() {
            @Override
            public void onResponse(Call<MediaProviderResponseDto> call, Response<MediaProviderResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(parseGiphyUrls(response.body()));
                } else if (shouldFallback(response.code())) {
                    fetchTrendingStickersKlipy(limit, offset, callback);
                } else {
                    callback.onError(new Exception("Giphy error: " + response.code()));
                }
            }
            @Override
            public void onFailure(Call<MediaProviderResponseDto> call, Throwable t) {
                fetchTrendingStickersKlipy(limit, offset, callback);
            }
        });
    }

    @Override
    public void searchStickers(String query, int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (giphyApiKey == null || giphyApiKey.isEmpty()) {
            fetchSearchStickersKlipy(query, limit, offset, callback);
            return;
        }
        giphyService.searchStickers(giphyApiKey, query, limit, offset).enqueue(new retrofit2.Callback<MediaProviderResponseDto>() {
            @Override
            public void onResponse(Call<MediaProviderResponseDto> call, Response<MediaProviderResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(parseGiphyUrls(response.body()));
                } else if (shouldFallback(response.code())) {
                    fetchSearchStickersKlipy(query, limit, offset, callback);
                } else {
                    callback.onError(new Exception("Giphy error: " + response.code()));
                }
            }
            @Override
            public void onFailure(Call<MediaProviderResponseDto> call, Throwable t) {
                fetchSearchStickersKlipy(query, limit, offset, callback);
            }
        });
    }

    private boolean shouldFallback(int statusCode) {
        return statusCode == 429 || statusCode >= 500 || statusCode == 401 || statusCode == 403;
    }

    private void fetchTrendingGifsKlipy(int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (klipyApiKey == null || klipyApiKey.isEmpty()) {
            callback.onError(new Exception("No media provider available"));
            return;
        }
        klipyService.getTrendingGifs(klipyApiKey, limit, offset).enqueue(new KlipyCallback(callback));
    }

    private void fetchSearchGifsKlipy(String query, int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (klipyApiKey == null || klipyApiKey.isEmpty()) {
            callback.onError(new Exception("No media provider available"));
            return;
        }
        klipyService.searchGifs(klipyApiKey, query, limit, offset).enqueue(new KlipyCallback(callback));
    }

    private void fetchTrendingStickersKlipy(int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (klipyApiKey == null || klipyApiKey.isEmpty()) {
            callback.onError(new Exception("No media provider available"));
            return;
        }
        klipyService.getTrendingStickers(klipyApiKey, limit, offset).enqueue(new KlipyCallback(callback));
    }

    private void fetchSearchStickersKlipy(String query, int limit, int offset, MediaProviderRepository.Callback<List<String>> callback) {
        if (klipyApiKey == null || klipyApiKey.isEmpty()) {
            callback.onError(new Exception("No media provider available"));
            return;
        }
        klipyService.searchStickers(klipyApiKey, query, limit, offset).enqueue(new KlipyCallback(callback));
    }

    private class KlipyCallback implements retrofit2.Callback<MediaProviderResponseDto> {
        private final MediaProviderRepository.Callback<List<String>> callback;
        KlipyCallback(MediaProviderRepository.Callback<List<String>> callback) { this.callback = callback; }
        @Override
        public void onResponse(Call<MediaProviderResponseDto> call, Response<MediaProviderResponseDto> response) {
            if (response.isSuccessful() && response.body() != null) {
                callback.onSuccess(parseKlipyUrls(response.body()));
            } else {
                callback.onError(new Exception("Klipy error: " + response.code()));
            }
        }
        @Override public void onFailure(Call<MediaProviderResponseDto> call, Throwable t) { callback.onError(t); }
    }

    private List<String> parseGiphyUrls(MediaProviderResponseDto body) {
        List<String> urls = new ArrayList<>();
        List<MediaProviderResponseDto.GiphyData> data = body.getData();
        if (data != null) {
            for (MediaProviderResponseDto.GiphyData item : data) {
                Map<String, MediaProviderResponseDto.ImageDetails> images = item.getImages();
                if (images != null) {
                    MediaProviderResponseDto.ImageDetails fixedHeight = images.get("fixed_height");
                    if (fixedHeight != null && fixedHeight.getUrl() != null) {
                        urls.add(fixedHeight.getUrl());
                    }
                }
            }
        }
        return urls;
    }

    private List<String> parseKlipyUrls(MediaProviderResponseDto body) {
        List<String> urls = new ArrayList<>();
        List<MediaProviderResponseDto.KlipyResult> results = body.getResults();
        if (results != null) {
            for (MediaProviderResponseDto.KlipyResult item : results) {
                Map<String, MediaProviderResponseDto.MediaDetails> mediaFormats = item.getMediaFormats();
                if (mediaFormats != null) {
                    MediaProviderResponseDto.MediaDetails gif = mediaFormats.get("gif");
                    if (gif != null && gif.getUrl() != null) {
                        urls.add(gif.getUrl());
                    }
                }
            }
        } else if (body.getData() != null) {
            return parseGiphyUrls(body);
        }
        return urls;
    }
}
