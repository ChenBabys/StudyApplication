package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * 不可用格子的设置方法
 */
interface DisabledViewImpl {
    /**
     * 设置格子是否可用
     * @param row 行索引
     * @param col 列索引
     * @param enabled 是否可用（true=可用，false=不可用）
     */
    fun setCellEnabled(row: Int, col: Int, enabled: Boolean)

    /**
     * 批量设置不可用格子
     */
    fun setDisabledCells(indices: Set<Int>)

    /**
     * 通过行列设置不可用格子
     */
    fun setDisabledCellsByRowCol(cells: List<Pair<Int, Int>>)

    /**
     * 检查格子是否不可用
     */
    fun isCellDisabled(row: Int, col: Int): Boolean

    /**
     * 清除所有不可用格子
     */
    fun clearDisabledCells()

    /**
     * 获取所有不可用格子的索引
     */
    fun getDisabledCellIndices(): Set<Int>

    /**
     * 获取所有不可用格子的行列位置
     */
    fun getDisabledCellPositions(): List<Pair<Int, Int>>

    /**
     * 特殊方法 - 强制设置不可用格子的颜色（用于特殊显示）
     */
    fun setDisabledCellColor(row: Int, col: Int, color: Int)

    /**
     * 批量设置不可用格子的颜色
     */
    fun setAllDisabledCellsColor(color: Int)
}