package com.godox.ble.studyapplication.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/**
 * 皮肤管理器
 */
public class SkinManager {
    private static final String KEY_THEME = "current_theme";
    public static final int THEME_DAY = 0;
    public static final int THEME_NIGHT = 1;
    public static final int THEME_BRIGHT = 2;

    // 获取当前主题
    public static int getCurrentTheme(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getInt(KEY_THEME, THEME_DAY);
    }

    // 切换主题
    public static int toggleTheme(Context context) {
        int current = getCurrentTheme(context);
        int newTheme = THEME_DAY;
        if (current == THEME_DAY) {
            newTheme = THEME_NIGHT;
        } else if (current == THEME_NIGHT) {
            newTheme = THEME_BRIGHT;
        } else {
            newTheme = THEME_DAY;
        }
        SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(context).edit();
        editor.putInt(KEY_THEME, newTheme);
        editor.apply();
        return newTheme;
    }
}