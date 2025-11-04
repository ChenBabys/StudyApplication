package com.godox.ble.studyapplication.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.SweepGradient
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * 圆形反向取色盘
 */
class ColorWheelView1 @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = intArrayOf(
        Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED
    )
    private val shader: Shader
    private var centerRadius = 0f
    private var selectedColor = Color.WHITE

    init {
        shader = SweepGradient(0f, 0f, colors, null)
        centerPaint.color = selectedColor
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        centerRadius = (w.coerceAtMost(h) / 2 * 0.8f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val r = centerRadius

        canvas.translate(width / 2f, height / 2f)

        paint.shader = shader
        canvas.drawCircle(0f, 0f, r, paint)

        centerPaint.color = selectedColor
        canvas.drawCircle(0f, 0f, r * 0.1f, centerPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val x = event.x - width / 2f
                val y = event.y - height / 2f
                val distance = Math.sqrt((x * x + y * y).toDouble()).toFloat()

                if (distance <= centerRadius) {
                    val angle = (Math.atan2(y.toDouble(), x.toDouble()) + Math.PI) * 180 / Math.PI
                    selectedColor = interpolateColor(colors, (angle / 360).toFloat())
                    centerPaint.color = selectedColor
                    invalidate()
                }
            }
        }
        return true
    }

    private fun interpolateColor(colors: IntArray, position: Float): Int {
        val p = position * (colors.size - 1)
        val i = p.toInt()
        val t = p - i
        val c0 = colors[i]
        val c1 = colors[(i + 1) % colors.size]
        return blendColors(c1, c0, t)
    }

    private fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val inverseRatio = 1 - ratio
        val a = Color.alpha(c1) * inverseRatio + Color.alpha(c2) * ratio
        val r = Color.red(c1) * inverseRatio + Color.red(c2) * ratio
        val g = Color.green(c1) * inverseRatio + Color.green(c2) * ratio
        val b = Color.blue(c1) * inverseRatio + Color.blue(c2) * ratio
        return Color.argb(a.toInt(), r.toInt(), g.toInt(), b.toInt())
    }

    fun getSelectedColor(): Int {
        return selectedColor
    }
}