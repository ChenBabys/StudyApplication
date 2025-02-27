package com.godox.ble.studyapplication.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.godox.ble.studyapplication.R;

/**
 * 皮肤管理器
 */
public class SkinManager {
    private static final String KEY_THEME = "current_theme";
    public static final int THEME_DAY = 0;
    public static final int THEME_NIGHT = 1;
    public static final int THEME_BRIGHT = 2;
    public static final int THEME_GRADUAL = 3;

    // 获取当前主题
    public static int getCurrentTheme(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getInt(KEY_THEME, THEME_DAY);
    }

    // 获取当前主题
    public static int getCurrentThemeAttr(int currentThemeValue) {
        int attr = R.style.Theme_TestApplication_Day;
        switch (currentThemeValue) {
            case THEME_DAY:
                attr = R.style.Theme_TestApplication_Day;
                break;
            case THEME_NIGHT:
                attr = R.style.Theme_TestApplication_Night;
                break;
            case THEME_BRIGHT:
                attr = R.style.Theme_TestApplication_Bright;
                break;
            case THEME_GRADUAL:
                attr = R.style.Theme_TestApplication_Gradient;
                break;
            default:
                break;
        }
        return attr;
    }

    // 切换主题
    public static int toggleTheme(Context context) {
        int current = getCurrentTheme(context);
        int newTheme = THEME_DAY;
        switch (current) {
            case THEME_DAY:
                newTheme = THEME_NIGHT;
                break;
            case THEME_NIGHT:
                newTheme = THEME_BRIGHT;
                break;
            case THEME_BRIGHT:
                newTheme = THEME_GRADUAL;
                break;
            default:
                newTheme = THEME_DAY;
                break;
        }
        SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(context).edit();
        editor.putInt(KEY_THEME, newTheme);
        editor.apply();
        return newTheme;
    }

}