package com.godox.ble.studyapplication.canvas_grid.brightness

import android.os.Handler
import android.os.Looper
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 高级一些的亮度管理器
 */
class BrightnessEffectManager(private val gridViewImpl: CommonViewImpl) {

    private var originalColors: Array<Array<IntArray>>? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isActive = false

    // 亮度模式
    enum class BrightnessMode {
        MULTIPLICATIVE,  // 乘性亮度
        ADDITIVE,        // 加性亮度
        GAMMA,           // Gamma校正
        CONTRAST         // 对比度调整
    }

    // 当前设置
    private var currentMode = BrightnessMode.MULTIPLICATIVE
    private var currentValue = 1.0f
    private var contrastBase = 0.5f
    private var gamma = 2.2f

    /**
     * 应用亮度效果
     */
    fun applyBrightness(
        colors: Array<Array<IntArray>>,
        value: Float,
        mode: BrightnessMode = BrightnessMode.MULTIPLICATIVE
    ) {
        originalColors = colors
        currentMode = mode
        currentValue = value
        isActive = true

        val adjustedColors = when (mode) {
            BrightnessMode.MULTIPLICATIVE -> applyMultiplicativeBrightness(colors, value)
            BrightnessMode.ADDITIVE -> applyAdditiveBrightness(colors, value)
            BrightnessMode.GAMMA -> applyGammaCorrection(colors, value)
            BrightnessMode.CONTRAST -> applyContrast(colors, value)
        }

        gridViewImpl.setPixelColors(adjustedColors)
    }

    /**
     * 乘性亮度调整
     */
    private fun applyMultiplicativeBrightness(
        colors: Array<Array<IntArray>>,
        brightness: Float
    ): Array<Array<IntArray>> {
        return colors.map2D { rgb ->
            IntArray(3) { i ->
                (rgb[i] * brightness).toInt().coerceIn(0, 255)
            }
        }
    }

    /**
     * 加性亮度调整
     */
    private fun applyAdditiveBrightness(
        colors: Array<Array<IntArray>>,
        brightness: Float
    ): Array<Array<IntArray>> {
        val additiveValue = ((brightness - 1.0f) * 255).toInt()
        return colors.map2D { rgb ->
            IntArray(3) { i ->
                (rgb[i] + additiveValue).coerceIn(0, 255)
            }
        }
    }

    /**
     * Gamma校正
     */
    private fun applyGammaCorrection(
        colors: Array<Array<IntArray>>,
        gammaValue: Float
    ): Array<Array<IntArray>> {
        val gamma = 1.0f / gammaValue
        return colors.map2D { rgb ->
            IntArray(3) { i ->
                val normalized = rgb[i] / 255.0f
                val corrected = normalized.pow(gamma)
                (corrected * 255).toInt().coerceIn(0, 255)
            }
        }
    }

    /**
     * 对比度调整
     */
    private fun applyContrast(
        colors: Array<Array<IntArray>>,
        contrast: Float
    ): Array<Array<IntArray>> {
        val factor = (259 * (contrast + 255)) / (255 * (259 - contrast))
        return colors.map2D { rgb ->
            IntArray(3) { i ->
                val adjusted = factor * (rgb[i] - 128) + 128
                adjusted.toInt().coerceIn(0, 255)
            }
        }
    }

    /**
     * 创建亮度渐变效果
     */
    fun createBrightnessGradient(
        colors: Array<Array<IntArray>>,
        startBrightness: Float,
        endBrightness: Float,
        direction: GradientDirection = GradientDirection.LEFT_TO_RIGHT
    ): Array<Array<IntArray>> {
        return Array(colors.size) { x ->
            Array(colors[x].size) { y ->
                val progress = when (direction) {
                    GradientDirection.LEFT_TO_RIGHT -> x / (colors.size - 1).toFloat()
                    GradientDirection.TOP_TO_BOTTOM -> y / (colors[x].size - 1).toFloat()
                    GradientDirection.DIAGONAL -> (x + y) / (colors.size + colors[x].size - 2).toFloat()
                    GradientDirection.RADIAL -> {
                        val centerX = colors.size / 2f
                        val centerY = colors[x].size / 2f
                        val distance = sqrt((x - centerX).pow(2) + (y - centerY).pow(2))
                        val maxDistance = sqrt(centerX.pow(2) + centerY.pow(2))
                        distance / maxDistance
                    }
                }

                val brightness = startBrightness + (endBrightness - startBrightness) * progress
                val original = colors[x][y]
                IntArray(3) { i ->
                    (original[i] * brightness).toInt().coerceIn(0, 255)
                }
            }
        }
    }

    enum class GradientDirection {
        LEFT_TO_RIGHT, TOP_TO_BOTTOM, DIAGONAL, RADIAL
    }

    // 扩展函数
    private inline fun Array<Array<IntArray>>.map2D(transform: (IntArray) -> IntArray): Array<Array<IntArray>> {
        return Array(this.size) { x ->
            Array(this[x].size) { y ->
                transform(this[x][y])
            }
        }
    }

    /**
     * 获取当前设置
     */
    fun getCurrentSettings(): BrightnessSettings {
        return BrightnessSettings(currentMode, currentValue, isActive)
    }

    data class BrightnessSettings(
        val mode: BrightnessMode,
        val value: Float,
        val isActive: Boolean
    )
}