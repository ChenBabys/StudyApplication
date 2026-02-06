package com.godox.ble.studyapplication.canvas_grid.manager

import android.content.Context
import android.graphics.Color
import java.nio.charset.Charset

/**
 * 中英文12x12点阵管理器
 * 支持HZK12中文点阵和ASC12英文点阵
 */
class CharDotMatrix12Builder(private val context: Context) {

    companion object {
        private const val HZK_BYTES_PER_CHAR = 24  // 12x12中文字符需要24字节
        private const val ASC_BYTES_PER_CHAR = 12  // 12x12英文字符需要12字节
        private const val ASCII_MAX = 255

        private const val ASCII_RANGE_START = 0x00
        private const val ASCII_RANGE_END = 0xFF
        private const val CHINESE_RANGE_START = 0x4E00
        private const val CHINESE_RANGE_END = 0x9FFF

    }

    /**
     * 获取中文字符的12x12点阵
     */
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

            // 5. 将字节数据转换为12x12颜色点阵
            convertChineseBytesTo12x12Colors(buffer, textColor, backgroundColor)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 获取英文字符的12x12点阵
     * 注意：ASC12点阵格式通常是8x12，需要居中显示在12x12中
     */
    fun getEnglishDotMatrix12(
        char: Char,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): Array<IntArray>? {
        val charCode = char.code
        // ASC12只支持ASCII字符 (0-255)
        if (charCode < 0 || charCode > ASCII_MAX) return null

        return try {
            // 1. 从Assets打开ASC12文件
            val inputStream = context.assets.open("char/ASC12")

            // 2. 计算偏移量 - 每个ASCII字符占12字节
            val offset = charCode * ASC_BYTES_PER_CHAR

            // 3. 读取该字符的字节数据
            inputStream.skip(offset.toLong())
            val buffer = ByteArray(ASC_BYTES_PER_CHAR)
            val bytesRead = inputStream.read(buffer)
            inputStream.close()

            if (bytesRead != ASC_BYTES_PER_CHAR) {
                return null
            }

            // 4. 将字节数据转换为12x12颜色点阵
            convertEnglishBytesTo12x12Colors(buffer, textColor, backgroundColor)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 自动判断字符类型并获取12x12点阵
     */
    fun getAutoDotMatrix12(
        text: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): Array<IntArray>? {
        if (text.isEmpty()) return null
        val char = text.first()

        return when {
            // 中文字符范围
            char.code in CHINESE_RANGE_START..CHINESE_RANGE_END -> getChineseDotMatrix12(text, textColor, backgroundColor)
            // ASCII字符范围
            char.code in 0..ASCII_MAX -> getEnglishDotMatrix12(char, textColor, backgroundColor)
            // 其他字符返回null
            else -> null
        }
    }

    /**
     * 批量获取点阵数据
     */
    fun getDotMatrixList12(
        text: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): List<Array<IntArray>?> {
        return text.map { char ->
            when {
                char.code in CHINESE_RANGE_START..CHINESE_RANGE_END ->
                    getChineseDotMatrix12(char.toString(), textColor, backgroundColor)

                char.code in 0..ASCII_MAX ->
                    getEnglishDotMatrix12(char, textColor, backgroundColor)

                else -> null
            }
        }
    }

    // ==================== 转换函数 ====================

    /**
     * 转换中文字节数据到12x12颜色点阵
     * HZK12格式：每行2字节，共12行，24字节
     */
    private fun convertChineseBytesTo12x12Colors(
        data: ByteArray,
        textColor: Int,
        backgroundColor: Int
    ): Array<IntArray> {
        // 先转换为布尔矩阵
        val booleanMatrix = convertHZKBytesTo12x12BooleanMatrix(data)

        // 解析颜色值
        val textR = (textColor shr 16) and 0xFF
        val textG = (textColor shr 8) and 0xFF
        val textB = textColor and 0xFF

        val bgR = (backgroundColor shr 16) and 0xFF
        val bgG = (backgroundColor shr 8) and 0xFF
        val bgB = backgroundColor and 0xFF

        // 创建颜色矩阵 (12*12, 每个元素是IntArray[3])
        val colors = Array(12 * 12) { IntArray(3) }

        for (row in 0 until 12) {
            for (col in 0 until 12) {
                val index = row * 12 + col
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

    /**
     * 转换英文字节数据到12x12颜色点阵
     * ASC12格式：每行1字节，共12行，12字节
     * 注意：ASC12通常是8像素宽，需要居中显示在12像素中
     */
    private fun convertEnglishBytesTo12x12Colors(
        data: ByteArray,
        textColor: Int,
        backgroundColor: Int
    ): Array<IntArray> {
        // 先转换为布尔矩阵（居中处理）
        val booleanMatrix = convertAscBytesTo12x12BooleanMatrix(data)

        // 解析颜色值
        val textR = (textColor shr 16) and 0xFF
        val textG = (textColor shr 8) and 0xFF
        val textB = textColor and 0xFF

        val bgR = (backgroundColor shr 16) and 0xFF
        val bgG = (backgroundColor shr 8) and 0xFF
        val bgB = backgroundColor and 0xFF

        // 创建颜色矩阵
        val colors = Array(12 * 12) { IntArray(3) }

        for (row in 0 until 12) {
            for (col in 0 until 12) {
                val index = row * 12 + col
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

    /**
     * 将HZK12的24字节转换为12x12布尔矩阵
     */
    private fun convertHZKBytesTo12x12BooleanMatrix(data: ByteArray): Array<BooleanArray> {
        val matrix = Array(12) { BooleanArray(12) }

        for (row in 0 until 12) {
            // 每行2个字节
            val byte1 = data[row * 2].toInt() and 0xFF
            val byte2 = data[row * 2 + 1].toInt() and 0xFF

            for (col in 0 until 12) {
                // 第0-7列：使用byte1的位
                // 第8-11列：使用byte2的位（byte2的高4位）
                val pixelOn = if (col < 8) {
                    val bitPos = 7 - col  // 从最高位开始
                    ((byte1 ushr bitPos) and 0x01) == 1
                } else {
                    val bitPos = 7 - (col - 8)  // byte2的高4位对应第8-11列
                    ((byte2 ushr bitPos) and 0x01) == 1
                }
                matrix[row][col] = pixelOn
            }
        }

        return matrix
    }

    /**
     * 将ASC12的12字节转换为12x12布尔矩阵（居中显示）
     * ASC12格式：每行1字节，每字节的低6位有效（6像素宽）
     * 为了显示完整，我们居中显示在12列中
     */
    private fun convertAscBytesTo12x12BooleanMatrix(data: ByteArray): Array<BooleanArray> {
        val matrix = Array(12) { BooleanArray(12) }

        for (row in 0 until 12) {
            if (row < data.size) {
                val byte = data[row].toInt() and 0xFF

                // 确定有效像素宽度和居中位置
                val effectiveWidth = 8  // ASC12通常有效宽度为8像素（使用整个字节）

                val startCol = (12 - effectiveWidth) / 2  // 居中起始位置

                // 解析字节的每一位（从最高位到最低位）
                for (i in 0 until effectiveWidth) {
                    val col = startCol + i
                    if (col < 12) {
                        val bitPos = 7 - i  // 从最高位(7)到最低位(0)
                        val pixelOn = ((byte ushr bitPos) and 0x01) == 1
                        matrix[row][col] = pixelOn
                    }
                }

                // 左右两侧的空白区域保持false
            }
        }

        return matrix
    }

    /**
     * 备选方案：如果ASC12是6像素宽（使用低6位）
     */
    private fun convertAscBytesTo12x12BooleanMatrix6Bit(data: ByteArray): Array<BooleanArray> {
        val matrix = Array(12) { BooleanArray(12) }

        for (row in 0 until 12) {
            if (row < data.size) {
                val byte = data[row].toInt() and 0xFF

                // 假设使用低6位（6像素宽）
                val effectiveWidth = 6
                val startCol = (12 - effectiveWidth) / 2  // 居中起始位置

                // 解析低6位（从高位到低位）
                for (i in 0 until effectiveWidth) {
                    val col = startCol + i
                    if (col < 12) {
                        val bitPos = 5 - i  // 使用第5位到第0位（低6位）
                        val pixelOn = ((byte ushr bitPos) and 0x01) == 1
                        matrix[row][col] = pixelOn
                    }
                }
            }
        }

        return matrix
    }

    /**
     * 二维数组格式的颜色矩阵（可选）
     */
    fun convertTo2DColors(colors: Array<IntArray>): Array<Array<IntArray>> {
        val size = 12
        val result = Array(size) { Array(size) { IntArray(3) } }

        for (row in 0 until size) {
            for (col in 0 until size) {
                val index = row * size + col
                result[row][col][0] = colors[index][0]
                result[row][col][1] = colors[index][1]
                result[row][col][2] = colors[index][2]
            }
        }

        return result
    }

    /**
     * 转换为位图格式（如果需要）
     */
    fun toBitmap(colors: Array<IntArray>): android.graphics.Bitmap? {
        val size = 12
        if (colors.size != size * size) return null

        val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)

        for (row in 0 until size) {
            for (col in 0 until size) {
                val index = row * size + col
                val color = android.graphics.Color.rgb(
                    colors[index][0],
                    colors[index][1],
                    colors[index][2]
                )
                bitmap.setPixel(col, row, color)
            }
        }

        return bitmap
    }
}