package com.godox.ble.studyapplication.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

object FileKtxUtils {

    fun fileToBitmap(file: File): Bitmap? {
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun fileToBitmapWithOptions(file: File, maxWidth: Int, maxHeight: Int): Bitmap? {
        return try {
            // 第一步：只获取图片尺寸，不加载到内存
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)

            // 第二步：计算采样率
            val (width, height) = options.run { outWidth to outHeight }
            val scaleFactor = calculateInSampleSize(width, height, maxWidth, maxHeight)

            // 第三步：根据采样率加载压缩后的图片
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = scaleFactor
                inPreferredConfig = Bitmap.Config.RGB_565 // 使用更省内存的配置
            }

            BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            // 计算最大的采样率，保证压缩后的图片尺寸不小于目标尺寸
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }

}