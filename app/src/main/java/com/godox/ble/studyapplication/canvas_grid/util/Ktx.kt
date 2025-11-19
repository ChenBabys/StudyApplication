package com.godox.ble.studyapplication.canvas_grid.util

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Rect
import androidx.annotation.ColorInt
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 一些扩展函数
 */

/**
 * 深拷贝帧数据
 */
fun Array<Array<IntArray>>.deepCopy(): Array<Array<IntArray>> {
    return Array(this.size) { x ->
        Array(this[x].size) { y ->
            this[x][y].copyOf()
        }
    }
}

/**
 * 扩展函数,对一组数组做置顶操作
 */
inline fun Array<Array<IntArray>>.map2D(transform: (IntArray) -> IntArray): Array<Array<IntArray>> {
    return Array(this.size) { x ->
        Array(this[x].size) { y ->
            transform(this[x][y])
        }
    }
}

/**
 * Rect扩展函数 - 规范化矩形
 */
fun Rect.normalize(): Rect {
    return Rect(
        min(left, right),
        min(top, bottom),
        max(left, right),
        max(top, bottom)
    )
}

/**
 * 仅比较RGB分量，忽略透明度
 * 不要计算透明度，计算就不准确了，这些
 */
@SuppressLint("SupportAnnotationUsage")
@ColorInt
fun Int.isSameRgb(color2: Int, tolerance: Int = 0): Boolean {
    return abs(Color.red(this) - Color.red(color2)) <= tolerance &&
            abs(Color.green(this) - Color.green(color2)) <= tolerance &&
            abs(Color.blue(this) - Color.blue(color2)) <= tolerance
    // 不比较alpha通道
}

/**
 * 比较RGBA，包括透明度
 */
fun Int.isSameRgba(color2: Int, tolerance: Int = 0): Boolean {
    return abs(Color.alpha(this) - Color.alpha(color2)) <= tolerance &&
            abs(Color.red(this) - Color.red(color2)) <= tolerance &&
            abs(Color.green(this) - Color.green(color2)) <= tolerance &&
            abs(Color.blue(this) - Color.blue(color2)) <= tolerance
}


/**
 * 顺时针旋转90度
 */
fun Array<Array<IntArray>>.rotateClockwise(): Array<Array<IntArray>> {
    val rows = this.size
    val cols = this[0].size
    val rotated = Array(cols) { Array(rows) { IntArray(3) } }

    for (i in 0 until rows) {
        for (j in 0 until cols) {
            rotated[j][rows - 1 - i] = this[i][j].copyOf()
        }
    }

    return rotated
}

/**
 * 逆时针旋转90度
 */
fun Array<Array<IntArray>>.rotateCounterClockwise(): Array<Array<IntArray>> {
    val rows = this.size
    val cols = this[0].size
    val rotated = Array(cols) { Array(rows) { IntArray(3) } }

    for (i in 0 until rows) {
        for (j in 0 until cols) {
            rotated[cols - 1 - j][i] = this[i][j].copyOf()
        }
    }

    return rotated
}


/**
 * 水平翻转
 */
fun Array<Array<IntArray>>.flipHorizontal(): Array<Array<IntArray>> {
    val rows = this.size
    val cols = this[0].size
    val flipped = Array(rows) { Array(cols) { IntArray(3) } }

    for (i in 0 until rows) {
        for (j in 0 until cols) {
            flipped[i][cols - 1 - j] = this[i][j].copyOf()
        }
    }

    return flipped
}

/**
 * 垂直翻转
 */
fun Array<Array<IntArray>>.flipVertical(): Array<Array<IntArray>> {
    val rows = this.size
    val cols = this[0].size
    val flipped = Array(rows) { Array(cols) { IntArray(3) } }

    for (i in 0 until rows) {
        for (j in 0 until cols) {
            flipped[rows - 1 - i][j] = this[i][j].copyOf()
        }
    }

    return flipped
}



