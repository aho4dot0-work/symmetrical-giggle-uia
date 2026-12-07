package com.app.chatapp.di;

import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.authentication.infrastructure.network.AuthService;
import com.app.chatapp.authentication.infrastructure.persistence.AuthDatabase;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import com.app.chatapp.authentication.infrastructure.repository.AuthRepositoryImpl;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.conversation.infrastructure.network.ConversationService;
import com.app.chatapp.conversation.infrastructure.network.MessageService;
import com.app.chatapp.conversation.infrastructure.repository.ConversationRepositoryImpl;
import com.app.chatapp.conversation.infrastructure.repository.MessageRepositoryImpl;
import com.app.chatapp.engagement.domain.repository.NotificationRepository;
import com.app.chatapp.engagement.infrastructure.network.NotificationService;
import com.app.chatapp.engagement.infrastructure.repository.NotificationRepositoryImpl;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import com.app.chatapp.relationship.infrastructure.network.SocialService;
import com.app.chatapp.relationship.infrastructure.repository.SocialRepositoryImpl;
import com.app.chatapp.conversation.domain.repository.MediaProviderRepository;
import com.app.chatapp.conversation.infrastructure.network.MediaProviderService;
import com.app.chatapp.conversation.infrastructure.repository.MediaProviderRepositoryImpl;
import dagger.Module;
import dagger.Provides;
import javax.inject.Singleton;

@Module
public class RepositoryModule {

    @Provides
    @Singleton
    public static AuthRepository provideAuthRepository(
            AuthService authService,
            AuthPreferences authPreferences,
            AuthDatabase authDatabase) {
        return new AuthRepositoryImpl(authService, authPreferences, authDatabase.authUserDao());
    }

    @Provides
    @Singleton
    public static ConversationRepository provideConversationRepository(
            ConversationService conversationService,
            AuthRepository authRepository) {
        return new ConversationRepositoryImpl(conversationService, authRepository);
    }

    @Provides
    @Singleton
    public static MessageRepository provideMessageRepository(
            MessageService messageService) {
        return new MessageRepositoryImpl(messageService);
    }

    @Provides
    @Singleton
    public static SocialRepository provideSocialRepository(
            SocialService socialService) {
        return new SocialRepositoryImpl(socialService);
    }

    @Provides
    @Singleton
    public static NotificationRepository provideNotificationRepository(
            NotificationService notificationService) {
        return new NotificationRepositoryImpl(notificationService);
    }

    @Provides
    @Singleton
    public static MediaProviderRepository provideMediaProviderRepository(
            MediaProviderService.Giphy giphyService,
            MediaProviderService.Klipy klipyService) {
        return new MediaProviderRepositoryImpl(giphyService, klipyService);
    }
}
