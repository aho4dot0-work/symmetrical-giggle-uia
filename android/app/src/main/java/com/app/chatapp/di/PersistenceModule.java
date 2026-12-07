package com.app.chatapp.di;

import android.content.Context;
import androidx.room.Room;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import com.app.chatapp.authentication.infrastructure.persistence.AuthDatabase;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import dagger.Module;
import dagger.Provides;
import javax.inject.Singleton;

@Module
public class PersistenceModule {
    private static final String AUTH_PREFERENCES = "auth_preferences";
    private static final String AUTH_DATABASE = "auth_cache.db";

    @Provides
    @Singleton
    public static AuthPreferences provideAuthPreferences(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            return new AuthPreferences(EncryptedSharedPreferences.create(
                    context,
                    AUTH_PREFERENCES,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            ));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create encrypted preferences", e);
        }
    }

    @Provides
    @Singleton
    public static AuthDatabase provideAuthDatabase(Context context) {
        return Room.databaseBuilder(context.getApplicationContext(), AuthDatabase.class, AUTH_DATABASE)
                .fallbackToDestructiveMigration()
                .build();
    }
}
