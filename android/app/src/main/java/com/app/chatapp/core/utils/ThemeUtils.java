package com.app.chatapp.core.utils;

import androidx.appcompat.app.AppCompatDelegate;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;

public class ThemeUtils {
    public static void applyTheme(int mode) {
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public static void initializeTheme(AuthPreferences preferences) {
        applyTheme(preferences.getThemeMode());
    }
}
