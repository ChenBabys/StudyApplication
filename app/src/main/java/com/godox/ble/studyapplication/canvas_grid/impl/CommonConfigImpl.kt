package com.godox.ble.studyapplication.canvas_grid.impl

interface CommonConfigImpl {
    /**
     * 设置行与列
     */
    fun setRowAndCols(rows: Int, cols: Int)

    /**
     * 是否展示格子线条
     */
    fun showBorders(show: Boolean)
}