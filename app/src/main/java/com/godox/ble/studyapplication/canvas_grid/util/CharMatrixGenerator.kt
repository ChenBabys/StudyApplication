package com.godox.ble.studyapplication.canvas_grid.util

import android.graphics.Color


/**
 * Author: ChenBabys
 * Date: 2025/11/12
 * Description: 具备12*12、10*10 的字母和数字点阵
 */
@Deprecated("后续改为14*14再说")
class CharMatrixGenerator {
    /**
     * 预设点阵的类型
     */
    enum class MatrixType {
        Matrix10x10, Matrix12x12
    }

    private var mMatrixType = MatrixType.Matrix12x12

    /**
     * 设置点阵的类型
     */
    fun setMatrixType(mMatrixType: MatrixType) {
        this.mMatrixType = mMatrixType
    }

    /**
     * 获取字符的12x12点阵
     */
    fun getCharMatrix(char: Char): Array<IntArray>? {
        return when {
            char.isDigit() -> number12x12Matrices[char]
            char.isUpperCase() -> uppercase12x12Matrices[char]
            char.isLowerCase() -> lowercase12x12Matrices[char]
            else -> null
        }
    }

    /**
     * 将点阵转换为颜色数组
     */
    fun matrixToColorArray(
        matrix: Array<IntArray>,
        onColor: Int,
        offColor: Int,
    ): Array<Array<IntArray>> {
        return Array(12) { y ->
            Array(12) { x ->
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

    /**
     * 打印点阵（用于调试）
     */
    fun printMatrix(matrix: Array<IntArray>, char: Char? = null) {
        println("字符 '${char ?: "?"}' 的12x12点阵:")
        for (row in matrix) {
            for (cell in row) {
                print(if (cell == 1) "■" else " ")
            }
            println()
        }
        println()
    }

    /**
     * 12x12 数字点阵数据
     */
    private val number12x12Matrices by lazy {
        mapOf(
            '0' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0),
                intArrayOf(1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            '1' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0)
            ),
            '2' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0)
            ),
            '3' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            '4' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0)
            ),
            '5' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            '6' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            '7' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            '8' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            '9' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0)
            )
        )
    }

    /**
     * 12x12 大写字母点阵数据
     */
    private val uppercase12x12Matrices by lazy {
        mapOf(
            'A' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)
            ),
            'B' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0)
            ),
            'C' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0)
            ),
            'D' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            'E' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            'F' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            'G' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'H' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)
            ),
            'I' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            'J' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0)
            ),
            'K' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1)
            ),
            'L' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            'M' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 0, 0, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 1, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 1, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)
            ),
            'N' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 1, 1, 1, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 1, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)
            ),
            'O' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0)
            ),
            'P' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            'Q' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            'R' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1)
            ),
            'S' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'T' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0)
            ),
            'U' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0)
            ),
            'V' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0)
            ),
            'W' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 1, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 1, 1, 0, 0, 1, 1, 0, 1, 1),
                intArrayOf(1, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)
            ),
            'X' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)
            ),
            'Y' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0)
            ),
            'Z' to arrayOf(
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            )
        )
    }

    /**
     * 12x12 小写字母点阵数据
     */
    private val lowercase12x12Matrices by lazy {
        mapOf(
            'a' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0)
            ),
            'b' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            'c' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0)
            ),
            'd' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 0)
            ),
            'e' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            'f' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0)
            ),
            'g' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            'h' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0)
            ),
            'i' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            'j' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0)
            ),
            'k' to arrayOf(
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0)
            ),
            'l' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            'm' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 0, 0, 1, 1, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1)
            ),
            'n' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0)
            ),
            'o' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0)
            ),
            'p' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            'q' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0)
            ),
            'r' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            's' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            't' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0)
            ),
            'u' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 1, 1, 0)
            ),
            'v' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0)
            ),
            'w' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 1, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 1, 1, 1, 1, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 1, 1, 0, 0, 1, 1, 0, 1, 1),
                intArrayOf(1, 1, 1, 1, 0, 0, 0, 0, 1, 1, 1, 1),
                intArrayOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)
            ),
            'x' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0)
            ),
            'y' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0)
            ),
            'z' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0)
            )
        )
    }


    /**
     * 数字的10x10点阵
     */
    private val number10x10Matrices by lazy {
        mapOf(
            '0' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            '1' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 0, 0, 0)
            ),
            '2' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            '3' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            '4' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0)
            ),
            '5' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            '6' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            '7' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0)
            ),
            '8' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            '9' to arrayOf(
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
        )
    }

    /**
     * 10x10的大写字母点阵
     */
    private val uppercase10x10Matrices by lazy {
        mapOf(
            'A' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0)
            ),
            'B' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'C' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0)
            ),
            'D' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'E' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            'F' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0)
            ),
            'G' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0)
            ),
            'H' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0)
            ),
            'I' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 0, 0, 0)
            ),
            'J' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'K' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0)
            ),
            'L' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
            'M' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 0, 0, 0, 0)
            ),
            'N' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 1, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 1, 1, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 1)
            ),
            'O' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0)
            ),
            'P' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0)
            ),
            'Q' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 1, 1)
            ),
            'R' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0)
            ),
            'S' to arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'T' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0)
            ),
            'U' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'V' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0)
            ),
            'W' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 0, 1, 0, 0, 1, 1),
                intArrayOf(0, 1, 1, 0, 1, 1, 1, 0, 1, 1),
                intArrayOf(0, 1, 1, 1, 1, 0, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0)
            ),
            'X' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0)
            ),
            'Y' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0)
            ),
            'Z' to arrayOf(
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 1, 1)
            ),
        )
    }

    /**
     * 10*10的小写字母点阵
     */
    private val lowercase10x10Matrises by lazy {
        mapOf(
            'a' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1)
            ),
            'b' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0)
            ),
            'c' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0)
            ),
            'd' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0)
            ),
            'e' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            'f' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0)
            ),
            'g' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 1),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 1)
            ),
            'h' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 1, 1, 0)
            ),
            'i' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0)
            ),
            'j' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                // 最后一行往下延展一点
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0) // 可选：若允许第11行，则用于句号；否则忽略
            ).sliceArray(0..9), // 强制截取前10行
            'k' to arrayOf(
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 1, 1, 0, 0, 0, 1, 1, 0, 0)
            ),
            'l' to arrayOf(
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 0, 0, 0, 0, 0, 0)
            ),
            'm' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 1, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 1, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 1, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 1, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 1, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 1, 0, 1, 0, 0)
            ),
            'n' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 1, 0)
            ),
            'o' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            'p' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0)
            ),
            'q' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0)
            ),
            'r' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0)
            ),
            's' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0)
            ),
            't' to arrayOf(
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0)
            ),
            'u' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0)
            ),
            'v' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0)
            ),
            'w' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 1, 1),
                intArrayOf(0, 0, 0, 1, 1, 0, 1, 0, 1, 1),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 0, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 0, 0)
            ),
            'x' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            'y' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 0, 0)
            ),
            'z' to arrayOf(
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 1, 1, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 1, 1, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 0)
            )
        )
    }
}