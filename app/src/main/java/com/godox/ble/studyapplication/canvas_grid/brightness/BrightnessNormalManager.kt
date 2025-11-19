package com.godox.ble.studyapplication.canvas_grid.brightness

import android.os.Handler
import android.os.Looper
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 普通的亮度管理器
 */
@Deprecated("不好用")
class BrightnessNormalManager(private val gridViewImpl: CommonViewImpl) {

    // 亮度相关属性
    private var currentBrightness = 1.0f
    private var originalColors: Array<Array<IntArray>>? = null
    private var isBrightnessActive = false

    // 动画相关
    private val handler = Handler(Looper.getMainLooper())
    private var isAnimating = false

    /**
     * 设置静态亮度
     */
    fun setBrightness(colors: Array<Array<IntArray>>, brightness: Float) {
        originalColors = colors
        currentBrightness = brightness.coerceIn(0f, 2f)

        val adjustedColors = adjustBrightness(colors, currentBrightness)
        gridViewImpl.setPixelColors(adjustedColors)
        isBrightnessActive = true
    }

    /**
     * 重置亮度
     */
    fun resetBrightness() {
        originalColors?.let {
            gridViewImpl.setPixelColors(it)
        }
        isBrightnessActive = false
        currentBrightness = 1.0f
    }

    /**
     * 亮度渐变动画
     */
    fun animateBrightness(
        colors: Array<Array<IntArray>>,
        targetBrightness: Float,
        duration: Long = 1000L
    ) {
        if (isAnimating) return

        originalColors = colors
        val startBrightness = currentBrightness
        val endBrightness = targetBrightness.coerceIn(0f, 2f)
        val startTime = System.currentTimeMillis()

        isAnimating = true

        val animationRunnable = object : Runnable {
            override fun run() {
                if (!isAnimating) return

                val currentTime = System.currentTimeMillis()
                val elapsed = currentTime - startTime
                val progress = (elapsed.toFloat() / duration).coerceIn(0f, 1f)

                // 使用缓动函数让动画更自然
                val easedProgress = easeInOutCubic(progress)
                currentBrightness = startBrightness + (endBrightness - startBrightness) * easedProgress

                val adjustedColors = adjustBrightness(colors, currentBrightness)
                gridViewImpl.setPixelColors(adjustedColors)

                if (progress < 1f) {
                    handler.postDelayed(this, 16)
                } else {
                    isAnimating = false
                }
            }
        }

        handler.post(animationRunnable)
    }

    /**
     * 亮度呼吸效果
     */
    fun startBreathingBrightness(
        colors: Array<Array<IntArray>>,
        minBrightness: Float = 0.3f,
        maxBrightness: Float = 1.5f,
        speed: Float = 0.03f
    ) {
        if (isAnimating) return

        originalColors = colors
        isAnimating = true
        var phase = 0f

        val breathingRunnable = object : Runnable {
            override fun run() {
                if (!isAnimating) return

                // 使用正弦函数创建呼吸效果
                val brightness = minBrightness + (maxBrightness - minBrightness) *
                                ((sin(phase) + 1) / 2)

                currentBrightness = brightness
                val adjustedColors = adjustBrightness(colors, brightness)
                gridViewImpl.setPixelColors(adjustedColors)

                phase += speed
                if (phase > 2 * PI) phase -= 2 * PI.toFloat()

                handler.postDelayed(this, 16)
            }
        }

        handler.post(breathingRunnable)
    }

    /**
     * 停止所有亮度效果
     */
    fun stopBrightnessEffects() {
        isAnimating = false
        handler.removeCallbacksAndMessages(null)
    }

    /**
     * 获取当前亮度值
     */
    fun getCurrentBrightness(): Float = currentBrightness

    /**
     * 检查是否正在应用亮度效果
     */
    fun isBrightnessApplied(): Boolean = isBrightnessActive || isAnimating

    private fun adjustBrightness(colors: Array<Array<IntArray>>, brightness: Float): Array<Array<IntArray>> {
        return Array(colors.size) { x ->
            Array(colors[x].size) { y ->
                val original = colors[x][y]
                IntArray(3) { i ->
                    (original[i] * brightness).toInt().coerceIn(0, 255)
                }
            }
        }
    }

    private fun easeInOutCubic(x: Float): Float {
        return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
    }
}