package com.godox.ble.studyapplication.canvas_grid.brightness

import android.graphics.Color
import com.godox.ble.studyapplication.canvas_grid.impl.CommonConfigImpl
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.util.deepCopy
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 高级一些的亮度管理器
 */
class BrightnessEffectManager(private val gridViewImpl: CommonConfigImpl) {
    private var originalColors: Array<IntArray>? = null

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
     * 安全的亮度应用方法
     */
    fun applyBrightnessSafely(
        colors: Array<IntArray>,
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
     * 乘性亮度调整（新格式）
     */
    private fun applyMultiplicativeBrightness(
        colors: Array<IntArray>,
        brightness: Float
    ): Array<IntArray> {
        val safeBrightness = brightness.coerceAtLeast(0.01f)
        val backgroundColor = gridViewImpl.getGridBgColor()
        val bgR = Color.red(backgroundColor)
        val bgG = Color.green(backgroundColor)
        val bgB = Color.blue(backgroundColor)

        return Array(colors.size) { index ->
            val rgb = colors[index]

            if (!includeBackGround && rgb.size >= 3 &&
                rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                rgb.copyOf() // 背景色保持不变
            } else {
                IntArray(if (rgb.size >= 3) 3 else rgb.size) { i ->
                    if (i < rgb.size) {
                        (rgb[i] * safeBrightness).toInt().coerceIn(0, 255)
                    } else {
                        0
                    }
                }
            }
        }
    }
    /**
     * 加性亮度调整（新格式）
     */
    private fun applyAdditiveBrightness(
        colors: Array<IntArray>,
        brightness: Float // 建议范围: -1.0 到 1.0，0为原始亮度
    ): Array<IntArray> {
        // 将 -1.0~1.0 转换为 -255~255
        val additiveValue = ((brightness - 1.0f) * 255).toInt()
        val backgroundColor = gridViewImpl.getGridBgColor()
        val bgR = Color.red(backgroundColor)
        val bgG = Color.green(backgroundColor)
        val bgB = Color.blue(backgroundColor)

        return Array(colors.size) { index ->
            val rgb = colors[index]

            if (!includeBackGround && rgb.size >= 3 &&
                rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                rgb.copyOf() // 背景色保持不变
            } else {
                IntArray(if (rgb.size >= 3) 3 else rgb.size) { i ->
                    if (i < rgb.size) {
                        (rgb[i] + additiveValue).coerceIn(0, 255)
                    } else {
                        0
                    }
                }
            }
        }
    }

    /**
     * Gamma校正（新格式）
     */
    private fun applyGammaCorrection(
        colors: Array<IntArray>,
        gammaValue: Float
    ): Array<IntArray> {
        val safeGamma = gammaValue.coerceIn(0.1f, 5.0f)
        val gamma = 1.0f / safeGamma
        val backgroundColor = gridViewImpl.getGridBgColor()
        val bgR = Color.red(backgroundColor)
        val bgG = Color.green(backgroundColor)
        val bgB = Color.blue(backgroundColor)

        return Array(colors.size) { index ->
            val rgb = colors[index]

            if (!includeBackGround && rgb.size >= 3 &&
                rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                rgb.copyOf() // 背景色保持不变
            } else {
                IntArray(if (rgb.size >= 3) 3 else rgb.size) { i ->
                    if (i < rgb.size) {
                        val normalized = rgb[i] / 255.0f
                        val corrected = normalized.pow(gamma)
                        (corrected * 255).toInt().coerceIn(0, 255)
                    } else {
                        0
                    }
                }
            }
        }
    }

    /**
     * 对比度调整（新格式）
     */
    private fun applyContrast(
        colors: Array<IntArray>,
        contrast: Float
    ): Array<IntArray> {
        val safeContrast = contrast.coerceIn(-1.0f, 1.0f)
        val factor = if (safeContrast <= 0) {
            (1.0f + safeContrast)  // 降低对比度
        } else {
            1.0f / (1.0f - safeContrast)  // 提高对比度
        }

        val backgroundColor = gridViewImpl.getGridBgColor()
        val bgR = Color.red(backgroundColor)
        val bgG = Color.green(backgroundColor)
        val bgB = Color.blue(backgroundColor)

        return Array(colors.size) { index ->
            val rgb = colors[index]

            if (!includeBackGround && rgb.size >= 3 &&
                rgb[0] == bgR && rgb[1] == bgG && rgb[2] == bgB) {
                rgb.copyOf() // 背景色保持不变
            } else {
                IntArray(if (rgb.size >= 3) 3 else rgb.size) { i ->
                    if (i < rgb.size) {
                        val adjusted = factor * (rgb[i] - 128) + 128
                        adjusted.toInt().coerceIn(0, 255)
                    } else {
                        0
                    }
                }
            }
        }
    }

    /**
     * 创建亮度渐变效果（新格式）
     */
    fun createBrightnessGradient(
        colors: Array<IntArray>,
        startBrightness: Float,
        endBrightness: Float,
        direction: GradientDirection = GradientDirection.LEFT_TO_RIGHT
    ): Array<IntArray> {
        val rows = gridViewImpl.getRow()
        val cols = gridViewImpl.getCols()

        return Array(colors.size) { index ->
            val x = index / cols  // 行
            val y = index % cols  // 列

            val progress = when (direction) {
                GradientDirection.LEFT_TO_RIGHT -> x / (rows - 1).toFloat()
                GradientDirection.TOP_TO_BOTTOM -> y / (cols - 1).toFloat()
                GradientDirection.DIAGONAL -> (x + y) / (rows + cols - 2).toFloat()
                GradientDirection.RADIAL -> {
                    val centerX = rows / 2f
                    val centerY = cols / 2f
                    val distance = sqrt((x - centerX).pow(2) + (y - centerY).pow(2))
                    val maxDistance = sqrt(centerX.pow(2) + centerY.pow(2))
                    distance / maxDistance
                }
            }

            val brightness = startBrightness + (endBrightness - startBrightness) * progress
            val original = colors[index]

            IntArray(if (original.size >= 3) 3 else original.size) { i ->
                if (i < original.size) {
                    (original[i] * brightness).toInt().coerceIn(0, 255)
                } else {
                    0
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