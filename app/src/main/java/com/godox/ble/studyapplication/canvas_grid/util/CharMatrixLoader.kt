package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import android.graphics.Color
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.serialization.json.Json

/**
 * Author: ChenBabys
 * Date: 2025/11/18
 * Description: 具备12*12、10*10 的字母和数字点阵
 */
class CharMatrixLoader(private val context: Context) {
    /**
     * 预设点阵的类型
     */
    enum class MatrixType {
        Matrix8x8, Matrix10x10, Matrix12x12
    }

    private var mMatrixType = MatrixType.Matrix12x12

    /**
     * 存储当前数据（改为Array<IntArray>格式）
     */
    private lateinit var charMatrixMap: Map<Char, Array<IntArray>>

    /**
     * 加载json数据
     */
    fun load(matrixType: MatrixType): CharMatrixLoader {
        try {
            this.mMatrixType = matrixType
            val size = when (matrixType) {
                MatrixType.Matrix8x8 -> 8
                MatrixType.Matrix10x10 -> 10
                MatrixType.Matrix12x12 -> 12
            }
            val totalPixels = size * size

            val jsonName = when (mMatrixType) {
                MatrixType.Matrix8x8 -> "char_matrix_8x8.json"
                MatrixType.Matrix10x10 -> "char_matrix_10x10.json"
                MatrixType.Matrix12x12 -> "char_matrix_12x12.json"
            }

            val json = context.assets.open(jsonName).bufferedReader().use { it.readText() }
            val rawMap: Map<String, List<List<Int>>> = Json.decodeFromString(json)

            // 转换为新的一维数组格式
            charMatrixMap = rawMap.mapKeys { it.key.single() } // 转 String -> Char
                .mapValues { (_, value) ->
                    // 将二维点阵转换为一维数组
                    val matrixArray = Array(totalPixels) { IntArray(3) }

                    for (y in 0 until size) {
                        for (x in 0 until size) {
                            val index = y * size + x
                            val cellValue = if (y < value.size && x < value[y].size) {
                                value[y][x]
                            } else {
                                0  // 默认关闭
                            }
                            // 暂时只存储0/1值，颜色在matrixToColorArray中处理
                            matrixArray[index] = intArrayOf(cellValue, 0, 0)
                        }
                    }
                    matrixArray
                }
        } catch (e: Exception) {
            charMatrixMap = emptyMap()
            e.printStackTrace()
        }
        return this
    }

    /**
     * 获取当前字符的点阵
     */
    fun getCharMatrix(char: Char): Array<IntArray>? {
        return charMatrixMap[char]
    }

    /**
     * 将点阵转换为颜色数组（新格式）
     */
    fun matrixToColorArray(
        matrix: Array<IntArray>,
        onColor: Int,
        offColor: Int,
    ): Array<IntArray> {
        val size = when (mMatrixType) {
            MatrixType.Matrix8x8 -> 8
            MatrixType.Matrix10x10 -> 10
            MatrixType.Matrix12x12 -> 12
        }
        val totalPixels = size * size

        return Array(totalPixels) { index ->
            val cellValue = if (index < matrix.size) {
                matrix[index][0]  // 第一个值存储0/1
            } else {
                0  // 默认关闭
            }

            val color = if (cellValue == 1) onColor else offColor
            intArrayOf(
                Color.red(color),
                Color.green(color),
                Color.blue(color)
            )
        }
    }

    /**
     * 批量将点阵转换为颜色数组
     */
    fun batchMatrixToColorArray(
        chars: List<Char>,
        onColor: Int,
        offColor: Int
    ): Map<Char, Array<IntArray>> {
        return chars.associateWith { char ->
            val matrix = charMatrixMap[char]
            if (matrix != null) {
                matrixToColorArray(matrix, onColor, offColor)
            } else {
                // 返回默认黑色数组
                val size = when (mMatrixType) {
                    MatrixType.Matrix8x8 -> 8
                    MatrixType.Matrix10x10 -> 10
                    MatrixType.Matrix12x12 -> 12
                }
                val totalPixels = size * size
                Array(totalPixels) { intArrayOf(0, 0, 0) }
            }
        }
    }

    /**
     * 获取加载时创建的点阵长度
     */
    fun getMatrixLoadLength(): Int {
        return when (mMatrixType) {
            MatrixType.Matrix8x8 -> 8
            MatrixType.Matrix10x10 -> 10
            MatrixType.Matrix12x12 -> 12
        }
    }

    /**
     * 预生成所有字符的颜色数组（缓存优化）
     */
    fun preGenerateAllColors(onColor: Int, offColor: Int): Map<Char, Array<IntArray>> {
        return charMatrixMap.mapValues { (_, matrix) ->
            matrixToColorArray(matrix, onColor, offColor)
        }
    }

    /**
     * 获取字符列表
     */
    fun getAvailableChars(): List<Char> {
        return charMatrixMap.keys.toList()
    }
}