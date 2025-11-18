package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 视图的公用方法
 */
interface CommonViewImpl: CommonConfigImpl {
    fun setPixelColor(row: Int, col: Int, color: Int)
    fun getPixelColor(row: Int, col: Int): Int
    fun getColFromX(x: Float): Int
    fun getRowFromY(y: Float): Int
    fun getCellWidth(): Float
    fun getCellHeight(): Float
    fun clearPixelGrid()
    fun savePixelState()
    fun requestSelfInvalidate()
}