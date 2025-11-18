package com.godox.ble.studyapplication.canvas_grid.manager

import android.content.Context
import android.graphics.Color
import com.godox.ble.studyapplication.canvas_grid.impl.CommonConfigImpl
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.PixelPlayViewImpl
import com.godox.ble.studyapplication.canvas_grid.util.FullScreenCharGenerator
import com.godox.ble.studyapplication.canvas_grid.util.FullScreenCharGenerator1
import com.godox.ble.studyapplication.canvas_grid.util.FullScreenCharGenerator2
import com.godox.ble.studyapplication.canvas_grid.util.SVGCharGenerator

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 弹幕字母转到格子画布上的管理器
 */
class SimpleBarrameManager(private val context: Context, private val pixelViewImpl: CommonConfigImpl) {
    private val generator = FullScreenCharGenerator(context)
    private var currentFrames: List<Array<Array<IntArray>>> = emptyList()
    private var gridSize = 12

    /**
     * 设置格子的个数
     */
    fun setGridSize(size: Int) {
        this.gridSize = size
    }

    /**
     * 生成弹幕帧序列
     */
    fun generateFrames(text: String, textColor: Int = Color.WHITE): List<Array<Array<IntArray>>> {
        currentFrames = generator.textToFullScreenFrames(
            text = text,
            gridSize = gridSize,
            textColor = textColor,
            backgroundColor = pixelViewImpl.getGridBgColor()
        )
        return currentFrames
    }

    /**
     * 获取帧数量
     */
    fun getFrameCount(): Int = currentFrames.size

    /**
     * 获取指定帧
     */
    fun getFrame(index: Int): Array<Array<IntArray>>? {
        return currentFrames.getOrNull(index)
    }

    /**
     * 获取所有帧
     */
    fun getAllFrames(): List<Array<Array<IntArray>>> = currentFrames

    /**
     * 清空帧
     */
    fun clear() {
        currentFrames = emptyList()
    }
}