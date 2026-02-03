package com.godox.ble.studyapplication.canvas_grid.impl

import com.godox.ble.studyapplication.canvas_grid.manager.TransformManager.TransformDetailType

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 像素格子画布的回调
 */
interface OnPixelCanvasChangeListener : CommonStateImpl {
    fun onHistoryChanged(undoAvailable: Boolean, redoAvailable: Boolean)
    fun onPixelsMoved()  // 像素移动完成回调
    fun onSelectionChanged(hasSelection: Boolean)  // 选择状态变化
    fun onCanvasTransformed(transformType: TransformDetailType)
    fun onPixelsCleared()
}