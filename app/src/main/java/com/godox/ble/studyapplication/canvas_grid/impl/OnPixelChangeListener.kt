package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 没有绘制的像素格子的改变回调
 */
interface OnPixelChangeListener : CommonStateImpl {
    fun onSavePixelState()
    fun onPixelsCleared()
}