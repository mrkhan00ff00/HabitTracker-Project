package com.habittracker.app.managers;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeManager {
    private ThemeManager() {
    }

    public static void applyTheme(boolean darkMode) {
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
