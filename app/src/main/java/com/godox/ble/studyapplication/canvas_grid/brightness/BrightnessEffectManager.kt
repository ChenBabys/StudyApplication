package com.godox.ble.studyapplication.canvas_grid.brightness

import android.graphics.Color
import android.os.Handler
import android.os.Looper
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.util.deepCopy
import com.godox.ble.studyapplication.canvas_grid.util.map2D
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 高级一些的亮度管理器
 */
class BrightnessEffectManager(private val gridViewImpl: CommonViewImpl) {
    private var originalColors: Array<Array<IntArray>>? = null

    // private val handler = Handler(Looper.getMainLooper())
    private var isActive = false

    // 亮度模式
    enum class BrightnessMode {
        MULTIPLICATIVE,  // 乘性亮度
        ADDITIVE,        // 加性亮度
        GAMMA,           // Gamma校正
        CONTRAST         // 对比度调整
    }

    // 当前设置
    private var currentMode = BrightnessMode.ADDITIVE
    private var currentValue = 1.0f
    // private var contrastBase = 0.5f
    // private var gamma = 2.2f

    // 是否包含背景色一起调节亮度
    private var includeBackGround = true

    /**
     * 应用亮度效果
     */
    @Deprecated("会导致颜色丢失")
    fun applyBrightness(
        colors: Array<Array<IntArray>>,
        value: Float,
        mode: BrightnessMode = BrightnessMode.ADDITIVE,
        includeBackGround: Boolean = true
    ) {
        this.includeBackGround = includeBackGround

        // 保存原始颜色，不然会丢失
        if (!isActive) {
            originalColors = colors.deepCopy()
        }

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
     * 安全的亮度应用方法
     */
    fun applyBrightnessSafely(
        colors: Array<Array<IntArray>>,
        value: Float,
        mode: BrightnessMode = BrightnessMode.ADDITIVE,
        includeBackGround: Boolean = true
    ) {
        this.includeBackGround = includeBackGround

        // 保存原始颜色，不然会丢失
        if (!isActive) {
            originalColors = colors.deepCopy()
        }

        currentMode = mode
        currentValue = value
        isActive = true

        // 根据模式应用安全范围的值，不然会导致颜色丢失无法复原
        val safeValue = when (mode) {
            BrightnessMode.MULTIPLICATIVE -> value.coerceIn(0.01f, 3.0f)
            BrightnessMode.ADDITIVE -> value.coerceIn(-1.0f, 1.0f)
            BrightnessMode.GAMMA -> value.coerceIn(0.1f, 5.0f)
            BrightnessMode.CONTRAST -> value.coerceIn(-1.0f, 1.0f)
        }

        val adjustedColors = when (mode) {
            BrightnessMode.MULTIPLICATIVE -> applyMultiplicativeBrightness(originalColors!!, safeValue)
            BrightnessMode.ADDITIVE -> applyAdditiveBrightness(originalColors!!, safeValue)
            BrightnessMode.GAMMA -> applyGammaCorrection(originalColors!!, safeValue)
            BrightnessMode.CONTRAST -> applyContrast(originalColors!!, safeValue)
        }

        gridViewImpl.setPixelColors(adjustedColors)
    }

    /**
     * 重置
     */
//    fun resetToOriginal() {
//        originalColors?.let {
//            gridViewImpl.setPixelColors(it)
//        }
//        isActive = false
//        currentValue = 1.0f
//    }

    /**
     * 乘性亮度调整
     */
    private fun applyMultiplicativeBrightness(
        colors: Array<Array<IntArray>>,
        brightness: Float
    ): Array<Array<IntArray>> {
        // 防止除零，设置最小亮度
        val safeBrightness = brightness.coerceAtLeast(0.01f)

        return if (includeBackGround) {
            colors.map2D { rgb ->
                IntArray(3) { i ->
                    (rgb[i] * safeBrightness).toInt().coerceIn(0, 255)
                }
            }
        } else {
            val backgroundColor = gridViewImpl.getGridBgColor()
            val bgR = Color.red(backgroundColor)
            val bgG = Color.green(backgroundColor)
            val bgB = Color.blue(backgroundColor)
            colors.map2D { rgb ->
                // 检查是否是背景色
                if (rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                    rgb.copyOf() // 背景色保持不变
                } else {
                    IntArray(3) { i ->
                        (rgb[i] * safeBrightness).toInt().coerceIn(0, 255)
                    }
                }
            }
        }
    }

    /**
     * 加性亮度调整
     */
    private fun applyAdditiveBrightness(
        colors: Array<Array<IntArray>>,
        brightness: Float // 建议范围: -1.0 到 1.0，0为原始亮度
    ): Array<Array<IntArray>> {
        val additiveValue = ((brightness - 1.0f) * 255).toInt() // 最小值是黑色，最大值原样
        // val additiveValue = (brightness * 255).toInt() // 最大值是白色，最小值则为原样

        return if (includeBackGround) {
            colors.map2D { rgb ->
                IntArray(3) { i ->
                    (rgb[i] + additiveValue).coerceIn(0, 255)
                }
            }
        } else {
            val backgroundColor = gridViewImpl.getGridBgColor()
            val bgR = Color.red(backgroundColor)
            val bgG = Color.green(backgroundColor)
            val bgB = Color.blue(backgroundColor)
            colors.map2D { rgb ->
                // 检查是否是背景色
                if (rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                    rgb.copyOf() // 背景色保持不变
                } else {
                    IntArray(3) { i ->
                        (rgb[i] + additiveValue).coerceIn(0, 255)
                    }
                }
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
        val safeGamma = gammaValue.coerceIn(0.1f, 5.0f)
        //val gamma = 1.0f / gammaValue

        val gamma = 1.0f / safeGamma

        return if (includeBackGround) {
            colors.map2D { rgb ->
                IntArray(3) { i ->
                    val normalized = rgb[i] / 255.0f
                    val corrected = normalized.pow(gamma)
                    (corrected * 255).toInt().coerceIn(0, 255)
                }
            }
        } else {
            val backgroundColor = gridViewImpl.getGridBgColor()
            val bgR = Color.red(backgroundColor)
            val bgG = Color.green(backgroundColor)
            val bgB = Color.blue(backgroundColor)
            colors.map2D { rgb ->
                // 检查是否是背景色
                if (rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                    rgb.copyOf() // 背景色保持不变
                } else {
                    IntArray(3) { i ->
                        val normalized = rgb[i] / 255.0f
                        val corrected = normalized.pow(gamma)
                        (corrected * 255).toInt().coerceIn(0, 255)
                    }
                }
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
        val safeContrast = contrast.coerceIn(-1.0f, 1.0f)
        val factor = if (safeContrast <= 0) {
            (1.0f + safeContrast)  // 降低对比度
        } else {
            1.0f / (1.0f - safeContrast)  // 提高对比度
        }

        // val factor = (259 * (contrast + 255)) / (255 * (259 - contrast))

        return if (includeBackGround) {
            colors.map2D { rgb ->
                IntArray(3) { i ->
                    val adjusted = factor * (rgb[i] - 128) + 128
                    adjusted.toInt().coerceIn(0, 255)
                }
            }
        } else {
            val backgroundColor = gridViewImpl.getGridBgColor()
            val bgR = Color.red(backgroundColor)
            val bgG = Color.green(backgroundColor)
            val bgB = Color.blue(backgroundColor)
            colors.map2D { rgb ->
                // 检查是否是背景色
                if (rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                    rgb.copyOf() // 背景色保持不变
                } else {
                    IntArray(3) { i ->
                        val adjusted = factor * (rgb[i] - 128) + 128
                        adjusted.toInt().coerceIn(0, 255)
                    }
                }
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