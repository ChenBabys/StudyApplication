package com.godox.ble.studyapplication.util

import android.Manifest
import android.os.Build

/**
 * 权限管理
 */
object PermissionConst {

    /**
     * 获取图库访问权限
     */
    fun getReadWriteImagePermission(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            //sdk33要细分权限READ_EXTERNAL，这里只用到图片就这样写
            arrayOf<String>(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf<String>(
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE,
            )
        }
    }

    /**
     * 获取拍照权限加访问权限
     */
    fun getOpenCameraPermission(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { //sdk33要细分权限READ_EXTERNAL，这里只用到图片就这样写
            arrayOf<String>(Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf<String>(
                Manifest.permission.CAMERA,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE,
            )
        }
    }


}
