package com.godox.ble.studyapplication.canvas_grid.impl

import android.graphics.Canvas
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager.DragMode

/**
 * 选择器的一些公共事件
 */
interface SelectionCanvasImpl {
    fun setSelectionMode(enabled: Boolean)
    fun isInSelectionMode(): Boolean
    fun setDragMode(mode: DragMode)
    fun getDragMode(): DragMode
    fun drawSelection(canvas: Canvas)
    fun getBackgroundColor(): Int
    fun clearSelection()
}