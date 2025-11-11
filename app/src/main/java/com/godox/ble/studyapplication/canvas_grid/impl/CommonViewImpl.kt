package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 视图的公用方法
 */
interface CommonViewImpl {
    fun setRowAndCols(rows: Int, cols: Int)
    fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int)
    fun getRow(): Int
    fun getCols(): Int
    fun getPixelColors(): Array<Array<IntArray>>
    fun setPixelColors(colors: Array<Array<IntArray>>)
    fun setPixelColor(row: Int, col: Int, color: Int)
    fun getPixelColor(row: Int, col: Int): Int
    fun getColFromX(x: Float): Int
    fun getRowFromY(y: Float): Int
    fun getCellWidth(): Float
    fun getCellHeight(): Float
    fun getGridBgColor(): Int
    fun setGridBgColor(color: Int)
    fun clearPixelGrid()
    fun savePixelState()
    fun requestSelfInvalidate()
}