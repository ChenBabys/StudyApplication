package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/11/18
 * Description: 公共的配置项接口
 */
interface CommonConfigImpl {
    fun setRowAndCols(rows: Int, cols: Int)
    fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int)
    fun getRow(): Int
    fun getCols(): Int
    fun getPixelColors(): Array<Array<IntArray>>
    fun setPixelColors(colors: Array<Array<IntArray>>)
    fun getGridBgColor(): Int
    fun setGridBgColor(color: Int)
}