package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 接口的父接口
 */
interface CommonStateImpl {
    fun onPixelChanged(row: Int, col: Int, color: Int)
}