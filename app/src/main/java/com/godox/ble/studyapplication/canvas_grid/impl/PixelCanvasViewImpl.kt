package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 绘制格子的开放接口
 */
interface PixelCanvasViewImpl : CommonViewImpl {
    /**
     * 是否开启触摸修改功能
     */
    fun setTouchDrawEnable(isTouchDrawEnable: Boolean)

    /**
     * 设置绘制的颜色
     */
    fun setDrawingColor(color: Int)

    /**
     * 是否正在擦除模式
     * 即是否进入擦除模式
     */
    fun setErasing(erasing: Boolean)

    /**
     * 判断是否正在擦除模式中
     */
    fun getIsErasing(): Boolean

    /**
     * 是否展示格子线条
     */
    fun showBorders(show: Boolean)
}