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
 * Date: 2025/10/30
 * Description: 字幕构造器
 */
class FullScreenCharGenerator(private val context: Context) {
    /**
     * 点阵字符只占据10*10，留点白
     */
    private val charMatrix by lazy {
        CharMatrixLoader(context).load(
            CharMatrixLoader.MatrixType.Matrix10x10
        )
    }

    /**
     * 获取点阵的长度
     */
    fun getMatrixLoadLength() = charMatrix.getMatrixLoadLength()

    /**
     * 将文本转换为字符序列，每个字符填满12x12网格
     * 注意，文本的点帧只适合12*12,所以只要不是这个，就还是默认走图片映射
     */
    fun textToFullScreenFrames(
        text: String,
        gridSize: Int,
        textColor: Int = Color.WHITE,
        backgroundColor: Int = Color.BLACK
    ): List<Array<Array<IntArray>>> {
        val frames = mutableListOf<Array<Array<IntArray>>>()

        for (char in text) {
            val charFrame = charMatrix.getCharMatrix(char)
            val frame = if (charFrame == null) {
                createFullScreenCharFrame(char, gridSize, textColor, backgroundColor)
            } else {
                charMatrix.matrixToColorArray(charFrame, textColor, backgroundColor)
            }
            frames.add(frame)
        }

        return frames
    }

    /**
     * 将字符串转换为一个超宽的 颜色矩阵（每一列是一个 IntArray[3] RGB 值）
     */
    fun buildScrollingTextColors(
        text: String,
        textColor: Int = Color.WHITE,
        backgroundColor: Int = Color.BLACK,
    ): Array<Array<IntArray>> {
        val charMatrixLength = charMatrix.getMatrixLoadLength()
        val height = charMatrixLength
        var totalWidth = 0
        val charDataList = mutableListOf<Pair<Array<Array<IntArray>>, Int>>() // (colors, width)

        val spaceWidth = 2 // 字符间隔宽度
        for (char in text) {
            val matrix = charMatrix.getCharMatrix(char)
            val colorArray = if (matrix == null) {
                createFullScreenCharFrame(char, charMatrixLength, textColor, backgroundColor)
            } else {
                charMatrix.matrixToColorArray(matrix, textColor, backgroundColor)
            }
            charDataList.add(Pair(colorArray, charMatrixLength))
            totalWidth += charMatrixLength + spaceWidth
        }

        // 减去最后一个字符后的空隙
        if (totalWidth > 0 && text.length > 0) {
            totalWidth -= spaceWidth
        }

        // 创建最终的大矩阵：x行 × totalWidth 列
        val bgColor = intArrayOf(
            Color.red(backgroundColor),
            Color.green(backgroundColor),
            Color.blue(backgroundColor)
        )
        val result = Array(height) { Array(totalWidth) { bgColor.copyOf() } }

        var xOffset = 0
        for ((colorArray, width) in charDataList) {
            for (y in 0 until height) {
                for (x in 0 until width) {
                    result[y][xOffset + x] = colorArray[y][x].copyOf()
                }
            }
            xOffset += width + spaceWidth
        }

        return result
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
        // 对于空格直接返回空帧
        if (char.isWhitespace()) {
            return createEmptyFrame(gridSize, backgroundColor)
        }

        // 使用大尺寸渲染然后精确裁剪
        val largeBitmap = createLargeCharBitmap(char, textColor, backgroundColor)
        val croppedBitmap = cropToExactSize(largeBitmap, gridSize)

        val display = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.rotation ?: 0
        } else {
            display.defaultDisplay.rotation
        }

        return BitmapToArrayConverter.convertBitmapToColorArray(croppedBitmap, gridSize, gridSize, rotation)
    }

    /**
     * 创建大尺寸字符Bitmap（确保字符饱满）
     */
    private fun createLargeCharBitmap(
        char: Char,
        textColor: Int,
        backgroundColor: Int
    ): Bitmap {
        // 使用足够大的尺寸确保精度
        val largeSize = 48  // 4倍于目标尺寸，保证精度
        val bitmap = Bitmap.createBitmap(largeSize, largeSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 绘制背景
        canvas.drawColor(backgroundColor)

        val paint = Paint().apply {
            color = textColor
            isAntiAlias = false
            isDither = false
            textAlign = Paint.Align.CENTER
            typeface = Typeface.MONOSPACE
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = 1.2f  // 轻微描边让字符更饱满
            textSize = getExactTextSize(char, largeSize)
        }

        // 精确计算位置，确保字符上下顶格
        val (x, y) = calculateExactPosition(char, largeSize, paint)
        canvas.drawText(char.toString(), x, y, paint)

        return bitmap
    }

    /**
     * 获取精确的文字大小 - 确保上下满格
     */
    private fun getExactTextSize(char: Char, largeSize: Int): Float {
        // 基础大小，确保字符高度接近画布高度
        val baseSize = largeSize * 0.95f

        val testPaint = Paint().apply {
            textSize = baseSize
            typeface = Typeface.MONOSPACE
        }

        val bounds = Rect()
        testPaint.getTextBounds(char.toString(), 0, 1, bounds)

        // 计算当前高度与目标高度的比例
        val currentHeight = bounds.height().toFloat()
        val targetHeight = largeSize * 0.9f  // 留10%的上下边距

        // 调整大小确保高度合适
        return if (currentHeight > 0) {
            baseSize * (targetHeight / currentHeight)
        } else {
            baseSize
        }
    }

    /**
     * 计算精确位置 - 确保上下满格，左右居中
     */
    private fun calculateExactPosition(char: Char, largeSize: Int, paint: Paint): Pair<Float, Float> {
        val centerX = largeSize / 2f

        // 获取文字边界
        val bounds = Rect()
        paint.getTextBounds(char.toString(), 0, 1, bounds)

        // 计算垂直位置：让字符上下顶格
        val metrics = paint.fontMetrics
        val textHeight = bounds.height().toFloat()

        // 计算基线位置，确保字符顶部从画布顶部开始
        val topMargin = (largeSize - textHeight) * 0.1f  // 留10%的上边距
        val baselineY = -bounds.top + topMargin

        return Pair(centerX, baselineY)
    }

    /**
     * 精确裁剪到目标尺寸 - 关键步骤
     */
    private fun cropToExactSize(largeBitmap: Bitmap, targetSize: Int): Bitmap {
        val result = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // 绘制背景
        canvas.drawColor(Color.BLACK)

        // 找到字符的有效区域
        val charBounds = findCharBounds(largeBitmap)

        if (charBounds.width() > 0 && charBounds.height() > 0) {
            // 计算缩放比例，确保字符高度填满目标高度
            val scale = targetSize.toFloat() / charBounds.height().toFloat()

            // 计算目标宽度（保持比例，但确保左右只空一格）
            val targetWidth = (charBounds.width() * scale).toInt().coerceAtMost(targetSize - 2)

            // 创建缩放后的字符区域
            val scaledChar = Bitmap.createScaledBitmap(
                Bitmap.createBitmap(largeBitmap, charBounds.left, charBounds.top, charBounds.width(), charBounds.height()),
                targetWidth,
                targetSize,
                false
            )

            // 计算水平居中位置（左右各空一格）
            val xOffset = (targetSize - targetWidth) / 2

            // 绘制到结果Bitmap
            canvas.drawBitmap(scaledChar, xOffset.toFloat(), 0f, null)
        }

        return result
    }

    /**
     * 找到字符的实际边界（去除空白）
     */
    private fun findCharBounds(bitmap: Bitmap): Rect {
        val width = bitmap.width
        val height = bitmap.height

        var left = width
        var top = height
        var right = 0
        var bottom = 0

        // 扫描找到字符的边界
        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = bitmap.getPixel(x, y)
                if (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel) > 50) { // 非黑色像素
                    if (x < left) left = x
                    if (x > right) right = x
                    if (y < top) top = y
                    if (y > bottom) bottom = y
                }
            }
        }

        // 确保边界有效
        if (left > right || top > bottom) {
            return Rect(0, 0, 0, 0)
        }

        // 添加一点边距确保字符完整
        val margin = 2
        return Rect(
            (left - margin).coerceAtLeast(0),
            (top - margin).coerceAtLeast(0),
            (right + margin).coerceAtMost(width - 1),
            (bottom + margin).coerceAtMost(height - 1)
        )
    }

    /**
     * 创建空帧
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
        println("字符 '${char ?: "?"}' 点阵显示:")
        for (y in frame.indices) {
            for (x in frame[y].indices) {
                val pixel = frame[y][x]
                val brightness = 0.299 * pixel[0] + 0.587 * pixel[1] + 0.114 * pixel[2]
                val isText = brightness > 50
                print(if (isText) "■" else " ")
            }
            println()
        }
        println()
    }

    /**
     * 测试特定字符的显示效果
     */
    fun testCharacters(): List<Pair<Char, Array<Array<IntArray>>>> {
        val testChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%"
        return testChars.map { char ->
            char to createFullScreenCharFrame(char, 12, Color.WHITE, Color.BLACK)
        }
    }
}