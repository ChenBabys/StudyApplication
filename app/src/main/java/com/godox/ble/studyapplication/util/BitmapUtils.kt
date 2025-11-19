package com.godox.ble.studyapplication.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileInputStream
/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: bitmap工具类
 */
object BitmapUtils {
    
    /**
     * 将File转换为Bitmap（基础版本）
     */
    fun fileToBitmap(file: File): Bitmap? {
        if (!file.exists()) {
            return null
        }
        
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: OutOfMemoryError) {
            // 处理内存溢出，尝试使用压缩方式
            fileToBitmapCompressed(file, 1024, 1024)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 带压缩的File转Bitmap
     * @param maxSize 最大边长（保持比例）
     */
    fun fileToBitmapCompressed(file: File, maxSize: Int): Bitmap? {
        return fileToBitmapCompressed(file, maxSize, maxSize)
    }
    
    /**
     * 带压缩的File转Bitmap
     * @param maxWidth 最大宽度
     * @param maxHeight 最大高度
     */
    fun fileToBitmapCompressed(file: File, maxWidth: Int, maxHeight: Int): Bitmap? {
        if (!file.exists()) {
            return null
        }
        
        return try {
            // 获取图片尺寸
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)
            
            // 计算采样率
            options.inSampleSize = calculateInSampleSize(
                options.outWidth, 
                options.outHeight, 
                maxWidth, 
                maxHeight
            )
            
            // 加载压缩后的图片
            options.inJustDecodeBounds = false
            BitmapFactory.decodeFile(file.absolutePath, options)
        } catch (e: OutOfMemoryError) {
            // 如果仍然内存溢出，尝试更激进的压缩
            try {
                fileToBitmapAggressiveCompression(file, maxWidth, maxHeight)
            } catch (e2: Exception) {
                e2.printStackTrace()
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 更激进的压缩方式
     */
    private fun fileToBitmapAggressiveCompression(file: File, maxWidth: Int, maxHeight: Int): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)
            
            // 使用更大的采样率
            val sampleSize = calculateInSampleSize(
                options.outWidth, 
                options.outHeight, 
                maxWidth / 2, 
                maxHeight / 2
            )
            
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize * 2 // 双倍压缩
                inPreferredConfig = Bitmap.Config.RGB_565 // 使用16位色深
            }
            
            BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 计算采样率
     */
    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        
        return inSampleSize
    }
    
    /**
     * 检查文件是否为有效的图片文件
     */
    fun isValidImageFile(file: File): Boolean {
        if (!file.exists() || !file.isFile) {
            return false
        }
        
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)
            options.outWidth > 0 && options.outHeight > 0
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * 获取图片文件的基本信息
     */
    fun getImageFileInfo(file: File): ImageFileInfo? {
        if (!file.exists()) {
            return null
        }
        
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)
            
            ImageFileInfo(
                width = options.outWidth,
                height = options.outHeight,
                mimeType = options.outMimeType,
                fileSize = file.length()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    data class ImageFileInfo(
        val width: Int,
        val height: Int,
        val mimeType: String?,
        val fileSize: Long
    )
}