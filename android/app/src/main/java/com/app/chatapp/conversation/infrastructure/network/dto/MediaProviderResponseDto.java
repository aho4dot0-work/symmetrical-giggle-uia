package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class MediaProviderResponseDto {
    @SerializedName("data")
    private List<GiphyData> data;

    @SerializedName("results")
    private List<KlipyResult> results;

    public List<GiphyData> getData() { return data; }
    public List<KlipyResult> getResults() { return results; }

    public static class GiphyData {
        @SerializedName("images")
        private Map<String, ImageDetails> images;
        public Map<String, ImageDetails> getImages() { return images; }
    }

    public static class ImageDetails {
        @SerializedName("url")
        private String url;
        public String getUrl() { return url; }
    }

    public static class KlipyResult {
        @SerializedName("media_formats")
        private Map<String, MediaDetails> mediaFormats;
        public Map<String, MediaDetails> getMediaFormats() { return mediaFormats; }
    }

    public static class MediaDetails {
        @SerializedName("url")
        private String url;
        public String getUrl() { return url; }
    }
}
