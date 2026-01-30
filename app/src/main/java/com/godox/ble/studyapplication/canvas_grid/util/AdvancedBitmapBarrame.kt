package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 高级定制版本的弹幕字母转到格子画布上的生成器
 */
class AdvancedBitmapBarrame(private val context: Context) {

    data class BarrameConfig(
        val gridSize: Int = 12,
        val textColor: Int = Color.WHITE,
        val backgroundColor: Int = Color.BLACK,
        val textSizeRatio: Float = 0.7f,
        val typeface: Typeface = Typeface.MONOSPACE
    )

    fun textToFrames(text: String, config: BarrameConfig = BarrameConfig()): List<Array<IntArray>> {
        return text.map { char ->
            createCharFrame(char, config)
        }
    }

    private fun createCharFrame(char: Char, config: BarrameConfig): Array<IntArray> {
        val gridSize = config.gridSize
        val totalPixels = gridSize * gridSize

        val bitmap = Bitmap.createBitmap(gridSize, gridSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 绘制背景
        canvas.drawColor(config.backgroundColor)

        // 绘制文字
        val paint = Paint().apply {
            color = config.textColor
            textSize = gridSize * config.textSizeRatio
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            typeface = config.typeface
        }

        val x = gridSize / 2f
        val y = gridSize / 2f - (paint.descent() + paint.ascent()) / 2

        canvas.drawText(char.toString(), x, y, paint)

        // 转换为一维数组格式
        return Array(totalPixels) { index ->
            val xCoord = index / gridSize
            val yCoord = index % gridSize
            val color = bitmap.getPixel(xCoord, yCoord)
            intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
        }
    }

    /**
     * 性能优化的版本
     */
    private fun createCharFrameOptimized(char: Char, config: BarrameConfig): Array<IntArray> {
        val gridSize = config.gridSize
        val totalPixels = gridSize * gridSize

        val bitmap = Bitmap.createBitmap(gridSize, gridSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 绘制背景
        canvas.drawColor(config.backgroundColor)

        // 绘制文字
        val paint = Paint().apply {
            color = config.textColor
            textSize = gridSize * config.textSizeRatio
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            typeface = config.typeface
        }

        val x = gridSize / 2f
        val y = gridSize / 2f - (paint.descent() + paint.ascent()) / 2
        canvas.drawText(char.toString(), x, y, paint)

        // 一次性获取所有像素
        val pixels = IntArray(totalPixels)
        bitmap.getPixels(pixels, 0, gridSize, 0, 0, gridSize, gridSize)
        bitmap.recycle()

        return Array(totalPixels) { index ->
            val color = pixels[index]
            intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
        }
    }

}