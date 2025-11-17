package com.godox.ble.studyapplication.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import java.util.Locale

/**
 * 用于调试后台运行的工具的
 *
 * 后台运行白名单的实现：
 * 最理想的做法是，我们根据不同手机，甚至是不同的系统版本，给用户呈现一个图文操作步骤，并且提供一个按钮，直接跳转到指定页面进行设置。
 * 但需要对每个厂商每个版本进行适配，工作量是比较大的。我使用真机测试了大部分主流 Android 厂商的手机后，整理出了部分手机的相关资料。
 *
 */
object RunBackgroundUtils {

    /**
     * 配合权限：<uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />
     * 判断应用是否在省电白名单中
     */
    // @RequiresApi(api = Build.VERSION_CODES.M)
    fun Context.isIgnoringBatteryOptimizations(): Boolean {
        var isIgnoring = false
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager?
        if (powerManager != null) {
            isIgnoring = powerManager.isIgnoringBatteryOptimizations(packageName)
        }
        return isIgnoring
    }

    /**
     * 跳转到申请加入白名单的页面
     * 可以看到，这个系统弹窗会有影响电池续航的提醒，所以如果想让用户点允许，必须要有相关的说明。如果要判断用户是否点击了允许，
     * 可以在申请的时候调用 startActivityForResult，在 onActivityResult 里再判断一次是否在白名单中。
     */
    //@RequiresApi(api = Build.VERSION_CODES.M)
    fun Context.requestIgnoreBatteryOptimizations() {
        try {
            val intent: Intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.setData(Uri.parse("package:$packageName"))
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    /**
     * 跳转到指定应用的首页
     */
    fun Context.showActivity(packageName: String) {
        val intent: Intent? = packageManager.getLaunchIntentForPackage(packageName)
        startActivity(intent)
    }

    /**
     * 跳转到指定应用的指定页面
     */
    fun Context.showActivity(packageName: String, activityDir: String) {
        val intent = Intent()
        intent.setComponent(ComponentName(packageName, activityDir))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    fun isHuawei(): Boolean {
        return if (Build.BRAND == null) {
            false
        } else {
            Build.BRAND.lowercase(Locale.getDefault()) == "huawei" || Build.BRAND.lowercase(Locale.getDefault()) == "honor"
        }
    }

    fun Context.goHuaweiSetting() {
        try {
            showActivity(
                "com.huawei.systemmanager",
                "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"
            )
        } catch (e: java.lang.Exception) {
            showActivity(
                "com.huawei.systemmanager",
                "com.huawei.systemmanager.optimize.bootstart.BootStartActivity"
            )
        }
    }

    fun isXiaomi(): Boolean {
        return Build.BRAND != null && Build.BRAND.lowercase(Locale.getDefault()) == "xiaomi"
    }

    fun Context.goXiaomiSetting() {
        showActivity(
            "com.miui.securitycenter",
            "com.miui.permcenter.autostart.AutoStartManagementActivity"
        )
    }


    fun isOPPO(): Boolean {
        return Build.BRAND != null && Build.BRAND.lowercase(Locale.getDefault()) == "oppo"
    }

    fun Context.goOPPOSetting() {
        try {
            showActivity("com.coloros.phonemanager")
        } catch (e1: java.lang.Exception) {
            try {
                showActivity("com.oppo.safe")
            } catch (e2: java.lang.Exception) {
                try {
                    showActivity("com.coloros.oppoguardelf")
                } catch (e3: java.lang.Exception) {
                    showActivity("com.coloros.safecenter")
                }
            }
        }
    }

    fun isVIVO(): Boolean {
        return Build.BRAND != null && Build.BRAND.lowercase(Locale.getDefault()) == "vivo"
    }

    fun Context.goVIVOSetting() {
        showActivity("com.iqoo.secure")
    }

    fun isMeizu(): Boolean {
        return Build.BRAND != null && Build.BRAND.lowercase(Locale.getDefault()) == "meizu"
    }

    fun Context.goMeizuSetting() {
        showActivity("com.meizu.safe")
    }


    fun isSamsung(): Boolean {
        return Build.BRAND != null && Build.BRAND.lowercase(Locale.getDefault()) == "samsung"
    }

    fun Context.goSamsungSetting() {
        try {
            showActivity("com.samsung.android.sm_cn")
        } catch (e: java.lang.Exception) {
            showActivity("com.samsung.android.sm")
        }
    }

    fun isLeTV(): Boolean {
        return Build.BRAND != null && Build.BRAND.lowercase(Locale.getDefault()) == "letv"
    }

    fun Context.goLetvSetting() {
        showActivity(
            "com.letv.android.letvsafe",
            "com.letv.android.letvsafe.AutobootManageActivity"
        )
    }


    fun isSmartisan(): Boolean {
        return Build.BRAND != null && Build.BRAND.lowercase(Locale.getDefault()) == "smartisan"
    }

    fun Context.goSmartisanSetting() {
        showActivity("com.smartisanos.security")
    }

}