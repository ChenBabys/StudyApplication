package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/11/18
 * Description: 公共的配置项接口
 */
interface CommonConfigImpl {
    fun setRowAndCols(rows: Int, cols: Int, disabledPixels: Set<Int>?)
    fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int, disabledPixels: Set<Int>?)
    fun getRow(): Int
    fun getCols(): Int
    fun getPixelColors(): Array<IntArray>
    fun setPixelColors(colors: Array<IntArray>)
    fun getGridBgColor(): Int
    fun setGridBgColor(color: Int)
}