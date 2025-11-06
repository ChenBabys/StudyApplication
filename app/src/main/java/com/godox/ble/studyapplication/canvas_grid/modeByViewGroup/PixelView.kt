package com.godox.ble.studyapplication.canvas_grid.modeByViewGroup

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/**
 * Author: ChenBabys
 * Date: 2025/10/20
 * Description: 单个格子
 */
@Deprecated("")
class PixelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var pixelColor: Int = Color.WHITE
    private var showBorder: Boolean = true

    // 不用设置isClickable = true，设置了话，PixelGridView就得格外去拦截事件了
    init {
        // 设置可点击以获得触摸反馈
        // isClickable = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // 绘制像素格子
        paint.color = pixelColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        
        // 绘制边框
        if (showBorder) {
            paint.color = Color.LTGRAY
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            paint.style = Paint.Style.FILL
        }
    }

    fun setColor(color: Int) {
        pixelColor = color
        invalidate()
    }

    fun getColor(): Int {
        return pixelColor
    }

    fun getColorArray(): IntArray {
        return intArrayOf(
            Color.red(pixelColor),
            Color.green(pixelColor),
            Color.blue(pixelColor)
        )
    }

    fun setColorFromArray(rgb: IntArray) {
        if (rgb.size == 3) {
            pixelColor = Color.rgb(rgb[0], rgb[1], rgb[2])
            invalidate()
        }
    }

    fun setShowBorder(show: Boolean) {
        showBorder = show
        invalidate()
    }
}