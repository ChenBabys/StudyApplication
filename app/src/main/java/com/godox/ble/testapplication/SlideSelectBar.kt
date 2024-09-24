package com.godox.ble.testapplication

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.text.TextPaint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat

/**
 * 字母滑条
 * 暂时先不提供自定义颜色和文本大小吧，后续可以加
 */
class SlideSelectBar
    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0,
    ) : View(context, attrs, defStyleAttr) {
        private var characters = mutableListOf<String>()

        // 默认宽度
        private val defaultWidth = dip2px(context, 30f)

        // 每一个字母占的高度
        private val defaultItemHeight = dip2px(context, 20f)
        private var itemHeight = defaultItemHeight
        private var onIndexChangedListener: OnIndexChangedListener? = null
        private var currentIndex = -1

        private val textPaintNormal =
            TextPaint().apply {
                isAntiAlias = true
                textSize = sp2px(14f).toFloat()
                color = Color.parseColor("#888B8E")
            }

        private val textPaintSelect =
            TextPaint().apply {
                isAntiAlias = true
                textSize = sp2px(14f).toFloat()
                color = Color.WHITE
            }

        private val fontMetrics = textPaintNormal.fontMetrics

        // 计算文字高度
        private val fontHeight = fontMetrics.bottom - fontMetrics.top

        fun setData(characterList: List<String>) {
            this.characters.clear()
            this.characters.addAll(characterList)
            requestLayout()
            invalidate()
        }

        /**
         * 测量的时候setMeasuredDimension一波，避免高度不正常
         */
        override fun onMeasure(
            widthMeasureSpec: Int,
            heightMeasureSpec: Int,
        ) {
            val widthMode = MeasureSpec.getMode(widthMeasureSpec)
            val widthSize = MeasureSpec.getSize(widthMeasureSpec)
            val heightMode = MeasureSpec.getMode(heightMeasureSpec)
            val heightSize = MeasureSpec.getSize(heightMeasureSpec)
            val w =
                if (widthMode == MeasureSpec.AT_MOST) {
                    defaultWidth + paddingStart + paddingEnd
                } else {
                    widthSize
                }
            val h =
                if (heightMode == MeasureSpec.AT_MOST) {
                    itemHeight = defaultItemHeight
                    defaultItemHeight * characters.size + paddingTop + paddingBottom
                } else {
                    itemHeight = (heightSize - paddingTop - paddingEnd) / characters.size
                    heightSize
                }
            setMeasuredDimension(w, h)
        }

        /**
         * 绘制文本进去，梯度形式,因为要选中时文本变色，所以得在滑动时都重新绘制，如果不需要滑动时变色，可以不每次滑动都重绘制
         */
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            characters.forEachIndexed { index, s ->
                val x = (width - textPaintNormal.measureText(s)) / 2 // 文本大小一样的，用一个测量即可
                val y = itemHeight * (index + 1) + paddingTop
                // 计算文字baseline
                val textBaseY = y - (itemHeight - fontHeight) / 2 - fontMetrics.bottom
                if (index == currentIndex) {
                    canvas.drawText(s, x, textBaseY, textPaintSelect)
                } else {
                    canvas.drawText(s, x, textBaseY, textPaintNormal)
                }
            }
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(event: MotionEvent?): Boolean {
            if (event == null) return true
            val dy = (event.y - paddingTop)
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    if (dy < 0) return true
                    val index = (dy / itemHeight).toInt()
                    if (index >= 0 && index < characters.size) {
                        if (currentIndex != index) {
                            currentIndex = index
                            onIndexChangedListener?.onIndexChanged(characters[index])
                            invalidate() // 重绘制，如果不需要滑动时变色，可以去掉
                        }
                    }
                }

                MotionEvent.ACTION_UP -> {
                    currentIndex = -1
                    onIndexChangedListener?.onUp()
                    invalidate() // 重绘制，如果不需要滑动完毕时变回原来的颜色，可以去掉
                }
            }

            return true
        }

        fun setOnIndexChangedListener(onIndexChangedListener: OnIndexChangedListener) {
            this.onIndexChangedListener = onIndexChangedListener
        }

        interface OnIndexChangedListener {
            fun onUp() {} // 设置为非必须实现

            fun onIndexChanged(name: String)
        }

        private fun dip2px(
            context: Context,
            dipValue: Float,
        ): Int {
            val fontScale = context.resources.displayMetrics.density
            return (dipValue * fontScale + 0.5f).toInt()
        }

        private fun sp2px(spValue: Float): Int {
            val fontScale = Resources.getSystem().displayMetrics.scaledDensity
            return (spValue * fontScale + 0.5f).toInt()
        }
    }
