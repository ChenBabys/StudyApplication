package com.godox.ble.studyapplication.canvas_grid.modeByOther

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import com.godox.ble.studyapplication.canvas_grid.util.isSameRgb


/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 直接基于一个View+Canvas的方式绘制格子画布，性能上要更优，因为减少了很多子View的绘制和构建
 */
class PixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr), CommonViewImpl {
    private val TAG = "PixelGridView"
    private var isTouchDrawEnable = false
    private var currentColor: Int = Color.BLACK
    private var isErasing: Boolean = false
    private var isDrawing: Boolean = false
    private var rows = 12
    private var cols = 12
    private var showBorder: Boolean = true

    private var currentGridBgColor = Color.WHITE
    // 像素数据存储，行*列给指定的大小数组，默认白色
    private var pixelColors = IntArray(rows * cols) { currentGridBgColor }

    // 绘制相关
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    private var cellSize = 0f
    private var pixelChangeListener: OnPixelChangeListener? = null

    init {
        // 启用触摸事件
        isClickable = true
        isFocusable = true

        // 初始化绘制工具
        paint.style = Paint.Style.FILL
    }

    // 测量一下，onLayout就不用了，这里改为最小单元View来绘制了
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        // 确保网格是正方形的
        val size = minOf(widthSize, heightSize)
        setMeasuredDimension(size, size)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // 计算每个格子的大小
        cellSize = minOf(w, h) / maxOf(rows, cols).toFloat()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 绘制所有像素格子
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                drawPixel(canvas, i, j, pixelColors[index])
            }
        }

        // 绘制网格线
        if (showBorder) {
            drawGridLines(canvas)
        }
    }

    private fun drawPixel(canvas: Canvas, row: Int, col: Int, color: Int) {
        val left = col * cellSize
        val top = row * cellSize
        val right = left + cellSize
        val bottom = top + cellSize

        // 绘制像素填充
        paint.color = color
        canvas.drawRect(left, top, right, bottom, paint)
    }

    private fun drawGridLines(canvas: Canvas) {
        // 绘制垂直线
        for (i in 0..cols) {
            val x = i * cellSize
            canvas.drawLine(x, 0f, x, height.toFloat(), borderPaint)
        }

        // 绘制水平线
        for (i in 0..rows) {
            val y = i * cellSize
            canvas.drawLine(0f, y, width.toFloat(), y, borderPaint)
        }
    }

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
                // 保存状态
                savePixelState()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun handleTouch(event: MotionEvent) {
        val x = event.x
        val y = event.y

        // 找出触摸的像素位置
        val col = (x / cellSize).toInt()
        val row = (y / cellSize).toInt()

        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            val newColor = if (isErasing) getGridBgColor() else currentColor

            // 只有颜色发生变化时才更新
            if (pixelColors[index] != newColor) {
                pixelColors[index] = newColor
                pixelChangeListener?.onPixelChanged(row, col, newColor)

                // 只重绘受影响的区域（优化性能）
                invalidatePixel(row, col)
            }
        }
    }

    /**
     * 只重绘单个像素区域（性能优化）
     */
    private fun invalidatePixel(row: Int, col: Int) {
        val left = (col * cellSize).toInt()
        val top = (row * cellSize).toInt()
        val right = left + cellSize.toInt() + 1 // +1 确保覆盖边界
        val bottom = top + cellSize.toInt() + 1

        // 专门为动画优化，与动画帧同步,避免在动画期间的重绘冲突,适合：动画、频繁更新
        postInvalidateOnAnimation(left, top, right, bottom)
    }

    /**
     * 设置行与列个数
     */
    override fun setRowAndCols(rows: Int, cols: Int) {
        if (this.rows == rows && this.cols == cols) {
            return
        }

        // 保存旧数据用于恢复
        val oldColors = getPixelColors()

        this.rows = rows
        this.cols = cols

        // 关键，重新创建数组，不然长度可能不一致
        pixelColors = IntArray(rows * cols) { getGridBgColor() }

        // 重新初始化像素数据
        val minRows = minOf(rows, oldColors.size)
        for (i in 0 until minRows) {
            val minCols = minOf(cols, oldColors[i].size)
            for (j in 0 until minCols) {
                val index = i * cols + j
                if (index < pixelColors.size) {
                    val colorArray = oldColors[i][j]
                    pixelColors[index] = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                }
            }
        }

        // 请求重新布局和绘制
        //requestLayout()
        invalidate()
    }

    override fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int) {
        if (this.rows == rows && this.cols == cols && this.currentGridBgColor == bgColor) {
            return
        }

        val oldColors = getPixelColors()
        val oldBgGridColor = getGridBgColor()
        this.rows = rows
        this.cols = cols
        this.currentGridBgColor = bgColor

        //  重要，要更新数组的固定大小
        pixelColors = IntArray(rows * cols) { getGridBgColor() }

        val minRows = minOf(rows, oldColors.size)
        for (i in 0 until minRows) {
            val minCols = minOf(cols, oldColors[i].size)
            for (j in 0 until minCols) {
                val index = i * cols + j
                if (index < pixelColors.size) {
                    val colorArray = oldColors[i][j]
                    val color = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                    // 过滤掉旧的背景色填充
                    if (!color.isSameRgb(oldBgGridColor)) {
                        pixelColors[index] = color
                    }
                }
            }
        }

        // 请求重新布局和绘制
        //requestLayout()
        invalidate()
    }

    override fun setGridBgColor(color: Int) {
        if (this.currentGridBgColor == color) {
            return
        }
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val index = row * cols + col
                if (index < pixelColors.size) {
                    val currentColor = pixelColors[index]
                    if (currentColor == currentGridBgColor) {
                        pixelColors[index] = color
                    }
                }
            }
        }
        // 让上面处理了旧的背景色替换了再赋值
        this.currentGridBgColor = color
        requestSelfInvalidate()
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

    fun getIsErasing(): Boolean {
        return isErasing
    }

    /**
     * 是否开启触摸修改功能
     */
    fun setTouchDrawEnable(isTouchDrawEnable: Boolean) {
        this.isTouchDrawEnable = isTouchDrawEnable
    }

    /**
     * 获取所有像素颜色
     */
    override fun getPixelColors(): Array<Array<IntArray>> {
        val colors = Array(rows) { i ->
            Array(cols) { j ->
                val index = i * cols + j
                val color = pixelColors[index]
                intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
            }
        }
        return colors
    }

    /**
     * 设置所有像素颜色
     */
    override fun setPixelColors(colors: Array<Array<IntArray>>) {
        for (i in 0 until minOf(rows, colors.size)) {
            for (j in 0 until minOf(cols, colors[i].size)) {
                val index = i * cols + j
                val colorArray = colors[i][j]
                if (colorArray.size == 3) {
                    pixelColors[index] = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                }
            }
        }
        invalidate() // 要更新
    }

    /**
     * 设置单个像素颜色
     */
    override fun setPixelColor(row: Int, col: Int, color: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            pixelColors[index] = color
            invalidatePixel(row, col)
        }
    }

    /**
     * 获取单个像素颜色
     */
    override fun getPixelColor(row: Int, col: Int): Int {
        return if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            pixelColors[index]
        } else {
            getGridBgColor()
        }
    }

    /**
     * 是否展示格子线条
     */
    fun showBorders(show: Boolean) {
        if (showBorder != show) {
            showBorder = show
            invalidate()
        }
    }

    /**
     * 设置网格线颜色
     */
    fun setBorderColor(color: Int) {
        borderPaint.color = color
        if (showBorder) {
            invalidate()
        }
    }

    /**
     * 设置网格线宽度
     */
    fun setBorderWidth(width: Float) {
        borderPaint.strokeWidth = width
        if (showBorder) {
            invalidate()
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
        return cellSize
    }

    /**
     * 获取单元格高度
     */
    override fun getCellHeight(): Float {
        return cellSize
    }

    /**
     * 清除像素格子
     */
    override fun clearPixelGrid() {
        // 清空前保存状态
        savePixelState()

        // 清空所有像素
        for (i in pixelColors.indices) {
            pixelColors[i] = getGridBgColor()
        }
        invalidate()  // 要更新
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

    override fun getGridBgColor(): Int {
        return currentGridBgColor
    }

    /**
     * 绘制自己
     * 使用 postInvalidateOnAnimation() 实现流畅重绘，解决拖拽过程中跟手问题
     */
    override fun requestSelfInvalidate() {
        postInvalidateOnAnimation()
    }

    /**
     * 监听事件回调
     */
    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        this.pixelChangeListener = listener
    }

}