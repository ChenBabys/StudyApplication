package com.godox.ble.studyapplication.canvas_grid.manager

import android.content.Context

class CharOldManager {

    fun getChineseDotMatrix14(context: Context, chinese: String): Array<BooleanArray>? {
        if (chinese.isEmpty() || chinese.first().code < 0x4E00) return null
        val char = chinese.first()

        return try {
            // 1. 从Assets打开HZK12文件
            val inputStream = context.assets.open("char/HZK12")
            // 2. 计算GB2312内码和偏移量
            val code = char.toString().toByteArray(charset("GB2312"))
            if (code.size < 2) return null
            val qh = code[0].toInt() and 0xFF
            val wh = code[1].toInt() and 0xFF
            val offset = ((qh - 0xA1) * 94 + (wh - 0xA1)) * 28 // 14*14/8*16? 修正：应为 14*14/8 = 24.5，但实际存储为28字节
            // 更准确的偏移量： (94*(区码-1)+(位码-1))*每字模字节数
            val areaCode = qh - 0xA0
            val posCode = wh - 0xA0
            val offsetCorrected = (94 * (areaCode - 1) + (posCode - 1)) * 28L

            // 3. 读取该汉字的28字节数据
            inputStream.skip(offsetCorrected)
            val buffer = ByteArray(28)
            inputStream.read(buffer)
            inputStream.close()

            // 4. 将字节数据转换为14x14布尔点阵 (使用上面“核心转换步骤”的代码)
            convertBytesTo14x14Matrix(buffer)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 辅助函数：将28字节转换为14x14点阵
    private fun convertBytesTo14x14Matrix(data: ByteArray): Array<BooleanArray> {
        val matrix = Array(14) { BooleanArray(14) }
        for (row in 0 until 14) {
            val byte1 = data[row * 2].toInt() and 0xFF
            val byte2 = data[row * 2 + 1].toInt() and 0xFF
            for (col in 0 until 14) {
                val pixelOn = if (col < 8) {
                    ((byte1 ushr (7 - col)) and 0x01) == 1
                } else {
                    val bitPos = 7 - (col - 8)
                    // 关键：此处 (byte2 ushr 2) 是为了跳过每个字节最低的2位无效填充位[citation:2]
                    (((byte2 ushr 2) ushr bitPos) and 0x01) == 1
                }
                matrix[row][col] = pixelOn
            }
        }
        return matrix
    }

    /**
     * 新的方式
     */
    fun getChineseDotMatrix12(
        context: Context,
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
            convertBytesTo12x12Colors(buffer, textColor, backgroundColor)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 辅助函数：将24字节转换为12x12颜色点阵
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

    // 新的辅助函数：将24字节转换为12x12颜色点阵，每个像素是Int数组[R,G,B]
    private fun convertBytesTo12x12Colors(data: ByteArray, textColor: Int, backgroundColor: Int): Array<IntArray> {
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

    // 备选版本：返回二维数组格式，更方便处理
    private fun convertBytesTo12x12Colors2D(data: ByteArray, textColor: Int, backgroundColor: Int): Array<Array<IntArray>> {
        val matrix = convertBytesTo12x12Matrix(data)

        // 解析颜色值
        val textR = (textColor shr 16) and 0xFF
        val textG = (textColor shr 8) and 0xFF
        val textB = textColor and 0xFF

        val bgR = (backgroundColor shr 16) and 0xFF
        val bgG = (backgroundColor shr 8) and 0xFF
        val bgB = backgroundColor and 0xFF

        // 创建二维颜色矩阵
        val colors = Array(12) { Array(12) { IntArray(3) } }

        for (row in 0 until 12) {
            for (col in 0 until 12) {
                if (matrix[row][col]) {
                    // 文字部分
                    colors[row][col][0] = textR
                    colors[row][col][1] = textG
                    colors[row][col][2] = textB
                } else {
                    // 背景部分
                    colors[row][col][0] = bgR
                    colors[row][col][1] = bgG
                    colors[row][col][2] = bgB
                }
            }
        }

        return colors
    }


}