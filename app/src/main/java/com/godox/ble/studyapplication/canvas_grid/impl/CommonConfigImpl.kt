package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/11/18
 * Description: 公共的配置项接口
 */
interface CommonConfigImpl {
    fun setRowAndCols(rows: Int, cols: Int, disabledPixels: Set<Int>?)

    /**
     * 设置行列和背景色以及不可用的格子设置
     */
    fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int, disabledPixels: Set<Int>?)
    fun getRow(): Int
    fun getCols(): Int
    /**
     * 获取数据
     */
    fun getPixelColors(): Array<IntArray>

    /**
     * 获取数据，并且替换背景色
     */
    fun getPixelColorsReplaceNewBgColor(newBgColor: Int): Array<IntArray>

    /**
     * 设置数据
     */
    fun setPixelColors(colors: Array<IntArray>)

    /**
     * 背景色
     */
    fun getGridBgColor(): Int
    fun setGridBgColor(color: Int)

    /**
     * 是否开启：如果应用的数据中有rgb=0,0,0的黑色，则不应用，直接使用目前背景色替代
     */
    fun setNotApplyIfPixelBlackColor(isNotApply: Boolean)
}