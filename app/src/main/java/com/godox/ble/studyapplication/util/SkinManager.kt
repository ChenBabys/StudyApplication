package com.godox.ble.studyapplication.util

import android.content.Context
import android.preference.PreferenceManager
import androidx.appcompat.app.AppCompatDelegate
import com.godox.ble.studyapplication.R

/**
 * 皮肤管理器
 */
object SkinManager {
    private const val KEY_THEME = "current_theme"

    //命名数值其实可以随便自定义，但为了和系统一致方便些，就同步了前三个
    const val THEME_FOLLOW_SYSTEM: Int = -1
    const val THEME_DAY: Int = 1
    const val THEME_NIGHT: Int = 2
    const val THEME_BRIGHT: Int = 3
    const val THEME_GRADUAL: Int = 4

    // 获取当前主题
    fun getCurrentTheme(context: Context?): Int {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getInt(KEY_THEME, THEME_NIGHT)// 默认夜间模式
    }

    // 获取当前主题，前三个使用系统的即可，分别是跟随系统、白天、黑夜
    fun getCurrentThemeAttr(currentThemeValue: Int): Int {
        var attr = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        when (currentThemeValue) {
            THEME_FOLLOW_SYSTEM -> attr = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            THEME_DAY -> attr = AppCompatDelegate.MODE_NIGHT_NO
            THEME_NIGHT -> attr = AppCompatDelegate.MODE_NIGHT_YES
            THEME_BRIGHT -> attr = R.style.Theme_TestApplication_Bright
            THEME_GRADUAL -> attr = R.style.Theme_TestApplication_Gradient
            else -> {}
        }
        return attr
    }

    // 切换主题
    fun toggleTheme(context: Context?): Int {
        val current: Int = getCurrentTheme(context)
        var newTheme: Int = THEME_DAY
        newTheme = when (current) {
            THEME_DAY -> THEME_NIGHT
            THEME_NIGHT -> THEME_BRIGHT
            THEME_BRIGHT -> THEME_GRADUAL
            THEME_GRADUAL -> THEME_FOLLOW_SYSTEM
            else -> THEME_DAY
        }
        val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
        editor.putInt(KEY_THEME, newTheme)
        editor.apply()
        return newTheme
    }

}