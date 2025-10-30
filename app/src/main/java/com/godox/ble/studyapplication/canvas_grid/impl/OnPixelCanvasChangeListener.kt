package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 像素格子画布的回调
 */
interface OnPixelCanvasChangeListener : CommonStateImpl {
    fun onHistoryChanged(undoAvailable: Boolean, redoAvailable: Boolean)
}