package com.godox.ble.studyapplication.canvas_grid.manager

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color

/**
 * 支持中英文点阵的生成器
 * 英文使用ASC12点阵（12x12），中文使用HZK12点阵（12x12）
 * 提供自动判断和构建14x14带padding点阵的功能
 */
class CharDotMatrix14Builder(private val context: Context) {

    companion object {
        private const val MATRIX_SIZE = 12
        private const val ASC_BYTES_PER_CHAR = 12
        private const val HZK_BYTES_PER_CHAR = 24
        private const val ASCII_RANGE_START = 0x00
        private const val ASCII_RANGE_END = 0xFF
        private const val CHINESE_RANGE_START = 0x4E00
        private const val CHINESE_RANGE_END = 0x9FFF
    }

    // 读取ASC12字母点阵（英文）
    fun getAsc12DotMatrix(
        char: Char,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): Array<IntArray>? {
        // ASC12只包含ASCII字符 (0x00-0xFF)
        val charCode = char.code
        if (charCode < ASCII_RANGE_START || charCode > ASCII_RANGE_END) return null

        return try {
            // 1. 从Assets打开ASC12文件
            val inputStream = context.assets.open("char/ASC12")

            // 2. 计算偏移量
            // ASC12中每个字符占12字节（每行1字节，共12行）
            // 每个字节的8位表示一行中的8个像素，我们需要将其扩展到12列中
            val offset = charCode * ASC_BYTES_PER_CHAR

            // 3. 读取该字符的字节数据
            inputStream.skip(offset.toLong())
            val buffer = ByteArray(ASC_BYTES_PER_CHAR)
            val bytesRead = inputStream.read(buffer)
            inputStream.close()

            if (bytesRead != ASC_BYTES_PER_CHAR) {
                return null
            }

            // 4. 将字节数据转换为12x12颜色点阵（居中显示）
            convertAscBytesTo12x12ColorsCentered(buffer, textColor, backgroundColor)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 读取HZK12中文点阵
    fun getChineseDotMatrix12(
        chinese: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): Array<IntArray>? {
        if (chinese.isEmpty() || chinese.first().code < CHINESE_RANGE_START) return null
        val char = chinese.first()

        return try {
            // 1. 从Assets打开HZK12文件
            val inputStream = context.assets.open("char/HZK12")

            // 2. 计算GB2312内码和偏移量
            val code = char.toString().toByteArray(charset("GB2312"))
            if (code.size < 2) return null

            val qh = code[0].toInt() and 0xFF // 区码
            val wh = code[1].toInt() and 0xFF // 位码

            // 3. 计算偏移量
            val offset = ((qh - 0xA1) * 94L + (wh - 0xA1)) * HZK_BYTES_PER_CHAR

            // 4. 读取该汉字的字节数据
            inputStream.skip(offset)
            val buffer = ByteArray(HZK_BYTES_PER_CHAR)
            val bytesRead = inputStream.read(buffer)
            inputStream.close()

            if (bytesRead != HZK_BYTES_PER_CHAR) {
                return null
            }

            // 5. 将字节数据转换为12x12的IntArray点阵
            convertHZKBytesTo12x12Colors(buffer, textColor, backgroundColor)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 通用函数：自动判断中英文并读取点阵
    fun getAutoDotMatrix12(
        text: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): Array<IntArray>? {
        if (text.isEmpty()) return null
        val char = text.first()
        val charCode = char.code

        return when {
            charCode in CHINESE_RANGE_START..CHINESE_RANGE_END -> {
                // 中文字符
                getChineseDotMatrix12(text, textColor, backgroundColor)
            }
            charCode in ASCII_RANGE_START..ASCII_RANGE_END -> {
                // ASCII字符
                getAsc12DotMatrix(char, textColor, backgroundColor)
            }
            else -> {
                // 其他字符，尝试使用ASCII方式处理
                if (charCode <= ASCII_RANGE_END) {
                    getAsc12DotMatrix(char, textColor, backgroundColor)
                } else {
                    null
                }
            }
        }
    }

    // 转换ASC12字节数据到12x12颜色点阵（居中版本）
    private fun convertAscBytesTo12x12ColorsCentered(
        data: ByteArray,
        textColor: Int,
        backgroundColor: Int
    ): Array<IntArray> {
        // 解析颜色值
        val (textR, textG, textB) = extractRGB(textColor)
        val (bgR, bgG, bgB) = extractRGB(backgroundColor)

        // 创建颜色矩阵
        val colors = Array(MATRIX_SIZE * MATRIX_SIZE) { IntArray(3) }

        for (row in 0 until MATRIX_SIZE) {
            // 获取当前行的字节数据
            val byte = if (row < data.size) {
                data[row].toInt() and 0xFF
            } else {
                0 // 如果数据不够，填充为0
            }

            // 确定居中的起始列
            // 原始ASC12数据通常是8像素宽，我们在12列中居中显示
            // 居中的起始位置 = (总宽度 - 有效宽度) / 2
            val effectiveWidth = 8 // ASC12每行通常是8个像素
            val startCol = (MATRIX_SIZE - effectiveWidth) / 2 // 通常是(12-8)/2=2

            for (col in 0 until MATRIX_SIZE) {
                val index = row * MATRIX_SIZE + col
                val isInTextArea = col >= startCol && col < startCol + effectiveWidth

                if (isInTextArea) {
                    // 在有效像素区域内
                    val bitPos = 7 - (col - startCol) // 从最高位开始
                    val pixelOn = ((byte ushr bitPos) and 0x01) == 1

                    if (pixelOn) {
                        colors[index][0] = textR
                        colors[index][1] = textG
                        colors[index][2] = textB
                    } else {
                        colors[index][0] = bgR
                        colors[index][1] = bgG
                        colors[index][2] = bgB
                    }
                } else {
                    // 空白区域
                    colors[index][0] = bgR
                    colors[index][1] = bgG
                    colors[index][2] = bgB
                }
            }
        }

        return colors
    }

    // 转换HZK12字节数据到12x12颜色点阵
    private fun convertHZKBytesTo12x12Colors(
        data: ByteArray,
        textColor: Int,
        backgroundColor: Int
    ): Array<IntArray> {
        // 先转换为12x12的布尔矩阵
        val booleanMatrix = convertHZKBytesToBooleanMatrix(data)

        // 解析颜色值
        val (textR, textG, textB) = extractRGB(textColor)
        val (bgR, bgG, bgB) = extractRGB(backgroundColor)

        // 创建颜色矩阵
        val colors = Array(MATRIX_SIZE * MATRIX_SIZE) { IntArray(3) }

        for (row in 0 until MATRIX_SIZE) {
            for (col in 0 until MATRIX_SIZE) {
                val index = row * MATRIX_SIZE + col
                
                if (booleanMatrix[row][col]) {
                    // 文字部分
                    colors[index][0] = textR
                    colors[index][1] = textG
                    colors[index][2] = textB
                } else {
                    // 背景部分
                    colors[index][0] = bgR
                    colors[index][1] = bgG
                    colors[index][2] = bgB
                }
            }
        }

        return colors
    }

    // 辅助函数：将HZK12的24字节转换为12x12布尔矩阵
    private fun convertHZKBytesToBooleanMatrix(data: ByteArray): Array<BooleanArray> {
        val matrix = Array(MATRIX_SIZE) { BooleanArray(MATRIX_SIZE) }
        
        for (row in 0 until MATRIX_SIZE) {
            val byteIndex = row * 2
            if (byteIndex + 1 < data.size) {
                val byte1 = data[byteIndex].toInt() and 0xFF
                val byte2 = data[byteIndex + 1].toInt() and 0xFF

                // 每行12个像素，分别由两个字节表示（前8个和后4个）
                for (col in 0 until MATRIX_SIZE) {
                    val pixelOn = if (col < 8) {
                        // 前8个像素来自第一个字节
                        val bitPos = 7 - col
                        ((byte1 ushr bitPos) and 0x01) == 1
                    } else {
                        // 后4个像素来自第二个字节的高4位
                        val bitPos = 7 - (col - 8)
                        ((byte2 ushr bitPos) and 0x01) == 1
                    }
                    matrix[row][col] = pixelOn
                }
            }
        }
        return matrix
    }

    // 构建14x14点阵（支持中英文）
    fun build(
        text: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt(),
        paddingTop: Int = 1,
        paddingBottom: Int = 1,
        paddingLeft: Int = 1,
        paddingRight: Int = 1
    ): Array<IntArray>? {
        // 先获取12x12的点阵数据（自动判断中英文）
        val sourceColors = getAutoDotMatrix12(text, textColor, backgroundColor) ?: return null

        // 计算总尺寸（12 + padding）
        val totalWidth = MATRIX_SIZE + paddingLeft + paddingRight
        val totalHeight = MATRIX_SIZE + paddingTop + paddingBottom

        // 创建颜色矩阵
        val colors = Array(totalWidth * totalHeight) { IntArray(3) }

        // 解析背景颜色
        val (bgR, bgG, bgB) = extractRGB(backgroundColor)

        // 先用背景色填充整个区域
        for (i in 0 until totalWidth * totalHeight) {
            colors[i][0] = bgR
            colors[i][1] = bgG
            colors[i][2] = bgB
        }

        // 将12x12内容填充到指定位置
        for (row in 0 until MATRIX_SIZE) {
            for (col in 0 until MATRIX_SIZE) {
                val targetRow = row + paddingTop
                val targetCol = col + paddingLeft

                if (targetRow < totalHeight && targetCol < totalWidth) {
                    val targetIndex = targetRow * totalWidth + targetCol
                    val sourceIndex = row * MATRIX_SIZE + col

                    colors[targetIndex][0] = sourceColors[sourceIndex][0]
                    colors[targetIndex][1] = sourceColors[sourceIndex][1]
                    colors[targetIndex][2] = sourceColors[sourceIndex][2]
                }
            }
        }

        return colors
    }

    // 构建14x14点阵（只用于中文，保持向后兼容）
    fun buildChinese(
        chinese: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt(),
        paddingTop: Int = 1,
        paddingBottom: Int = 1,
        paddingLeft: Int = 1,
        paddingRight: Int = 1
    ): Array<IntArray>? {
        // 只处理中文
        if (chinese.isEmpty() || chinese.first().code < CHINESE_RANGE_START) return null
        return build(chinese, textColor, backgroundColor, paddingTop, paddingBottom, paddingLeft, paddingRight)
    }

    // 构建14x14点阵（只用于ASCII）
    fun buildAsc(
        char: Char,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt(),
        paddingTop: Int = 1,
        paddingBottom: Int = 1,
        paddingLeft: Int = 1,
        paddingRight: Int = 1
    ): Array<IntArray>? {
        // 只处理ASCII
        if (char.code !in ASCII_RANGE_START..ASCII_RANGE_END) return null
        return build(char.toString(), textColor, backgroundColor, paddingTop, paddingBottom, paddingLeft, paddingRight)
    }

    // 辅助函数：将数组格式转换为位图
    fun toBitmap(colors: Array<IntArray>, width: Int, height: Int): Bitmap? {
        if (colors.size != width * height) return null

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        for (row in 0 until height) {
            for (col in 0 until width) {
                val index = row * width + col
                val r = colors[index][0]
                val g = colors[index][1]
                val b = colors[index][2]

                val color = Color.rgb(r, g, b)
                bitmap.setPixel(col, row, color)
            }
        }

        return bitmap
    }

    // 批量获取点阵数据（用于字符串）
    fun getDotMatrixList(
        text: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt(),
        paddingTop: Int = 1,
        paddingBottom: Int = 1,
        paddingLeft: Int = 1,
        paddingRight: Int = 1
    ): List<Array<IntArray>?> {
        return text.map { char ->
            build(char.toString(), textColor, backgroundColor, paddingTop, paddingBottom, paddingLeft, paddingRight)
        }
    }

    // 辅助函数：从颜色值中提取RGB分量
    private fun extractRGB(color: Int): Triple<Int, Int, Int> {
        return Triple(
            (color shr 16) and 0xFF,
            (color shr 8) and 0xFF,
            color and 0xFF
        )
    }
}