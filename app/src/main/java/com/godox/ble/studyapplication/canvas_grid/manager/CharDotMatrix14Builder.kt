package com.godox.ble.studyapplication.canvas_grid.manager

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color

/**
 * 支持中英文点阵
 */
class CharDotMatrix14Builder(private val context: Context) {

    // 读取ASC12字母点阵
    fun getAsc12DotMatrix(
        char: Char,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): Array<IntArray>? {
        // ASC12只包含ASCII字符 (0x00-0xFF)
        if (char.code < 0 || char.code > 255) return null

        return try {
            // 1. 从Assets打开ASC12文件
            val inputStream = context.assets.open("char/ASC12") // 请确保文件路径正确

            // 2. 计算偏移量
            // ASC12中每个字符占12字节（每行1字节，共12行，每字节8位表示8个像素）
            // 但需要扩展为12x12，通常每字节只使用低6位（表示6个像素）
            val bytesPerChar = 12
            val offset = char.code * bytesPerChar

            // 3. 读取该字符的字节数据
            inputStream.skip(offset.toLong())
            val buffer = ByteArray(bytesPerChar)
            val bytesRead = inputStream.read(buffer)
            inputStream.close()

            if (bytesRead != bytesPerChar) {
                return null
            }

            // 4. 将字节数据转换为12x12颜色点阵
            convertAscBytesTo12x12Colors(buffer, textColor, backgroundColor)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 读取HZK12中文点阵（保持原有功能）
    fun getChineseDotMatrix12(
        chinese: String,
        textColor: Int = 0xFF000000.toInt(),
        backgroundColor: Int = 0xFFFFFFFF.toInt()
    ): Array<IntArray>? {
        if (chinese.isEmpty() || chinese.first().code < 0x4E00) return null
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
            val bytesPerChar = 24
            val offset = ((qh - 0xA1) * 94L + (wh - 0xA1)) * bytesPerChar

            // 4. 读取该汉字的字节数据
            inputStream.skip(offset)
            val buffer = ByteArray(bytesPerChar)
            val bytesRead = inputStream.read(buffer)
            inputStream.close()

            if (bytesRead != bytesPerChar) {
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

        return if (char.code in 0x4E00..0x9FFF) {
            // 中文字符
            getChineseDotMatrix12(text, textColor, backgroundColor)
        } else if (char.code in 0..255) {
            // ASCII字符
            getAsc12DotMatrix(char, textColor, backgroundColor)
        } else {
            null
        }
    }

    // 转换ASC12字节数据到12x12颜色点阵
    private fun convertAscBytesTo12x12Colors(
        data: ByteArray,
        textColor: Int,
        backgroundColor: Int
    ): Array<IntArray> {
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
            val byte = data[row].toInt() and 0xFF

            // ASC12中每字节通常表示一行，每字节8位，但只有低6位有效（表示6个像素）
            // 我们需要将其扩展到12列，通常居中显示或左对齐
            val startCol = 3 // 居中显示：左右各空3列

            for (col in 0 until 12) {
                val index = row * 12 + col

                if (col >= startCol && col < startCol + 6) {
                    // 在6个有效像素范围内
                    val bitPos = 7 - (col - startCol) // 从最高位开始
                    val pixelOn = ((byte ushr bitPos) and 0x01) == 1

                    if (pixelOn) {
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
                } else {
                    // 左右空白区域
                    colors[index][0] = bgR
                    colors[index][1] = bgG
                    colors[index][2] = bgB
                }
            }
        }

        return colors
    }

    // 转换HZK12字节数据到12x12颜色点阵（重命名原函数）
    private fun convertHZKBytesTo12x12Colors(
        data: ByteArray,
        textColor: Int,
        backgroundColor: Int
    ): Array<IntArray> {
        val matrix = convertBytesTo12x12Matrix(data)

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
                if (matrix[row][col]) {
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

    // 辅助函数：将24字节转换为12x12布尔矩阵（HZK12用）
    private fun convertBytesTo12x12Matrix(data: ByteArray): Array<BooleanArray> {
        val matrix = Array(12) { BooleanArray(12) }
        for (row in 0 until 12) {
            val byte1 = data[row * 2].toInt() and 0xFF
            val byte2 = data[row * 2 + 1].toInt() and 0xFF

            for (col in 0 until 12) {
                val pixelOn = if (col < 8) {
                    val bitPos = 7 - col
                    ((byte1 ushr bitPos) and 0x01) == 1
                } else {
                    val bitPos = 7 - (col - 8)
                    ((byte2 ushr bitPos) and 0x01) == 1
                }
                matrix[row][col] = pixelOn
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
        val colors12 = getAutoDotMatrix12(text, textColor, backgroundColor) ?: return null

        // 计算总尺寸（12 + padding）
        val width = 12 + paddingLeft + paddingRight
        val height = 12 + paddingTop + paddingBottom

        // 创建颜色矩阵
        val colors = Array(width * height) { IntArray(3) }

        // 解析背景颜色
        val bgR = (backgroundColor shr 16) and 0xFF
        val bgG = (backgroundColor shr 8) and 0xFF
        val bgB = backgroundColor and 0xFF

        // 先用背景色填充整个区域
        for (i in 0 until width * height) {
            colors[i][0] = bgR
            colors[i][1] = bgG
            colors[i][2] = bgB
        }

        // 将12x12内容填充到指定位置
        for (row in 0 until 12) {
            for (col in 0 until 12) {
                val targetRow = row + paddingTop
                val targetCol = col + paddingLeft

                if (targetRow < height && targetCol < width) {
                    val targetIndex = targetRow * width + targetCol
                    val sourceIndex = row * 12 + col

                    colors[targetIndex][0] = colors12[sourceIndex][0]
                    colors[targetIndex][1] = colors12[sourceIndex][1]
                    colors[targetIndex][2] = colors12[sourceIndex][2]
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
        if (chinese.isEmpty() || chinese.first().code < 0x4E00) return null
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
        if (char.code !in 0..255) return null

        val text = char.toString()
        return build(text, textColor, backgroundColor, paddingTop, paddingBottom, paddingLeft, paddingRight)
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
}