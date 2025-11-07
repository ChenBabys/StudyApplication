package com.godox.ble.studyapplication.canvas_grid.manager

import android.graphics.Rect
import android.util.Log
import kotlin.math.max
import kotlin.math.min

/**
 * 选择区域管理类
 */
class SelectionManager {
    private val TAG = "SelectionManager"
    var isSelecting = false
    var startRow = -1
    var startCol = -1
    var endRow = -1
    var endCol = -1
    var isDragging = false
    var dragOffsetX = 0
    var dragOffsetY = 0


    fun startSelection(row: Int, col: Int) {
        isSelecting = true
        isDragging = false
        startRow = row
        startCol = col
        endRow = row
        endCol = col
        Log.d(TAG, "Started selection at ($row, $col)")
    }

    fun updateSelection(row: Int, col: Int) {
        endRow = row
        endCol = col
        Log.d(TAG, "Updated selection to ($row, $col), bounds: ${getSelectionBounds()}")
    }

    fun endSelection() {
        isSelecting = false
        // 确保start在左上角，end在右下角
        val (top, bottom) = if (startRow <= endRow) startRow to endRow else endRow to startRow
        val (left, right) = if (startCol <= endCol) startCol to endCol else endCol to startCol
        startRow = top
        startCol = left
        endRow = bottom
        endCol = right

        Log.d(TAG, "Ended selection, final bounds: ${getSelectionBounds()}")
    }

    fun startDrag(row: Int, col: Int) {
        isDragging = true
        isSelecting = false
//        dragOffsetX = col - startCol
//        dragOffsetY = row - startRow

        dragOffsetX = col - min(startCol, endCol)
        dragOffsetY = row - min(startRow, endRow)

        Log.d(TAG, "Started drag from ($row, $col), offset=($dragOffsetX, $dragOffsetY)")
    }

    fun getSelectedPixels(pixelColors: Array<Array<IntArray>>): Array<Array<IntArray>>? {
        if (!hasSelection()) return null

        val rows = endRow - startRow + 1
        val cols = endCol - startCol + 1
        val selected = Array(rows) { Array(cols) { IntArray(4) } }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val sourceRow = startRow + r
                val sourceCol = startCol + c
                if (sourceRow in pixelColors.indices && sourceCol in pixelColors[0].indices) {
                    selected[r][c] = pixelColors[sourceRow][sourceCol].copyOf()
                }
            }
        }
        return selected
    }

    fun hasSelection(): Boolean {
        //val hasSel=startRow >= 0 && startCol >= 0 && endRow >= 0 && endCol >= 0
        val hasSel = (startRow != endRow || startCol != endCol)
        Log.d(TAG, "hasSelection: $hasSel (start=($startRow,$startCol), end=($endRow,$endCol))")
        return hasSel
    }

    fun getSelectionBounds(): Rect {
        // return android.graphics.Rect(startCol, startRow, endCol, endRow)
        val rect = Rect(
            min(startCol, endCol),
            min(startRow, endRow),
            max(startCol, endCol),
            max(startRow, endRow)
        )
        Log.d(TAG, "getSelectionBounds: $rect")
        return rect
    }

    fun clear() {
        isSelecting = false
        isDragging = false
        startRow = -1
        startCol = -1
        endRow = -1
        endCol = -1
        dragOffsetX = 0
        dragOffsetY = 0
        Log.d(TAG, "Cleared selection")
    }

    // 添加调试方法
    fun debugState(): String {
        return "${TAG}: selecting=$isSelecting, dragging=$isDragging, " +
                "start=($startRow,$startCol), end=($endRow,$endCol), " +
                "hasSelection=${hasSelection()}"
    }
}