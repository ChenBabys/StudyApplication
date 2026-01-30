package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.media.ExifInterface
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import com.godox.ble.studyapplication.util.BitmapUtils
import java.io.File
/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: bitmap转array
 */
object BitmapToArrayConverter {

    /**
     * 将Bitmap转换为**x**颜色数组，支持旋转校正,每个格子大小3固定，适用rgb
     * @param rotation 旋转角度：0-不旋转, 1-90°, 2-180°, 3-270°
     */
    fun convertBitmapToColorArray(
        bitmap: Bitmap,
        frameWidth: Int,
        frameHeight: Int,
        rotation: Int = 0
    ): Array<IntArray> {

        // 先裁剪为正方形，避免非方形旋转问题
        val size = Math.min(frameWidth, frameHeight)
        val totalPixels = size * size
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, size, size, true)

        // 创建一维数组，每个元素是IntArray(3)
        val colorArray = Array(totalPixels) { IntArray(3) }

        when (rotation) {
            0 -> { // 不旋转
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        val index = x * size + y
                        val color = scaledBitmap.getPixel(x, y)
                        colorArray[index] = intArrayOf(
                            Color.red(color),
                            Color.green(color),
                            Color.blue(color)
                        )
                    }
                }
            }

            1 -> { // 顺时针90°
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        // 原始位置：x,y
                        // 旋转后：新x = y, 新y = (size-1)-x
                        val srcX = y
                        val srcY = (size - 1) - x
                        val index = x * size + y
                        val color = scaledBitmap.getPixel(srcX, srcY)
                        colorArray[index] = intArrayOf(
                            Color.red(color),
                            Color.green(color),
                            Color.blue(color)
                        )
                    }
                }
            }

            2 -> { // 180°
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        val srcX = (size - 1) - x
                        val srcY = (size - 1) - y
                        val index = x * size + y
                        val color = scaledBitmap.getPixel(srcX, srcY)
                        colorArray[index] = intArrayOf(
                            Color.red(color),
                            Color.green(color),
                            Color.blue(color)
                        )
                    }
                }
            }

            3 -> { // 顺时针270° (逆时针90°)
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        val srcX = (size - 1) - y
                        val srcY = x
                        val index = x * size + y
                        val color = scaledBitmap.getPixel(srcX, srcY)
                        colorArray[index] = intArrayOf(
                            Color.red(color),
                            Color.green(color),
                            Color.blue(color)
                        )
                    }
                }
            }

            else -> throw IllegalArgumentException("Rotation must be 0, 1, 2, or 3")
        }

        scaledBitmap.recycle()
        return colorArray
    }

    /**
     * 性能优化版本
     */
    fun convertBitmapToColorArrayOptimized(
        bitmap: Bitmap,
        frameWidth: Int,
        frameHeight: Int,
        rotation: Int = 0
    ): Array<IntArray> {

        // 先裁剪为正方形，避免非方形旋转问题
        val size = Math.min(frameWidth, frameHeight)
        val totalPixels = size * size

        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, size, size, true)

        // 一次性获取所有像素（更高效）
        val pixels = IntArray(totalPixels)
        scaledBitmap.getPixels(pixels, 0, size, 0, 0, size, size)

        // 创建一维数组
        val colorArray = Array(totalPixels) { IntArray(3) }

        // 根据旋转类型处理
        when (rotation) {
            0 -> { // 不旋转
                for (i in 0 until totalPixels) {
                    val color = pixels[i]
                    colorArray[i][0] = Color.red(color)
                    colorArray[i][1] = Color.green(color)
                    colorArray[i][2] = Color.blue(color)
                }
            }

            1 -> { // 顺时针90°
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        val srcIndex = y * size + (size - 1 - x)  // 旋转后的源索引
                        val dstIndex = x * size + y               // 目标索引
                        val color = pixels[srcIndex]
                        colorArray[dstIndex][0] = Color.red(color)
                        colorArray[dstIndex][1] = Color.green(color)
                        colorArray[dstIndex][2] = Color.blue(color)
                    }
                }
            }

            2 -> { // 180°
                for (i in 0 until totalPixels) {
                    val srcIndex = totalPixels - 1 - i  // 反转索引
                    val color = pixels[srcIndex]
                    colorArray[i][0] = Color.red(color)
                    colorArray[i][1] = Color.green(color)
                    colorArray[i][2] = Color.blue(color)
                }
            }

            3 -> { // 顺时针270° (逆时针90°)
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        val srcIndex = (size - 1 - y) * size + x  // 旋转后的源索引
                        val dstIndex = x * size + y               // 目标索引
                        val color = pixels[srcIndex]
                        colorArray[dstIndex][0] = Color.red(color)
                        colorArray[dstIndex][1] = Color.green(color)
                        colorArray[dstIndex][2] = Color.blue(color)
                    }
                }
            }

            else -> throw IllegalArgumentException("Rotation must be 0, 1, 2, or 3")
        }

        scaledBitmap.recycle()
        return colorArray
    }


    /**
     * 自动检测并校正方向（适用于相机照片）
     */
//    fun convertTo12x12ColorArrayAutoCorrect(bitmap: Bitmap): Array<Array<IntArray>> {
//        // 根据图片宽高比判断方向
//        return if (bitmap.width > bitmap.height) {
//            // 横屏图片，需要旋转90°
//            convertTo12x12ColorArray(bitmap, 1)
//        } else {
//            // 竖屏图片，不需要旋转
//            convertTo12x12ColorArray(bitmap, 0)
//        }
//    }

    /**
     * 支持非方形的正确旋转逻辑
     */
    fun convertToColorArrayNonSquare(
        bitmap: Bitmap,
        frameWidth: Int,
        frameHeight: Int,
        rotation: Int = 0
    ): Array<Array<IntArray>> {
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, frameWidth, frameHeight, true)

        // 根据旋转确定输出数组的维度
        val (outputWidth, outputHeight) = when (rotation) {
            0, 2 -> frameWidth to frameHeight  // 不旋转或180°，维度不变
            1, 3 -> frameHeight to frameWidth  // 90°或270°，维度交换
            else -> frameWidth to frameHeight
        }

        val colorArray = Array(outputWidth) { Array(outputHeight) { IntArray(3) } }

        when (rotation) {
            0 -> { // 不旋转
                for (x in 0 until outputWidth) {
                    for (y in 0 until outputHeight) {
                        val color = scaledBitmap.getPixel(x, y)
                        colorArray[x][y] = intArrayOf(
                            Color.red(color), Color.green(color), Color.blue(color)
                        )
                    }
                }
            }

            1 -> { // 顺时针90° - 维度变为 frameHeight x frameWidth
                for (x in 0 until outputWidth) {    // outputWidth = frameHeight
                    for (y in 0 until outputHeight) { // outputHeight = frameWidth
                        val sourceX = y                    // 原x坐标 = 新y坐标
                        val sourceY = frameHeight - 1 - x  // 原y坐标 = 高度-1-新x坐标
                        val color = scaledBitmap.getPixel(sourceX, sourceY)
                        colorArray[x][y] = intArrayOf(
                            Color.red(color), Color.green(color), Color.blue(color)
                        )
                    }
                }
            }

            2 -> { // 180° - 维度不变
                for (x in 0 until outputWidth) {
                    for (y in 0 until outputHeight) {
                        val sourceX = frameWidth - 1 - x
                        val sourceY = frameHeight - 1 - y
                        val color = scaledBitmap.getPixel(sourceX, sourceY)
                        colorArray[x][y] = intArrayOf(
                            Color.red(color), Color.green(color), Color.blue(color)
                        )
                    }
                }
            }

            3 -> { // 顺时针270° - 维度变为 frameHeight x frameWidth
                for (x in 0 until outputWidth) {    // outputWidth = frameHeight
                    for (y in 0 until outputHeight) { // outputHeight = frameWidth
                        val sourceX = frameWidth - 1 - y  // 原x坐标 = 宽度-1-新y坐标
                        val sourceY = x                   // 原y坐标 = 新x坐标
                        val color = scaledBitmap.getPixel(sourceX, sourceY)
                        colorArray[x][y] = intArrayOf(
                            Color.red(color), Color.green(color), Color.blue(color)
                        )
                    }
                }
            }

            else -> throw IllegalArgumentException("Rotation must be 0, 1, 2, or 3")
        }

        scaledBitmap.recycle()
        return colorArray
    }


    fun getBitmapRotation(file: File): Int {
        return try {
            val exif = ExifInterface(file.absolutePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 1
                ExifInterface.ORIENTATION_ROTATE_180 -> 2
                ExifInterface.ORIENTATION_ROTATE_270 -> 3
                else -> 0
            }
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    /**
     * 计算最终的旋转方向
     */
    private fun calculateFinalRotation(displayRotation: Int, exifRotation: Int): Int {
        return when (displayRotation) {
            Surface.ROTATION_90 -> { // 横屏，Home键在右边
                when (exifRotation) {
                    0 -> 1 // 需要旋转90°
                    1 -> 2 // 需要旋转180°
                    2 -> 3 // 需要旋转270°
                    3 -> 0 // 不需要旋转
                    else -> 1
                }
            }

            Surface.ROTATION_270 -> { // 横屏，Home键在左边
                when (exifRotation) {
                    0 -> 3 // 需要旋转270°
                    1 -> 0 // 不需要旋转
                    2 -> 1 // 需要旋转90°
                    3 -> 2 // 需要旋转180°
                    else -> 3
                }
            }

            else -> exifRotation // 竖屏，使用EXIF信息
        }
    }


    /**
     * 完整处理相机照片
     * 包括计算和旋转，以及返回像素
     */
    fun processCameraPhoto(
        context: Context,
        photoFile: File,
        frameWidth: Int,
        frameHeight: Int,
    ): Array<IntArray> {
        // 获取设备当前方向,验证过了，可行
        val display = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.rotation ?: 0
        } else {
            display.defaultDisplay.rotation
        }

        // 获取EXIF方向
        val exifRotation = getBitmapRotation(photoFile)

        // 计算最终旋转
        val finalRotation = calculateFinalRotation(rotation, exifRotation)

        val bitmap = BitmapUtils.fileToBitmapCompressed(photoFile, 1024)
        return convertBitmapToColorArray(bitmap!!, frameWidth, frameHeight, finalRotation)
    }

}