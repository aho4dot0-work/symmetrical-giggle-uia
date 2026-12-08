package com.app.chatapp.di;

import android.content.Context;
import com.app.chatapp.authentication.infrastructure.persistence.AuthDatabase;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.conversation.infrastructure.realtime.ConversationRealtimeClient;
import com.app.chatapp.engagement.domain.repository.NotificationRepository;
import com.app.chatapp.core.network.PresenceService;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import okhttp3.OkHttpClient;
import dagger.BindsInstance;
import dagger.Component;
import javax.inject.Singleton;

@Singleton
@Component(modules = {
        NetworkModule.class,
        PersistenceModule.class,
        RepositoryModule.class
})
public interface AppComponent {
    AuthRepository authRepository();
    ConversationRepository conversationRepository();
    MessageRepository messageRepository();
    ConversationRealtimeClient conversationRealtimeClient();
    SocialRepository socialRepository();
    NotificationRepository notificationRepository();
    PresenceService presenceService();
    com.app.chatapp.conversation.domain.repository.MediaProviderRepository mediaProviderRepository();
    AuthPreferences authPreferences();
    AuthDatabase authDatabase();
    OkHttpClient okHttpClient();

    @Component.Factory
    interface Factory {
        AppComponent create(@BindsInstance Context context);
    }
}
