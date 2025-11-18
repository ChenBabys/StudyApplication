package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import android.graphics.Color
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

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
        Matrix10x10, Matrix12x12
    }

    private var mMatrixType = MatrixType.Matrix12x12

    /**
     * 存储当前数据
     */
    private lateinit var charMatrixMap: Map<Char, Array<IntArray>>

    /**
     * 加载json数据
     */
    fun load(matrixType: MatrixType): CharMatrixLoader {
        try {
            this.mMatrixType = matrixType
            val jsonName = when (mMatrixType) {
                MatrixType.Matrix10x10 -> "char_matrix_10x10.json"
                MatrixType.Matrix12x12 -> "char_matrix_12x12.json"
            }
            val json = context.assets.open(jsonName).bufferedReader().use { it.readText() }
            val type = object : TypeToken<Map<String, List<List<Int>>>>() {}.type
            val rawMap: Map<String, List<List<Int>>> = Gson().fromJson(json, type)
            charMatrixMap = rawMap.mapKeys { it.key.single() } // 转 String -> Char
                .mapValues { (_, value) ->
                    value.map { row -> row.toIntArray() }.toTypedArray()
                }
        } catch (e: Exception) {
            charMatrixMap = emptyMap()
            e.printStackTrace()
        }
        return this
    }

    /**
     * 获取当前字符
     */
    fun getCharMatrix(char: Char): Array<IntArray>? {
        return charMatrixMap[char]
    }

    /**
     * 将点阵转换为颜色数组
     */
    fun matrixToColorArray(
        matrix: Array<IntArray>,
        onColor: Int,
        offColor: Int,
    ): Array<Array<IntArray>> {
        val length = when (mMatrixType) {
            MatrixType.Matrix10x10 -> 10
            MatrixType.Matrix12x12 -> 12
        }
        return Array(length) { y ->
            Array(length) { x ->
                val color = if (matrix[y][x] == 1) onColor else offColor
                intArrayOf(
                    Color.red(color),
                    Color.green(color),
                    Color.blue(color),
                    // Color.alpha(color) 不需要透明度，要不然目前格子生不出样本
                )
            }
        }
    }

}