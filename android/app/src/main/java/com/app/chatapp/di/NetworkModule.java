package com.app.chatapp.di;

import com.app.chatapp.BuildConfig;
import com.app.chatapp.authentication.infrastructure.network.AuthService;
import com.app.chatapp.authentication.infrastructure.network.TokenRefreshAuthenticator;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import com.app.chatapp.conversation.infrastructure.network.ConversationService;
import com.app.chatapp.conversation.infrastructure.network.MessageService;
import com.app.chatapp.conversation.infrastructure.realtime.ConversationRealtimeClient;
import com.app.chatapp.engagement.infrastructure.network.NotificationService;
import com.app.chatapp.core.network.PresenceService;
import com.app.chatapp.relationship.infrastructure.network.SocialService;
import com.app.chatapp.conversation.infrastructure.network.MediaProviderService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dagger.Module;
import dagger.Provides;
import java.util.concurrent.TimeUnit;
import javax.inject.Named;
import javax.inject.Singleton;
import okhttp3.Authenticator;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Module
public class NetworkModule {

    @Provides
    @Singleton
    public static Gson provideGson() {
        return new GsonBuilder().create();
    }

    @Provides
    @Singleton
    public static HttpLoggingInterceptor provideLoggingInterceptor() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return interceptor;
    }

    @Provides
    @Singleton
    @Named("refreshClient")
    public static OkHttpClient provideRefreshOkHttpClient(HttpLoggingInterceptor loggingInterceptor) {
        return new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .readTimeout(30, TimeUnit.SECONDS)
                .connectTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    @Provides
    @Singleton
    public static Authenticator provideTokenRefreshAuthenticator(
            AuthPreferences authPreferences,
            @Named("refreshClient") OkHttpClient refreshClient,
            Gson gson) {
        Retrofit refreshRetrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(refreshClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        AuthService refreshService = refreshRetrofit.create(AuthService.class);
        return new TokenRefreshAuthenticator(authPreferences, refreshService);
    }

    @Provides
    @Singleton
    public static OkHttpClient provideOkHttpClient(
            AuthPreferences authPreferences,
            Authenticator tokenRefreshAuthenticator,
            HttpLoggingInterceptor loggingInterceptor) {
        return new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    String accessToken = authPreferences.getAccessToken();
                    okhttp3.Request request = chain.request();
                    if (accessToken != null && !accessToken.isEmpty()) {
                        request = request.newBuilder()
                                .header("Authorization", "Bearer " + accessToken)
                                .build();
                    }
                    return chain.proceed(request);
                })
                .authenticator(tokenRefreshAuthenticator)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    @Provides
    @Singleton
    public static Retrofit provideRetrofit(OkHttpClient okHttpClient, Gson gson) {
        return new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Provides
    @Singleton
    public static AuthService provideAuthService(Retrofit retrofit) {
        return retrofit.create(AuthService.class);
    }

    @Provides
    @Singleton
    public static ConversationService provideConversationService(Retrofit retrofit) {
        return retrofit.create(ConversationService.class);
    }

    /**
     * Provides the authenticated WebSocket client for active conversation subscriptions.
     *
     * @param okHttpClient application network client
     * @param authPreferences token storage
     * @return singleton conversation real-time client
     */
    @Provides
    @Singleton
    public static ConversationRealtimeClient provideConversationRealtimeClient(
            OkHttpClient okHttpClient,
            AuthPreferences authPreferences) {
        return new ConversationRealtimeClient(okHttpClient, authPreferences);
    }

    @Provides
    @Singleton
    public static MessageService provideMessageService(Retrofit retrofit) {
        return retrofit.create(MessageService.class);
    }

    @Provides
    @Singleton
    public static SocialService provideSocialService(Retrofit retrofit) {
        return retrofit.create(SocialService.class);
    }

    @Provides
    @Singleton
    public static NotificationService provideNotificationService(Retrofit retrofit) {
        return retrofit.create(NotificationService.class);
    }

    @Provides
    @Singleton
    public static PresenceService providePresenceService(Retrofit retrofit) {
        return retrofit.create(PresenceService.class);
    }

    @Provides
    @Singleton
    @Named("giphy")
    public static Retrofit provideGiphyRetrofit(OkHttpClient okHttpClient, Gson gson) {
        return new Retrofit.Builder()
                .baseUrl("https://api.giphy.com/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Provides
    @Singleton
    @Named("klipy")
    public static Retrofit provideKlipyRetrofit(OkHttpClient okHttpClient, Gson gson) {
        return new Retrofit.Builder()
                .baseUrl("https://api.klipy.com/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Provides
    @Singleton
    public static MediaProviderService.Giphy provideGiphyService(@Named("giphy") Retrofit retrofit) {
        return retrofit.create(MediaProviderService.Giphy.class);
    }

    @Provides
    @Singleton
    public static MediaProviderService.Klipy provideKlipyService(@Named("klipy") Retrofit retrofit) {
        return retrofit.create(MediaProviderService.Klipy.class);
    }
}
