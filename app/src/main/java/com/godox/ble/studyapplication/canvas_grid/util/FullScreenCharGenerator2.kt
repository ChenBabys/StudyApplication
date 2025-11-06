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

class FullScreenCharGenerator2(private val context: Context) {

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
     * 创建单个字符的满屏帧 - 优化版本
     */
    private fun createFullScreenCharFrame(
        char: Char,
        gridSize: Int,
        textColor: Int,
        backgroundColor: Int
    ): Array<Array<IntArray>> {
        // 使用精确尺寸的Bitmap，避免缩放
        val bitmap = Bitmap.createBitmap(gridSize, gridSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // 绘制背景
        canvas.drawColor(backgroundColor)
        
        // 跳过空格字符
        if (char.isWhitespace()) {
            return createEmptyFrame(gridSize, backgroundColor)
        }

        val paint = createOptimizedPaint(char, gridSize, textColor)
        val (x, y) = calculateExactCenterPosition(gridSize, paint, char)

        canvas.drawText(char.toString(), x, y, paint)

        // 可选的二值化处理，让边缘更清晰
        val processedBitmap = binarizeBitmap(bitmap, textColor, backgroundColor)

        val display = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.rotation ?: 0
        } else {
            display.defaultDisplay.rotation
        }

        return BitmapToArrayConverter.convertBitmapToColorArray(processedBitmap, gridSize, gridSize, rotation)
    }

    /**
     * 创建优化的画笔配置
     */
    private fun createOptimizedPaint(char: Char, gridSize: Int, textColor: Int): Paint {
        return Paint().apply {
            color = textColor
            textAlign = Paint.Align.CENTER
            isAntiAlias = false      // 关闭抗锯齿
            isDither = false         // 关闭抖动
            isSubpixelText = false   // 关闭子像素渲染
            typeface = getOptimalTypeface(char)
            textSize = calculateOptimalTextSize(char, gridSize)
            
            // 对于小尺寸渲染，使用更锐利的绘制模式
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = 0.5f       // 轻微描边让字符更饱满
        }
    }

    /**
     * 根据字符类型选择最佳字体
     */
    private fun getOptimalTypeface(char: Char): Typeface {
        return when {
            char.isLetterOrDigit() -> Typeface.MONOSPACE
            char in "!@#$%^&*()_+-=[]{}|;:,.<>?/" -> Typeface.DEFAULT_BOLD
            else -> Typeface.DEFAULT
        }
    }

    /**
     * 计算最佳文字大小 - 精确版本
     */
    private fun calculateOptimalTextSize(char: Char, gridSize: Int): Float {
        // 基础大小计算
        val baseSize = when {
            // 宽字符 - 需要缩小
            char in "MWmw@%" -> gridSize * 0.65f
            // 窄字符 - 可以放大
            char in "il!|;:'\"`" -> gridSize * 0.95f
            // 数字和一般字母
            char.isDigit() -> gridSize * 0.85f
            char.isUpperCase() -> gridSize * 0.78f
            char.isLowerCase() -> gridSize * 0.75f
            // 符号
            else -> gridSize * 0.7f
        }

        // 微调以确保字符完全可见
        return adjustTextSizeForCharacter(char, baseSize, gridSize)
    }

    /**
     * 根据具体字符微调文字大小
     */
    private fun adjustTextSizeForCharacter(char: Char, baseSize: Float, gridSize: Int): Float {
        val testPaint = Paint().apply {
            textSize = baseSize
            typeface = getOptimalTypeface(char)
            isAntiAlias = false
        }

        val bounds = Rect()
        testPaint.getTextBounds(char.toString(), 0, 1, bounds)

        val widthRatio = bounds.width().toFloat() / gridSize
        val heightRatio = bounds.height().toFloat() / gridSize

        // 动态调整确保字符不会超出边界
        return when {
            widthRatio > 0.95f || heightRatio > 0.95f -> baseSize * 0.85f
            widthRatio < 0.5f && heightRatio < 0.5f -> baseSize * 1.2f
            else -> baseSize
        }
    }

    /**
     * 精确计算居中位置 - 增强版本
     */
    private fun calculateExactCenterPosition(gridSize: Int, paint: Paint, char: Char): Pair<Float, Float> {
        val centerX = gridSize / 2f

        // 获取文字精确边界
        val bounds = Rect()
        val text = char.toString()
        paint.getTextBounds(text, 0, text.length, bounds)

        // 获取字体度量
        val metrics = paint.fontMetrics

        // 方法1：基于视觉中心计算（主要方法）
        val visualCenterOffset = (bounds.top + bounds.bottom) / 2f
        val baselineY1 = gridSize / 2f - visualCenterOffset

        // 方法2：基于字体度量计算（备用方法）
        val textHeight = metrics.descent - metrics.ascent
        val baselineY2 = (gridSize - textHeight) / 2f - metrics.ascent

        // 根据字符类型选择最佳方法
        val baselineY = when {
            char in ".,;:'\"`" -> baselineY1 * 0.9f  // 标点符号稍微偏下
            char in "-_=" -> gridSize / 2f           // 横线字符绝对居中
            char in "qypgj" -> baselineY1 * 1.05f    // 有下伸部分的字符
            Math.abs(baselineY1 - baselineY2) < 2 -> baselineY1  // 两种方法接近时用方法1
            else -> baselineY2  // 差异较大时用方法2
        }

        // 调试信息
        // if (BuildConfig.DEBUG) {
        //     println("字符 '$char' 定位: baselineY=$baselineY, 方法1=$baselineY1, 方法2=$baselineY2")
        //     println("边界: top=${bounds.top}, bottom=${bounds.bottom}, 视觉中心偏移=$visualCenterOffset")
        // }

        return Pair(centerX, baselineY)
    }

    /**
     * 二值化处理 - 让边缘更清晰
     */
    private fun binarizeBitmap(
        bitmap: Bitmap,
        textColor: Int,
        backgroundColor: Int
    ): Bitmap {
        val result = bitmap.copy(bitmap.config, true)
        
        val textRed = Color.red(textColor)
        val textGreen = Color.green(textColor)
        val textBlue = Color.blue(textColor)
        
        val bgRed = Color.red(backgroundColor)
        val bgGreen = Color.green(backgroundColor)
        val bgBlue = Color.blue(backgroundColor)

        for (y in 0 until result.height) {
            for (x in 0 until result.width) {
                val pixel = result.getPixel(x, y)
                val red = Color.red(pixel)
                val green = Color.green(pixel)
                val blue = Color.blue(pixel)

                // 计算与文字颜色的距离
                val distanceToText = Math.sqrt(
                    Math.pow((red - textRed).toDouble(), 2.0) +
                    Math.pow((green - textGreen).toDouble(), 2.0) +
                    Math.pow((blue - bgBlue).toDouble(), 2.0)
                )

                // 计算与背景颜色的距离
                val distanceToBg = Math.sqrt(
                    Math.pow((red - bgRed).toDouble(), 2.0) +
                    Math.pow((green - bgGreen).toDouble(), 2.0) +
                    Math.pow((blue - bgBlue).toDouble(), 2.0)
                )

                // 二值化：更接近文字颜色则设为文字色，否则设为背景色
                val finalColor = if (distanceToText < distanceToBg) textColor else backgroundColor
                result.setPixel(x, y, finalColor)
            }
        }

        return result
    }

    /**
     * 创建空帧（用于空格等）
     */
    private fun createEmptyFrame(gridSize: Int, backgroundColor: Int): Array<Array<IntArray>> {
        return Array(gridSize) { _ ->
            Array(gridSize) { _ ->
                intArrayOf(
                    Color.red(backgroundColor),
                    Color.green(backgroundColor),
                    Color.blue(backgroundColor),
                    Color.alpha(backgroundColor)
                )
            }
        }
    }

    /**
     * 调试用：打印字符的点阵表示
     */
    fun debugPrintFrame(frame: Array<Array<IntArray>>, char: Char? = null) {
        println("字符 '${char ?: "?"}' 点阵显示 (${frame.size}x${frame[0].size}):")
        for (y in frame.indices) {
            for (x in frame[y].indices) {
                val pixel = frame[y][x]
                // 使用更精确的亮度计算
                val brightness = 0.299 * pixel[0] + 0.587 * pixel[1] + 0.114 * pixel[2]
                val isText = brightness > 50  // 调整阈值以适应您的颜色
                print(if (isText) "■" else " ")
            }
            println()
        }
        println()
    }

    /**
     * 性能优化：批量处理文本
     */
    fun textToFullScreenFramesBatch(
        text: String,
        gridSize: Int = 12,
        textColor: Int = Color.WHITE,
        backgroundColor: Int = Color.BLACK
    ): List<Array<Array<IntArray>>> {
        return text.map { char ->
            createFullScreenCharFrame(char, gridSize, textColor, backgroundColor)
        }
    }
}