package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.view.WindowManager

/**
 * Author: ChenBabys
 * Date: 2025/11/5
 * Description: 弹幕字母转到格子画布上的生成器
 */
class FullScreenCharGenerator(private val context: Context) {

    /**
     * 将文本转换为字符序列，每个字符填满12x12网格
     */
    fun textToFullScreenFrames(
        text: String,
        gridSize: Int = 12,
        textColor: Int = Color.WHITE,
        backgroundColor: Int = Color.BLACK
    ): List<Array<Array<IntArray>>> {
        val frames = mutableListOf<Array<Array<IntArray>>>()

        for (char in text) {
            val frame = createFullScreenCharFrame(char, gridSize, textColor, backgroundColor)
            frames.add(frame)
        }

        return frames
    }

    /**
     * 创建单个字符的满屏帧
     */
    private fun createFullScreenCharFrame(
        char: Char,
        gridSize: Int,
        textColor: Int,
        backgroundColor: Int
    ): Array<Array<IntArray>> {
        // 创建一个大尺寸的Bitmap让字符尽量填满
        val largeBitmap = createLargeCharBitmap(char, gridSize, textColor, backgroundColor)

        // 缩放到精确的gridSize x gridSize尺寸
        val scaledBitmap = Bitmap.createScaledBitmap(largeBitmap, gridSize, gridSize, false)

        // 获取设备当前方向,验证过了，可行
        val display = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.rotation ?: 0
        } else {
            display.defaultDisplay.rotation
        }

        //  转换为颜色数组
        return BitmapToArrayConverter.convertBitmapToColorArray(scaledBitmap, gridSize, gridSize, rotation)
    }

    /**
     * 创建大尺寸字符Bitmap（让字符尽量填满画布）
     */
    private fun createLargeCharBitmap(
        char: Char,
        gridSize: Int,
        textColor: Int,
        backgroundColor: Int
    ): Bitmap {
        // 使用较大的尺寸确保字符填满
        val size = gridSize * 200 // 足够大的尺寸来捕捉字符细节

        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 绘制背景
        canvas.drawColor(backgroundColor)

        // 绘制文字 - 调整参数让字符尽量填满画布
        val paint = Paint().apply {
            color = textColor
            textSize = size * 0.95f  // 增大文字尺寸，几乎填满画布
            textAlign = Paint.Align.CENTER
            isAntiAlias = false     // 关闭抗锯齿，获得更清晰的像素边界
            //typeface = Typeface.MONOSPACE
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) // 使用粗体
        }

        val x = size / 2f
        val y = size / 2f - (paint.descent() + paint.ascent()) / 2

        canvas.drawText(char.toString(), x, y, paint)

        return bitmap
    }

    /**
     * 调试用：打印字符的点阵表示
     */
    fun debugPrintFrame(frame: Array<Array<IntArray>>) {
        println("字符点阵显示 (${frame.size}x${frame[0].size}):")
        for (y in frame.indices) {
            for (x in frame[y].indices) {
                val pixel = frame[y][x]
                // 简单判断：如果RGB值之和大于阈值，认为是文字部分
                val isText = pixel[0] + pixel[1] + pixel[2] > 100
                print(if (isText) "■" else " ")
            }
            println()
        }
        println()
    }
}