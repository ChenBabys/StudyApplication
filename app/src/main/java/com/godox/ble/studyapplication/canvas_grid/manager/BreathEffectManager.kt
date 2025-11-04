package com.godox.ble.studyapplication.canvas_grid.manager

import android.os.Handler
import android.os.Looper
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 呼吸效果的管理器
 */
class BreathEffectManager(private val gridViewImpl: CommonViewImpl) {
    private var originalColors: Array<Array<IntArray>>? = null
    private val handler = Handler(Looper.getMainLooper())

    var isActive = false
    var breathMode = BreathMode.UNIFIED

    enum class BreathMode {
        UNIFIED,    // 统一呼吸
        SEQUENTIAL, // 顺序呼吸
        RADIAL,     // 径向呼吸
        COLOR_CYCLE // 颜色循环呼吸
    }

    // 动画参数
    private var phase = 0f
    private val speed = 0.03f

    private val breathRunnable = object : Runnable {
        override fun run() {
            if (isActive) {
                updateBreathAnimation()
                handler.postDelayed(this, 16)
            }
        }
    }

    /**
     * 开始呼吸
     */
    fun startBreath(
        colors: Array<Array<IntArray>>,
        mode: BreathMode = BreathMode.UNIFIED
    ) {
        if (isActive) return
        originalColors = colors
        breathMode = mode
        isActive = true
        phase = 0f
        handler.post(breathRunnable)
    }

    /**
     * 停止呼吸
     */
    fun stopBreath() {
        isActive = false
        handler.removeCallbacks(breathRunnable)
        originalColors?.let {
            gridViewImpl.setPixelColors(it)
        }
    }

    /**
     * 更新呼吸的效果
     */
    private fun updateBreathAnimation() {
        val breathValue = (sin(phase) + 1) / 2 // 0到1之间变化

        val displayColors = when (breathMode) {
            BreathMode.UNIFIED -> createUnifiedBreath(breathValue)
            BreathMode.SEQUENTIAL -> createSequentialBreath(breathValue)
            BreathMode.RADIAL -> createRadialBreath(breathValue)
            BreathMode.COLOR_CYCLE -> createColorCycleBreath(breathValue)
        }

        gridViewImpl.setPixelColors(displayColors)
        phase += speed
        if (phase > 2 * PI) phase -= 2 * PI.toFloat()
    }

    private fun createUnifiedBreath(alpha: Float): Array<Array<IntArray>> {
        val breathColor = getBreathColor(alpha)
        return originalColors!!.map2D { originalColor ->
            blendColors(originalColor, breathColor, alpha)
        }
    }

    private fun createSequentialBreath(globalAlpha: Float): Array<Array<IntArray>> {
        return Array(gridViewImpl.getRow()) { x ->
            Array(gridViewImpl.getCols()) { y ->
                val delay = (x + y) * 0.1f
                val localAlpha = max(0f, sin(phase - delay) + 1) / 2
                val breathColor = getBreathColor(localAlpha)
                blendColors(originalColors!![x][y], breathColor, localAlpha)
            }
        }
    }

    private fun createRadialBreath(globalAlpha: Float): Array<Array<IntArray>> {
        val centerX = gridViewImpl.getRow() / 2f
        val centerY = gridViewImpl.getCols() / 2f
        return Array(gridViewImpl.getRow()) { x ->
            Array(gridViewImpl.getCols()) { y ->
                val distance = sqrt((x - centerX) * (x - centerX) + (y - centerY) * (y - centerY))
                val delay = distance * 0.3f
                val localAlpha = max(0f, sin(phase - delay) + 1) / 2
                val breathColor = getBreathColor(localAlpha)
                blendColors(originalColors!![x][y], breathColor, localAlpha)
            }
        }
    }

    private fun createColorCycleBreath(alpha: Float): Array<Array<IntArray>> {
        val hue = (phase * 180 / PI).toFloat() % 360
        val breathColor = hueToRgb(hue)
        return originalColors!!.map2D { originalColor ->
            blendColors(originalColor, breathColor, alpha * 0.5f) // 降低影响强度
        }
    }

    private fun getBreathColor(alpha: Float): IntArray {
        return intArrayOf(
            (255 * alpha).toInt(),
            (255 * alpha).toInt(),
            (255 * alpha).toInt()
        )
    }

    private fun blendColors(color1: IntArray, color2: IntArray, ratio: Float): IntArray {
        return IntArray(3) { i ->
            (color1[i] * (1 - ratio) + color2[i] * ratio).toInt().coerceIn(0, 255)
        }
    }

    private fun hueToRgb(hue: Float): IntArray {
        val h = hue / 60f
        val i = h.toInt()
        val f = h - i
        val p = 0
        val q = (255 * (1 - f)).toInt()
        val t = (255 * f).toInt()

        return when (i % 6) {
            0 -> intArrayOf(255, t, p)
            1 -> intArrayOf(q, 255, p)
            2 -> intArrayOf(p, 255, t)
            3 -> intArrayOf(p, q, 255)
            4 -> intArrayOf(t, p, 255)
            5 -> intArrayOf(255, p, q)
            else -> intArrayOf(255, 255, 255)
        }
    }


    /**
     * 扩展函数，用于2D数组映射
     */
    private inline fun Array<Array<IntArray>>.map2D(transform: (IntArray) -> IntArray): Array<Array<IntArray>> {
        return Array(this.size) { x ->
            Array(this[x].size) { y ->
                transform(this[x][y])
            }
        }
    }
}