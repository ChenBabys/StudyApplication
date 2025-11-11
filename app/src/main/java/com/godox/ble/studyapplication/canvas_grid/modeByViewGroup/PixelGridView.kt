package com.godox.ble.studyapplication.canvas_grid.modeByViewGroup

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener

/**
 * Author: ChenBabys
 * Date: 2025/10/20
 * Description: 绘制所有格子，并且管理touch事件,这种方式是viewGroup包裹着每个格子View,稍微有点消耗性能，若是只有50*50以下的格子需求，那么可以使用，更多则用另一个
 */
@Deprecated("放弃了的，设置为抽象，不再管理")
abstract class PixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), CommonViewImpl {

    private var isTouchDrawEnable = false
    private var currentColor: Int = Color.BLACK
    private var isErasing: Boolean = false
    private var isDrawing: Boolean = false
    private var rows = 12
    private var cols = 12
    private val pixelViews = mutableListOf<PixelView>()
    private var pixelChangeListener: OnPixelChangeListener? = null
    private var cellSize =0

    init {
        setupGrid()
        // 启用触摸事件
        isClickable = true
        isFocusable = true
    }

    fun getIsErasing(): Boolean {
        return isErasing
    }

    /**
     * 设置格子
     */
    private fun setupGrid() {
        removeAllViews()
        pixelViews.clear()

        for (i in 0 until rows * cols) {
            val pixel = PixelView(context)
            pixelViews.add(pixel)
            addView(pixel)
        }

        // 保存初始状态
        savePixelState()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        // 确保网格是正方形的
        val size = minOf(widthSize, heightSize)
        cellSize = size / maxOf(rows, cols)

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
        cellSize = minOf(width, height) / maxOf(rows, cols)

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

    // PixelView不设置isClickable = true，这里就不用刻意去拦截了，当然这里也可以绝对拦截，反正子格子也不需要touch处理
    // override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
    //     // 拦截触摸事件，由ViewGroup自己处理
    //     return true
    // }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isTouchDrawEnable) {
            return super.onTouchEvent(event)
        }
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
                pixel.setColor(getGridBgColor())
            } else {
                pixel.setColor(currentColor)
            }
            pixelChangeListener?.onPixelChanged(row, col, pixel.getColor())
        }
    }

    /**
     * 设置行与列个数
     */
    override fun setRowAndCols(rows: Int, cols: Int) {
        if (this.rows == rows && this.cols == cols) {
            return
        }
        this.rows = rows
        this.cols = cols
        setupGrid()
    }

    /**
     * 是否开启触摸修改功能
     */
    fun setTouchDrawEnable(isTouchDrawEnable: Boolean) {
        this.isTouchDrawEnable = isTouchDrawEnable
    }

    /**
     * 设置绘制的颜色
     */
    fun setDrawingColor(color: Int) {
        currentColor = color
        isErasing = false
    }

    /**
     * 是否正在擦除
     * 即是否进入擦除模式
     */
    fun setErasing(erasing: Boolean) {
        isErasing = erasing
    }

    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        this.pixelChangeListener = listener
    }

    override fun getPixelColors(): Array<Array<IntArray>> {
        val colors = Array(rows) { Array(cols) { IntArray(3) } }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                if (index < pixelViews.size) {
                    colors[i][j] = pixelViews[index].getColorArray()
                }
            }
        }
        return colors
    }

    override fun setPixelColors(colors: Array<Array<IntArray>>) {
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                if (i < colors.size && j < colors[i].size) {
                    val index = i * cols + j
                    if (index < pixelViews.size) {
                        pixelViews[index].setColorFromArray(colors[i][j])
                    }
                }
            }
        }
    }

    /**
     * 设置单个像素颜色
     */
    override fun setPixelColor(row: Int, col: Int, color: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            pixelViews[index].setColor(color)
        }
    }

    /**
     * 获取单个像素颜色
     */
    override fun getPixelColor(row: Int, col: Int): Int {
        return if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            pixelViews[index].getColor()
        } else {
            getGridBgColor()
        }
    }

    override fun getColFromX(x: Float): Int {
        if (cellSize <= 0f) return -1
        val col = (x / cellSize).toInt()
        return if (col in 0 until cols) col else -1
    }

    override fun getRowFromY(y: Float): Int {
        if (cellSize <= 0f) return -1
        val row = (y / cellSize).toInt()
        return if (row in 0 until rows) row else -1
    }

    /**
     * 获取单元格宽度
     */
    override fun getCellWidth(): Float {
        return cellSize.toFloat()
    }

    /**
     * 获取单元格高度
     */
    override fun getCellHeight(): Float {
        return cellSize.toFloat()
    }


    override fun getGridBgColor(): Int {
        return Color.WHITE
    }

    override fun setGridBgColor(color: Int) {

    }

    /**
     * 绘制自己
     * 使用 postInvalidateOnAnimation() 实现流畅重绘，解决拖拽过程中跟手问题
     */
    override fun requestSelfInvalidate(){
        postInvalidateOnAnimation()
    }

    override fun clearPixelGrid() {
        // 清空前保存状态
        savePixelState()
        for (pixel in pixelViews) {
            pixel.setColor(getGridBgColor())
        }
    }

    /**
     * 是否展示格子线条
     */
    fun showBorders(show: Boolean) {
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

    /**
     * 保存当前状态到撤销栈
     */
    override fun savePixelState() {
        pixelChangeListener?.onSavePixelState()
    }

    /**
     * 获取行数
     */
    override fun getRow(): Int {
        return rows
    }

    /**
     * 获取列数
     */
    override fun getCols(): Int {
        return cols
    }

}