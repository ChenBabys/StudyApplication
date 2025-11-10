package com.godox.ble.studyapplication.canvas_grid.impl

import android.graphics.Canvas
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager.DragMode
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager.DragScopeType

/**
 * 选择器的一些公共事件
 */
interface SelectionCanvasImpl {
    fun setSelectionMode(enabled: Boolean)
    fun isInSelectionMode(): Boolean
    fun setDragMode(mode: DragMode)
    fun getDragMode(): DragMode
    fun setDragScopeType(type: DragScopeType)
    fun getDragScopeType(): DragScopeType
    fun drawSelection(canvas: Canvas)
    fun getGridBgColor(): Int
    fun setLoopBoundaryEnabled(enabled: Boolean)
    fun isLoopBoundaryEnabled(): Boolean
    fun clearSelection()
}