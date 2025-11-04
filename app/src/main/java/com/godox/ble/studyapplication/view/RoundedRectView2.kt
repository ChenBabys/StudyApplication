package com.godox.ble.studyapplication.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

/**
 * 圆角的长方形，直接用Canvas的原生方法drawRoundRect，不用path实现，但他们的差别不大，主要path实现可以实现的可能性更多
 */
class RoundedRectView2 @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    // 绘制电池总的宽度和总高度，以背景图作为标准去衡量（px）
    private var batteryFullWidth = 120f
    private var batteryFullHeight = 45f

    // 定义圆角半径
    private val cornerRadius = 10f

    // 定义线条宽度
    private val strokeWidth = 3f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        paint.color = Color.BLACK // 设置线条颜色
        paint.style = Paint.Style.STROKE // 设置绘制模式为描边
        paint.strokeWidth = strokeWidth // 设置线条宽度
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 定义矩形的位置和大小
        // 注意：由于设置了描边宽度，我们需要从总宽度和高度中减去这个宽度的一半
        // 以确保线条不会超出View的边界,从而让边界更加清晰和圆滑
        val rectWidth = batteryFullWidth - strokeWidth
        val rectHeight = batteryFullHeight - strokeWidth
        val strokeWidthCenter = strokeWidth / 2//边线的宽度中心

        // 创建RectF对象，它表示要绘制的矩形的边界
        val rectF = RectF(
            strokeWidthCenter,
            strokeWidthCenter,
            rectWidth + strokeWidthCenter,
            rectHeight + strokeWidthCenter
        )

        // 绘制圆角矩形
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, paint)
    }

    /**
     * 测量好这个图标的正确大小
     */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        //设置他俩的绘制大小为固定的外框大小即可，避免过多的占位(过多占位也会让它自己本身的xml的warp失效)，隐藏其他父布局
        setMeasuredDimension(batteryFullWidth.toInt(), batteryFullHeight.toInt())
    }
}