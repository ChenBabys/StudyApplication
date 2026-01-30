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
fun Array<IntArray>.deepCopy(): Array<IntArray> {
    return Array(this.size) { index ->
        this[index].copyOf()
    }
}

/**
 * 扩展函数,对一组数组做置顶操作
 */
inline fun Array<IntArray>.map2D(transform: (IntArray) -> IntArray): Array<IntArray> {
    return Array(this.size) { index ->
        transform(this[index])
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
fun Array<IntArray>.rotateClockwise(rows: Int, cols: Int): Array<IntArray> {
    val total = rows * cols
    val rotated = Array(total) { IntArray(3) }

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val srcIndex = row * cols + col
            // 旋转后：新行 = col，新列 = rows-1-row
            val dstRow = col
            val dstCol = rows - 1 - row
            val dstIndex = dstRow * rows + dstCol  // 注意：旋转后行数=原列数

            if (srcIndex < this.size && dstIndex < rotated.size) {
                val src = this[srcIndex]
                rotated[dstIndex][0] = src[0]
                rotated[dstIndex][1] = src[1]
                rotated[dstIndex][2] = src[2]
            }
        }
    }

    return rotated
}

/**
 * 逆时针旋转90度
 */
fun Array<IntArray>.rotateCounterClockwise(rows: Int, cols: Int): Array<IntArray> {
    val total = rows * cols
    val rotated = Array(total) { IntArray(3) }

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val srcIndex = row * cols + col
            // 逆时针旋转后：新行 = cols-1-col，新列 = row
            val dstRow = cols - 1 - col
            val dstCol = row
            val dstIndex = dstRow * rows + dstCol  // 注意：旋转后行数=原列数

            if (srcIndex < this.size && dstIndex < rotated.size) {
                val src = this[srcIndex]
                rotated[dstIndex][0] = src[0]
                rotated[dstIndex][1] = src[1]
                rotated[dstIndex][2] = src[2]
            }
        }
    }

    return rotated
}


/**
 * 水平翻转
 */
fun Array<IntArray>.flipHorizontal(rows: Int, cols: Int): Array<IntArray> {
    val total = rows * cols
    val flipped = Array(total) { IntArray(3) }

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val srcIndex = row * cols + col
            val dstCol = cols - 1 - col
            val dstIndex = row * cols + dstCol

            if (srcIndex < this.size && dstIndex < flipped.size) {
                val src = this[srcIndex]
                flipped[dstIndex][0] = src[0]
                flipped[dstIndex][1] = src[1]
                flipped[dstIndex][2] = src[2]
            }
        }
    }

    return flipped
}

/**
 * 垂直翻转
 */
fun Array<IntArray>.flipVertical(rows: Int, cols: Int): Array<IntArray> {
    val total = rows * cols
    val flipped = Array(total) { IntArray(3) }

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val srcIndex = row * cols + col
            val dstRow = rows - 1 - row
            val dstIndex = dstRow * cols + col

            if (srcIndex < this.size && dstIndex < flipped.size) {
                val src = this[srcIndex]
                flipped[dstIndex][0] = src[0]
                flipped[dstIndex][1] = src[1]
                flipped[dstIndex][2] = src[2]
            }
        }
    }
    return flipped
}

/**
 * 将像素数组转换为一维IntArray颜色值
 */
fun Array<IntArray>.toColorArray(): IntArray {
    return IntArray(this.size) { index ->
        val rgb = this[index]
        if (rgb.size >= 3) {
            Color.rgb(rgb[0], rgb[1], rgb[2])
        } else {
            Color.BLACK
        }
    }
}

/**
 * 从一维IntArray颜色值转换为像素数组格式
 */
fun IntArray.toPixelArray(rows: Int, cols: Int): Array<IntArray> {
    val total = rows * cols
    return Array(total) { index ->
        if (index < this.size) {
            val color = this[index]
            intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
        } else {
            IntArray(3)
        }
    }
}

/**
 * 裁剪矩形区域
 */
fun Array<IntArray>.cropPixels(rows: Int, cols: Int, rect: Rect): Array<IntArray> {
    val cropRect = rect.normalize()
    val cropRows = cropRect.height()
    val cropCols = cropRect.width()
    val cropTotal = cropRows * cropCols

    return Array(cropTotal) { index ->
        val cropRow = index / cropCols
        val cropCol = index % cropCols
        val srcRow = cropRect.top + cropRow
        val srcCol = cropRect.left + cropCol
        val srcIndex = srcRow * cols + srcCol

        if (srcRow in 0 until rows && srcCol in 0 until cols && srcIndex < this.size) {
            this[srcIndex].copyOf()
        } else {
            IntArray(3)  // 默认黑色
        }
    }
}

/**
 * 缩放像素数据（最近邻插值）
 */
fun Array<IntArray>.scalePixels(srcRows: Int, srcCols: Int, dstRows: Int, dstCols: Int): Array<IntArray> {
    val total = dstRows * dstCols
    val scaled = Array(total) { IntArray(3) }

    for (i in 0 until dstRows) {
        for (j in 0 until dstCols) {
            val srcRow = (i * srcRows) / dstRows
            val srcCol = (j * srcCols) / dstCols
            val srcIndex = srcRow * srcCols + srcCol
            val dstIndex = i * dstCols + j

            if (srcIndex < this.size && dstIndex < scaled.size) {
                val src = this[srcIndex]
                scaled[dstIndex][0] = src[0]
                scaled[dstIndex][1] = src[1]
                scaled[dstIndex][2] = src[2]
            }
        }
    }

    return scaled
}

/**
 * 比较两个像素数组是否相同（忽略Alpha）
 */
fun Array<IntArray>.isSamePixels(other: Array<IntArray>, tolerance: Int = 0): Boolean {
    if (this.size != other.size) return false

    for (i in this.indices) {
        val rgb1 = this[i]
        val rgb2 = other[i]
        if (rgb1.size < 3 || rgb2.size < 3) return false

        if (abs(rgb1[0] - rgb2[0]) > tolerance ||
            abs(rgb1[1] - rgb2[1]) > tolerance ||
            abs(rgb1[2] - rgb2[2]) > tolerance) {
            return false
        }
    }

    return true
}

/**
 * 将像素数组转换为字符串（用于调试）
 */
fun Array<IntArray>.toPixelString(rows: Int, cols: Int): String {
    val sb = StringBuilder()
    sb.append("像素数据(${rows}×${cols}):\n")

    for (row in 0 until rows) {
        sb.append("行${row}: ")
        for (col in 0 until cols) {
            val index = row * cols + col
            if (index < this.size) {
                val rgb = this[index]
                sb.append("[${rgb[0]},${rgb[1]},${rgb[2]}] ")
            } else {
                sb.append("[X] ")
            }
        }
        sb.append("\n")
    }

    return sb.toString()
}
