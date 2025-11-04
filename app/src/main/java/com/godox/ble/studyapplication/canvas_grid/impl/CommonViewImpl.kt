package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 视图的公用方法
 */
interface CommonViewImpl {
    fun getRow(): Int
    fun getCols(): Int
    fun getPixelColors(): Array<Array<IntArray>>
    fun setPixelColors(colors: Array<Array<IntArray>>)
    fun clearPixelGrid()
    fun savePixelState()
}