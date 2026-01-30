package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import android.graphics.Color
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.serialization.json.Json
import java.util.BitSet

/**
 * 性能更优的[CharMatrixLoader]
 */
class OptimizedCharMatrixLoader(private val context: Context) {
    enum class MatrixType(val size: Int) {
        Matrix8x8(8),
        Matrix10x10(10),
        Matrix12x12(12)
    }

    private var currentType = MatrixType.Matrix12x12

    // 使用更紧凑的存储：每个点阵存储为BitSet
    private lateinit var charMatrixMap: Map<Char, BitSet>

    // 颜色缓存
    private val colorCache = mutableMapOf<Pair<Int, Int>, Map<Char, Array<IntArray>>>()

    /**
     * 加载并优化存储
     */
    fun load(matrixType: MatrixType): OptimizedCharMatrixLoader {
        try {
            this.currentType = matrixType
            val size = matrixType.size
            val totalPixels = size * size

            val jsonName = when (matrixType) {
                MatrixType.Matrix8x8 -> "char_matrix_8x8.json"
                MatrixType.Matrix10x10 -> "char_matrix_10x10.json"
                MatrixType.Matrix12x12 -> "char_matrix_12x12.json"
            }

            val json = context.assets.open(jsonName).bufferedReader().use { it.readText() }
            val rawMap: Map<String, List<List<Int>>> = Json.decodeFromString(json)

            // 使用BitSet存储，极大节省内存
            charMatrixMap = rawMap.mapKeys { it.key.single() }
                .mapValues { (_, value) ->
                    val bitSet = BitSet(totalPixels)
                    for (y in 0 until size) {
                        for (x in 0 until size) {
                            val index = y * size + x
                            if (y < value.size && x < value[y].size && value[y][x] == 1) {
                                bitSet.set(index)
                            }
                        }
                    }
                    bitSet
                }

            // 清空颜色缓存
            colorCache.clear()

        } catch (e: Exception) {
            charMatrixMap = emptyMap()
            e.printStackTrace()
        }
        return this
    }

    /**
     * 从BitSet生成颜色数组
     */
    fun matrixToColorArray(
        bitSet: BitSet,
        onColor: Int,
        offColor: Int
    ): Array<IntArray> {
        val size = currentType.size
        val totalPixels = size * size
        val onR = Color.red(onColor)
        val onG = Color.green(onColor)
        val onB = Color.blue(onColor)
        val offR = Color.red(offColor)
        val offG = Color.green(offColor)
        val offB = Color.blue(offColor)

        return Array(totalPixels) { index ->
            if (bitSet.get(index)) {
                intArrayOf(onR, onG, onB)
            } else {
                intArrayOf(offR, offG, offB)
            }
        }
    }

    /**
     * 获取带缓存的颜色数组
     */
    fun getCharColors(
        char: Char,
        onColor: Int,
        offColor: Int
    ): Array<IntArray>? {
        val cacheKey = onColor to offColor
        val cachedMap = colorCache.getOrPut(cacheKey) {
            mutableMapOf()
        }

        return cachedMap.getOrElse(char) {
            val bitSet = charMatrixMap[char] ?: return null
            matrixToColorArray(bitSet, onColor, offColor)
        }
    }

    /**
     * 批量获取（带缓存）
     */
    fun getCharsColors(
        chars: List<Char>,
        onColor: Int,
        offColor: Int
    ): Map<Char, Array<IntArray>> {
        val cacheKey = onColor to offColor
        val cachedMap = colorCache.getOrPut(cacheKey) {
            mutableMapOf()
        }

        val result = mutableMapOf<Char, Array<IntArray>>()
        for (char in chars) {
            result[char] = cachedMap.getOrElse(char) {
                val bitSet = charMatrixMap[char] ?: BitSet(currentType.size * currentType.size)
                matrixToColorArray(bitSet, onColor, offColor)
            }
        }
        return result
    }

    fun getMatrixSize(): Int = currentType.size
}