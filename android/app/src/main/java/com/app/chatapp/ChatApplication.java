package com.app.chatapp;

import android.app.Application;
import com.app.chatapp.core.utils.DebugUtils;
import com.app.chatapp.core.utils.ThemeUtils;
import com.app.chatapp.di.AppComponent;
import com.app.chatapp.di.DaggerAppComponent;

public class ChatApplication extends Application {
    private static ChatApplication instance;
    private AppComponent appComponent;

    public static ChatApplication getInstance() {
        return instance;
    }

    public AppComponent getAppComponent() {
        return appComponent;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        appComponent = DaggerAppComponent.factory().create(this);
        
        // Initialize Theme from Preferences
        ThemeUtils.initializeTheme(appComponent.authPreferences());

        // Log SHA-1 for Firebase verification
        DebugUtils.logPackageSignature(this);
    }
}
