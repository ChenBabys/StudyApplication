package com.godox.ble.studyapplication.canvas_grid.manager

import android.os.Handler
import android.os.Looper
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import kotlin.math.abs
import kotlin.random.Random


/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 闪烁效果管理器
 */
class FlashEffectManager(private val gridViewImpl: CommonViewImpl) {
    private var originalColors: Array<IntArray>? = null
    private val handler = Handler(Looper.getMainLooper())

    var flashMode = FlashMode.NORMAL
    var isActive = false

    enum class FlashMode {
        NORMAL,      // 整体闪烁
        ALTERNATING, // 交替闪烁
        RANDOM,      // 随机闪烁
        WAVE         // 波浪式闪烁
    }

    /**
     * 开始闪烁
     */
    fun startFlash(
        colors: Array<IntArray>,
        mode: FlashMode = FlashMode.NORMAL,
        interval: Long = 300L
    ) {
        if (isActive) return

        originalColors = colors
        flashMode = mode
        isActive = true

        when (mode) {
            FlashMode.NORMAL -> startNormalFlash(interval)
            FlashMode.ALTERNATING -> startAlternatingFlash(interval)
            FlashMode.RANDOM -> startRandomFlash(interval)
            FlashMode.WAVE -> startWaveFlash(interval)
        }
    }

    /**
     * 停止闪烁
     */
    fun stopFlash() {
        isActive = false
        handler.removeCallbacksAndMessages(null)
        originalColors?.let {
            gridViewImpl.setPixelColors(it)
        }
    }


    private fun startNormalFlash(interval: Long) {
        var showOriginal = true

        val flashTask = object : Runnable {
            override fun run() {
                if (isActive) {
                    val displayColors = if (showOriginal) {
                        originalColors!!
                    } else {
                        createSolidColorArray(intArrayOf(255, 255, 255))
                    }
                    gridViewImpl.setPixelColors(displayColors)
                    showOriginal = !showOriginal
                    handler.postDelayed(this, interval)
                }
            }
        }
        handler.post(flashTask)
    }

    private fun startAlternatingFlash(interval: Long) {
        var frame = 0

        val flashTask = object : Runnable {
            override fun run() {
                if (isActive) {
                    val displayColors = if (frame % 2 == 0) {
                        originalColors!!
                    } else {
                        // 创建棋盘格闪烁效果
                        createCheckerboardArray()
                    }
                    gridViewImpl.setPixelColors(displayColors)
                    frame++
                    handler.postDelayed(this, interval)
                }
            }
        }
        handler.post(flashTask)
    }

    private fun startRandomFlash(interval: Long) {
        val flashTask = object : Runnable {
            override fun run() {
                if (isActive) {
                    val randomColors = createRandomFlashArray()
                    gridViewImpl.setPixelColors(randomColors)
                    handler.postDelayed(this, interval)
                }
            }
        }
        handler.post(flashTask)
    }

    private fun startWaveFlash(interval: Long) {
        var wavePosition = 0

        val flashTask = object : Runnable {
            override fun run() {
                if (isActive) {
                    val waveColors = createWaveArray(wavePosition)
                    gridViewImpl.setPixelColors(waveColors)
                    wavePosition = (wavePosition + 1) % gridViewImpl.getRow()
                    handler.postDelayed(this, interval)
                }
            }
        }
        handler.post(flashTask)
    }

    private fun createSolidColorArray(color: IntArray): Array<IntArray> {
        val rows = gridViewImpl.getRow()
        val cols = gridViewImpl.getCols()
        val total = rows * cols

        // 创建颜色的副本，确保每个格子独立
        val colorCopy = color.copyOf()

        return Array(total) {
            colorCopy.copyOf()  // 每个格子都需要独立副本
        }
    }

    private fun createCheckerboardArray(): Array<IntArray> {
        val rows = gridViewImpl.getRow()
        val cols = gridViewImpl.getCols()
        val total = rows * cols
        val white = intArrayOf(255, 255, 255)
        val black = intArrayOf(0, 0, 0)

        return Array(total) { index ->
            val x = index / cols  // 行
            val y = index % cols  // 列

            if ((x + y) % 2 == 0) {
                white.copyOf()  // 白色
            } else {
                black.copyOf()  // 黑色
            }
        }
    }

    private fun createRandomFlashArray(): Array<IntArray> {
        val rows = gridViewImpl.getRow()
        val cols = gridViewImpl.getCols()
        val total = rows * cols
        val random = Random(System.currentTimeMillis())

        return Array(total) { index ->
            val x = index / cols  // 行
            val y = index % cols  // 列

            if (random.nextBoolean()) {
                intArrayOf(255, 255, 255) // 白色
            } else {
                // 获取原始颜色
                val originalIndex = x * cols + y
                if (originalIndex < originalColors!!.size) {
                    originalColors!![originalIndex].copyOf()
                } else {
                    intArrayOf(0, 0, 0)  // 默认黑色
                }
            }
        }
    }

    private fun createWaveArray(position: Int): Array<IntArray> {
        val rows = gridViewImpl.getRow()
        val cols = gridViewImpl.getCols()
        val total = rows * cols

        return Array(total) { index ->
            val x = index / cols  // 行
            val y = index % cols  // 列

            val distance = abs(x - position)
            if (distance <= 2) { // 波浪宽度
                intArrayOf(255, 255, 255) // 白色
            } else {
                // 获取原始颜色
                val originalIndex = x * cols + y
                if (originalIndex < originalColors!!.size) {
                    originalColors!![originalIndex].copyOf()
                } else {
                    intArrayOf(0, 0, 0)  // 默认黑色
                }
            }
        }
    }

}