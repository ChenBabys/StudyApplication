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
 * Description: 简易的弹幕字母转到格子画布上的生成器
 */
class BitmapBarrameGenerator(private val context: Context) {
    
    /**
     * 将文本转换为帧序列（每个字符一帧）
     */
    fun textToFrames(
        text: String,
        gridSize: Int = 12,
        textColor: Int = Color.WHITE,
        backgroundColor: Int = Color.BLACK
    ): List<Array<Array<IntArray>>> {
        val frames = mutableListOf<Array<Array<IntArray>>>()
        
        for (char in text) {
            val frame = createCharFrameBitmap(char, gridSize, textColor, backgroundColor)
            frames.add(frame)
        }
        
        return frames
    }
    
    /**
     * 使用Bitmap创建字符帧
     */
    private fun createCharFrameBitmap(
        char: Char,
        gridSize: Int,
        textColor: Int,
        backgroundColor: Int
    ): Array<Array<IntArray>> {
        // 1. 创建Bitmap并绘制文字
        val bitmap = createTextBitmap(char, gridSize * 10, textColor, backgroundColor)
        
        // 2. 缩放至目标尺寸
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, gridSize, gridSize, true)
        
        // 3. 转换为颜色数组
        return bitmapToColorArray(scaledBitmap)
    }
    
    /**
     * 创建文字Bitmap
     */
    private fun createTextBitmap(
        char: Char,
        size: Int,
        textColor: Int,
        backgroundColor: Int
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // 绘制背景
        canvas.drawColor(backgroundColor)
        
        // 绘制文字
        val paint = Paint().apply {
            color = textColor
            textSize = size * 0.8f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            typeface = Typeface.MONOSPACE
        }
        
        val x = size / 2f
        val y = size / 2f - (paint.descent() + paint.ascent()) / 2
        
        canvas.drawText(char.toString(), x, y, paint)
        
        return bitmap
    }
    
    /**
     * 将Bitmap转换为颜色数组
     */
    private fun bitmapToColorArray(bitmap: Bitmap): Array<Array<IntArray>> {
        val width = bitmap.width
        val height = bitmap.height
        val colorArray = Array(width) { Array(height) { IntArray(3) } }
        
        for (x in 0 until width) {
            for (y in 0 until height) {
                val color = bitmap.getPixel(x, y)
                colorArray[x][y] = intArrayOf(
                    Color.red(color),
                    Color.green(color), 
                    Color.blue(color)
                )
            }
        }
        
        return colorArray
    }
}