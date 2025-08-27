// PixelGridView.kt
package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup

/**
 * 绘制所有格子，并且管理touch事件
 */
class PixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    interface OnPixelChangeListener {
        fun onPixelChanged(row: Int, col: Int, color: Int)
    }

    private var pixelChangeListener: OnPixelChangeListener? = null
    private var currentColor: Int = Color.BLACK
    private var isErasing: Boolean = false
    private var isDrawing: Boolean = false

    private val rows = 12
    private val cols = 12
    private val pixelViews = mutableListOf<PixelView>()

    init {
        setupGrid()
        // 启用触摸事件
        isClickable = true
        isFocusable = true
    }

    fun getIsErasing(): Boolean {
        return isErasing
    }

    private fun setupGrid() {
        removeAllViews()
        pixelViews.clear()

        for (i in 0 until rows * cols) {
            val pixel = PixelView(context)
            pixelViews.add(pixel)
            addView(pixel)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        // 确保网格是正方形的
        val size = minOf(widthSize, heightSize)
        val cellSize = size / maxOf(rows, cols)

        // 测量所有子视图
        for (child in getChildren()) {
            val childWidthSpec = MeasureSpec.makeMeasureSpec(cellSize, MeasureSpec.EXACTLY)
            val childHeightSpec = MeasureSpec.makeMeasureSpec(cellSize, MeasureSpec.EXACTLY)
            child.measure(childWidthSpec, childHeightSpec)
        }

        setMeasuredDimension(size, size)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val width = r - l
        val height = b - t
        val cellSize = minOf(width, height) / maxOf(rows, cols)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                val child = getChildAt(index)

                val left = j * cellSize
                val top = i * cellSize
                val right = left + cellSize
                val bottom = top + cellSize
                child.layout(left, top, right, bottom)
            }
        }
    }

    // PixelView不设置isClickable = true，这里就不用刻意去拦截了
    // override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
    //     // 拦截触摸事件，由ViewGroup自己处理
    //     return true
    // }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                isDrawing = true
                handleTouch(event)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (isDrawing) {
                    handleTouch(event)
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isDrawing = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun handleTouch(event: MotionEvent) {
        val x = event.x
        val y = event.y

        // 找出触摸的像素位置
        val cellSize = minOf(width, height) / maxOf(rows, cols)
        val col = (x / cellSize).toInt()
        val row = (y / cellSize).toInt()

        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            val pixel = pixelViews[index]

            if (isErasing) {
                pixel.setColor(Color.WHITE)
            } else {
                pixel.setColor(currentColor)
            }

            pixelChangeListener?.onPixelChanged(row, col, pixel.getColor())
        }
    }

    fun setDrawingColor(color: Int) {
        currentColor = color
        isErasing = false
    }

    fun setErasing(erasing: Boolean) {
        isErasing = erasing
    }

    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        this.pixelChangeListener = listener
    }

    fun getPixelColors(): Array<Array<IntArray>> {
        val colors = Array(rows) { Array(cols) { IntArray(3) } }

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                colors[i][j] = pixelViews[index].getColorArray()
            }
        }

        return colors
    }

    fun setPixelColors(colors: Array<Array<IntArray>>) {
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                if (i < colors.size && j < colors[i].size) {
                    val index = i * cols + j
                    pixelViews[index].setColorFromArray(colors[i][j])
                }
            }
        }
    }

    fun clearGrid() {
        for (pixel in pixelViews) {
            pixel.setColor(Color.WHITE)
        }
    }

    fun toggleBorders(show: Boolean) {
        for (pixel in pixelViews) {
            pixel.setShowBorder(show)
        }
    }

    private fun getChildren(): List<View> {
        val children = mutableListOf<View>()
        for (i in 0 until childCount) {
            children.add(getChildAt(i))
        }
        return children
    }
}