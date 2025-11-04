package com.godox.ble.studyapplication.canvas_grid.util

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