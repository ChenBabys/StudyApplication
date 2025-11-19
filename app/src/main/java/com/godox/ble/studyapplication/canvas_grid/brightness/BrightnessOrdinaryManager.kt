package com.godox.ble.studyapplication.canvas_grid.brightness

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 非常基础的的亮度管理器
 */
@Deprecated("不好用")
class BrightnessOrdinaryManager {

    /**
     * 调整颜色数组的亮度
     * @param colors 原始颜色数组
     * @param brightness 亮度值：0.0(全黑) ~ 1.0(原始) ~ 2.0(最亮)
     */
    fun adjustBrightness(
        colors: Array<Array<IntArray>>,
        brightness: Float
    ): Array<Array<IntArray>> {
        return Array(colors.size) { x ->
            Array(colors[x].size) { y ->
                val original = colors[x][y]
                val adjusted = IntArray(3)

                for (i in 0 until 3) {
                    adjusted[i] = (original[i] * brightness).toInt().coerceIn(0, 255)
                }

                adjusted
            }
        }
    }

    /**
     * 使用HSL调整亮度（更自然的效果）
     */
    fun adjustBrightnessHSL(
        colors: Array<Array<IntArray>>,
        brightness: Float // 0.0 ~ 1.0
    ): Array<Array<IntArray>> {
        return Array(colors.size) { x ->
            Array(colors[x].size) { y ->
                val rgb = colors[x][y]
                // 转换为HSL，调整亮度，再转回RGB
                val hsl = rgbToHsl(rgb[0], rgb[1], rgb[2])
                val adjustedHsl = floatArrayOf(hsl[0], hsl[1], hsl[2] * brightness)
                hslToRgb(adjustedHsl)
            }
        }
    }

    private fun rgbToHsl(r: Int, g: Int, b: Int): FloatArray {
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f

        val max = maxOf(rf, gf, bf)
        val min = minOf(rf, gf, bf)
        var h: Float
        var s: Float
        val l = (max + min) / 2f

        if (max == min) {
            h = 0f
            s = 0f
        } else {
            val d = max - min
            s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)

            h = when (max) {
                rf -> (gf - bf) / d + (if (gf < bf) 6f else 0f)
                gf -> (bf - rf) / d + 2f
                else -> (rf - gf) / d + 4f
            }
            h /= 6f
        }

        return floatArrayOf(h, s, l)
    }

    private fun hslToRgb(hsl: FloatArray): IntArray {
        val h = hsl[0]
        val s = hsl[1]
        val l = hsl[2]

        val r: Float
        val g: Float
        val b: Float

        if (s == 0f) {
            r = l
            g = l
            b = l
        } else {
            val q = if (l < 0.5f) l * (1 + s) else l + s - l * s
            val p = 2 * l - q

            r = hueToRgb(p, q, h + 1f / 3f)
            g = hueToRgb(p, q, h)
            b = hueToRgb(p, q, h - 1f / 3f)
        }

        return intArrayOf(
            (r * 255).toInt().coerceIn(0, 255),
            (g * 255).toInt().coerceIn(0, 255),
            (b * 255).toInt().coerceIn(0, 255)
        )
    }

    private fun hueToRgb(p: Float, q: Float, t: Float): Float {
        var t = t
        if (t < 0f) t += 1f
        if (t > 1f) t -= 1f
        if (t < 1f / 6f) return p + (q - p) * 6f * t
        if (t < 1f / 2f) return q
        if (t < 2f / 3f) return p + (q - p) * (2f / 3f - t) * 6f
        return p
    }
}