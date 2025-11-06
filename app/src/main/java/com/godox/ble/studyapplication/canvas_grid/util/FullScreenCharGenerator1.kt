package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Build
import android.view.WindowManager

/**
 * Author: ChenBabys
 * Date: 2025/11/5
 * Description: 弹幕字母转到格子画布上的生成器
 */
class FullScreenCharGenerator1(private val context: Context) {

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
     * 使用文字测量精确控制
     * 太大了
     */
//    private fun createFullScreenCharFrame(
//        char: Char,
//        gridSize: Int,
//        textColor: Int,
//        backgroundColor: Int
//    ): Array<Array<IntArray>> {
//
//        // 第一步：测量字符大小
//        val testPaint = Paint().apply {
//            textSize = gridSize.toFloat()
//            typeface = Typeface.MONOSPACE
//        }
//
//        val bounds = Rect()
//        testPaint.getTextBounds(char.toString(), 0, 1, bounds)
//
//        // 第二步：创建合适尺寸的临时Bitmap进行渲染
//        val tempWidth = bounds.width().coerceAtLeast(1)
//        val tempHeight = bounds.height().coerceAtLeast(1)
//
//        val tempBitmap = Bitmap.createBitmap(tempWidth, tempHeight, Bitmap.Config.ARGB_8888)
//        val tempCanvas = Canvas(tempBitmap)
//        tempCanvas.drawColor(backgroundColor)
//
//        val renderPaint = Paint().apply {
//            color = textColor
//            textSize = gridSize.toFloat()
//            typeface = Typeface.MONOSPACE
//            isAntiAlias = false
//            isDither = false
//        }
//
//        // 调整绘制位置，确保字符完全可见
//        val x = -bounds.left.toFloat()
//        val y = -bounds.top.toFloat()
//
//        tempCanvas.drawText(char.toString(), x, y, renderPaint)
//
//        // 第三步：缩放到目标尺寸
//        val finalBitmap = Bitmap.createScaledBitmap(tempBitmap, gridSize, gridSize, false)
//
//        val display = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
//        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            context.display?.rotation ?: 0
//        } else {
//            display.defaultDisplay.rotation
//        }
//
//        return BitmapToArrayConverter.convertBitmapToColorArray(finalBitmap, gridSize, gridSize, rotation)
//    }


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
        //  val scaledBitmap = Bitmap.createScaledBitmap(largeBitmap, gridSize, gridSize, false)

        // 获取设备当前方向,验证过了，可行
        val display = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.rotation ?: 0
        } else {
            display.defaultDisplay.rotation
        }

        //  转换为颜色数组
        return BitmapToArrayConverter.convertBitmapToColorArray(largeBitmap, gridSize, gridSize, rotation)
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
        // val size = gridSize * 200 // 足够大的尺寸来捕捉字符细节

        val bitmap = Bitmap.createBitmap(gridSize, gridSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 绘制背景
        canvas.drawColor(backgroundColor)

        // 绘制文字 - 调整参数让字符尽量填满画布
        val paint = Paint().apply {
            color = textColor
            textAlign = Paint.Align.CENTER
            isAntiAlias = false     // 关闭抗锯齿，获得更清晰的像素边界
            isDither = false     // 关闭抖动,很关键
            isSubpixelText = false // 关闭子像素渲染
            typeface = Typeface.MONOSPACE
            //  typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) // 使用粗体，不使用粗体了，很难看
            // textSize = size * 0.95f  // 增大文字尺寸，几乎填满画布
            // 精确计算文字大小
             textSize = calculateOptimalTextSize(char, gridSize)
        }

        //val x = gridSize / 2f
        // val y = size / 2f - (paint.descent() + paint.ascent()) / 2
        // val y = calculateVerticalCenter(gridSize, paint)

        // 精确计算居中位置
        val (x, y) = calculateEnhancedCenterPosition(gridSize, paint, char)

        canvas.drawText(char.toString(), x, y, paint)
        return bitmap
    }


    /**
     * 计算最佳文字大小
     */
//    private fun calculateOptimalTextSize(char: Char, gridSize: Int): Float {
//        // 根据不同字符调整大小
//        return when {
//            char.isLetterOrDigit() -> gridSize * 0.98f
//            char.isWhitespace() -> 0f
//            else -> gridSize * 0.95f
//        }
//    }

    /**
     * 计算垂直居中位置
     */
    private fun calculateVerticalCenter(gridSize: Int, paint: Paint): Float {
        val metrics = paint.fontMetrics
        return (gridSize - metrics.bottom - metrics.top) / 2
    }


    /**
     * 增强版居中计算 - 处理各种字符的居中问题
     */
    private fun calculateEnhancedCenterPosition(
        gridSize: Int,
        paint: Paint,
        char: Char
    ): Pair<Float, Float> {
        val centerX = gridSize / 2f

        // 获取文字边界
        val bounds = Rect()
        val text = char.toString()
        paint.getTextBounds(text, 0, text.length, bounds)

        // 计算基线位置 - 考虑字符的视觉中心
        val metrics = paint.fontMetrics

        // 方法：将字符的视觉中心对准画布中心
        val visualCenterY = (bounds.top + bounds.bottom) / 2f
        val canvasCenterY = gridSize / 2f
        val baselineY = canvasCenterY - visualCenterY

        // 调试信息（可选）
        // if (BuildConfig.DEBUG) {
        //     println("字符 '$char' 居中信息:")
        //     println("  - 边界: top=${bounds.top}, bottom=${bounds.bottom}")
        //     println("  - 字体度量: ascent=${metrics.ascent}, descent=${metrics.descent}")
        //     println("  - 计算基线: $baselineY")
        // }

        return Pair(centerX, baselineY)
    }





    /**
     * 精确计算文字居中位置
     */
    private fun calculateExactCenterPosition(gridSize: Int, paint: Paint, char: Char): Pair<Float, Float> {
        // 水平居中
        val centerX = gridSize / 2f

        // 垂直居中 - 使用更精确的方法
        val text = char.toString()
        val bounds = Rect()
        paint.getTextBounds(text, 0, text.length, bounds)

        // 方法1：基于文字边界计算
        val textHeight = bounds.height().toFloat()
        val baselineY = (gridSize - textHeight) / 2 + textHeight - bounds.bottom

        // 方法2：备用方案 - 基于字体度量
        val metrics = paint.fontMetrics
        val textTotalHeight = metrics.descent - metrics.ascent
        val baselineY2 = (gridSize - textTotalHeight) / 2 - metrics.ascent

        // 选择效果更好的方案（通常方法1更准确）
        return Pair(centerX, baselineY)
    }

    /**
     * 计算最佳文字大小 - 优化版本
     */
    private fun calculateOptimalTextSize(char: Char, gridSize: Int): Float {
        // 根据字符宽度特性调整大小
        val baseSize = when (char) {
            // 宽字符
            in "MW@%&" -> gridSize * 0.75f
            // 窄字符
            in "il!|.,:;'" -> gridSize * 0.9f
            // 中等字符
            else -> gridSize * 0.85f
        }

        return adjustTextSizeForGrid(char, baseSize, gridSize)
    }

    /**
     * 根据网格尺寸微调文字大小
     */
    private fun adjustTextSizeForGrid(char: Char, baseSize: Float, gridSize: Int): Float {
        val testPaint = Paint().apply {
            textSize = baseSize
            typeface = Typeface.MONOSPACE
        }

        val bounds = Rect()
        testPaint.getTextBounds(char.toString(), 0, 1, bounds)

        // 确保文字不会超出网格边界
        val widthRatio = bounds.width().toFloat() / gridSize
        val heightRatio = bounds.height().toFloat() / gridSize

        return if (widthRatio > 0.9f || heightRatio > 0.9f) {
            baseSize * 0.9f  // 如果接近边界，稍微缩小
        } else {
            baseSize
        }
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