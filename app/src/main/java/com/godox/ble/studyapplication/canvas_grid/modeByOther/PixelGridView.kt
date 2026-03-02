package com.godox.ble.studyapplication.canvas_grid.modeByOther

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.DisabledViewImpl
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
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr), CommonViewImpl, DisabledViewImpl {
    private val TAG = "PixelGridView"
    private var isTouchDrawEnable = false
    private var isNotApplyIfPixelBlackColor = false
    private var currentColor: Int = Color.BLACK
    private var isErasing: Boolean = false
    private var isDrawing: Boolean = false
    private var rows = 12
    private var cols = 12
    private var showBorder: Boolean = true

    private var currentGridBgColor = Color.WHITE

    // 不可用格子的相关变量，使用Set存储不可用格子的索引
    private var disabledCellIndices = mutableSetOf<Int>()
    private var disabledCellColor: Int = Color.TRANSPARENT

    // 像素数据存储，行*列给指定的大小数组，默认白色
    private var pixelColors = IntArray(rows * cols) { currentGridBgColor }

    // 绘制相关
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#312F2F")
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }
    private var cellSize = 0f
    private var pixelChangeListener: OnPixelChangeListener? = null

    init {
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

    /**
     * 绘制所有像素格子
     */
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val index = row * cols + col
                val color = if (index in disabledCellIndices) {
                    disabledCellColor
                } else {
                    pixelColors[index]
                }
                drawPixel(canvas, row, col, color)
            }
        }

        // 绘制网格线
        if (showBorder) {
            drawGridLines(canvas)
        }
    }

    /**
     * 绘制像素不避任何格子
     */
    private fun drawPixel(canvas: Canvas, row: Int, col: Int, color: Int) {
        val left = col * cellSize
        val top = row * cellSize
        val right = left + cellSize
        val bottom = top + cellSize

        // 绘制像素填充
        paint.color = color
        canvas.drawRect(left, top, right, bottom, paint)
    }

    /**
     * 简单的线条，但是无法满足个别格子不绘制的需求，会全部都绘制
     */
//    private fun drawGridLines(canvas: Canvas) {
//        // 绘制垂直线
//        for (i in 0..cols) {
//            val x = i * cellSize
//            canvas.drawLine(x, 0f, x, height.toFloat(), borderPaint)
//        }
//
//        // 绘制水平线
//        for (i in 0..rows) {
//            val y = i * cellSize
//            canvas.drawLine(0f, y, width.toFloat(), y, borderPaint)
//        }
//    }

    /**
     * 绘制边线，采用path的方式来，可以满足个别格子不绘制的需求
     */
    private fun drawGridLines(canvas: Canvas) {
        val path = Path()

        // 构建垂直线的路径
        for (col in 0..cols) {
            val x = col * cellSize

            for (row in 0 until rows) {
                val y1 = row * cellSize
                val y2 = (row + 1) * cellSize

                val leftCol = col - 1
                val rightCol = col

                var shouldDrawSegment = false

                // 旧的方式四个角是饱和绘制的
                // when {
                //     col == 0 || col == cols -> shouldDrawSegment = true
                //     else -> {
                //         val leftDisabled = isCellDisabled(row, leftCol)
                //         val rightDisabled = isCellDisabled(row, rightCol)
                //         if ((!leftDisabled && !rightDisabled) || (leftDisabled != rightDisabled)) {
                //             shouldDrawSegment = true
                //         }
                //     }
                // }

                // 新的方式比较准确适配当前需求
                val leftDisabled = isCellDisabled(row, leftCol)
                val rightDisabled = isCellDisabled(row, rightCol)
                when {
                    col == 0 || col == cols -> {
                        if (!leftDisabled && !rightDisabled) {
                            shouldDrawSegment = true
                        }
                    }

                    else -> {
                        if (!leftDisabled || !rightDisabled) {
                            shouldDrawSegment = true
                        }
                    }
                }

                if (shouldDrawSegment) {
                    path.moveTo(x, y1)
                    path.lineTo(x, y2)
                }
            }
        }

        // 构建水平线的路径
        for (row in 0..rows) {
            val y = row * cellSize

            for (col in 0 until cols) {
                val x1 = col * cellSize
                val x2 = (col + 1) * cellSize

                val topRow = row - 1
                val bottomRow = row

                var shouldDrawSegment = false

                // 旧的方式四个角是饱和绘制的
                // when {
                //     row == 0 || row == rows -> shouldDrawSegment = true
                //     else -> {
                //         val topDisabled = isCellDisabled(topRow, col)
                //         val bottomDisabled = isCellDisabled(bottomRow, col)
                //         if ((!topDisabled && !bottomDisabled) || (topDisabled != bottomDisabled)) {
                //             shouldDrawSegment = true
                //         }
                //     }
                // }

                // 新的方式比较准确适配当前需求
                val topDisabled = isCellDisabled(topRow, col)
                val bottomDisabled = isCellDisabled(bottomRow, col)
                when {
                    row == 0 || row == rows -> {
                        if (!topDisabled && !bottomDisabled) {
                            shouldDrawSegment = true
                        }
                    }

                    else -> {
                        if (!topDisabled || !bottomDisabled) {
                            shouldDrawSegment = true
                        }
                    }
                }

                if (shouldDrawSegment) {
                    path.moveTo(x1, y)
                    path.lineTo(x2, y)
                }
            }
        }

        canvas.drawPath(path, borderPaint)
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
            // 检查格子是否可用（不可点击），如果格子被禁用，不进行任何操作
            if (isCellDisabled(row, col)) {
                return
            }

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
    override fun setRowAndCols(rows: Int, cols: Int, disabledPixels: Set<Int>?) {
        if (this.rows == rows && this.cols == cols) {
            return
        }

        // 保存旧数据用于恢复
        val oldColors = getPixelColors()

        this.rows = rows
        this.cols = cols

        // 关键，重新创建数组，不然长度可能不一致
        pixelColors = IntArray(rows * cols) { getGridBgColor() }

        // 这里简化处理：如果索引在范围内就保留
        if (disabledPixels != null) {
            disabledCellIndices.clear()
            disabledCellIndices.addAll(disabledPixels)
        } else {
            // 重新计算不可用格子的索引
            val newDisabledIndices = mutableSetOf<Int>()
            disabledCellIndices.forEach { oldIndex ->
                if (oldIndex < rows * cols) {
                    newDisabledIndices.add(oldIndex)
                }
            }
            disabledCellIndices = newDisabledIndices
        }

        // 重新初始化像素数据
        val copyCount = minOf(rows * cols, oldColors.size)
        for (index in 0 until copyCount) {
            if (index < pixelColors.size) {
                val colorArray = oldColors[index]
                // 如果是不可用的格子，用不可用色
                pixelColors[index] = if (index in disabledCellIndices) {
                    disabledCellColor
                } else {
                    Color.rgb(
                        colorArray[0], colorArray[1], colorArray[2],
                    )
                }
            }
        }

        // 请求重新布局和绘制
        //requestLayout()
        invalidate()
    }

    override fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int, disabledPixels: Set<Int>?) {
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

        // 这里简化处理：如果索引在范围内就保留
        if (disabledPixels != null) {
            disabledCellIndices.clear()
            disabledCellIndices.addAll(disabledPixels)
        } else {
            // 重新计算不可用格子的索引
            val newDisabledIndices = mutableSetOf<Int>()
            disabledCellIndices.forEach { oldIndex ->
                if (oldIndex < rows * cols) {
                    newDisabledIndices.add(oldIndex)
                }
            }
            disabledCellIndices = newDisabledIndices
        }

        val copyCount = minOf(rows * cols, oldColors.size)
        for (index in 0 until copyCount) {
            if (index < pixelColors.size) {
                val colorArray = oldColors[index]
                // 如果是不可用的格子，用不可用色
                val color = if (index in disabledCellIndices) {
                    disabledCellColor
                } else {
                    Color.rgb(
                        colorArray[0], colorArray[1], colorArray[2],
                    )
                }

                // 过滤掉旧的背景色填充
                if (!color.isSameRgb(oldBgGridColor)) {
                    pixelColors[index] = color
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
                    if (index in disabledCellIndices) {
                        pixelColors[index] = disabledCellColor
                    }
                }
            }
        }
        // 让上面处理了旧的背景色替换了再赋值
        this.currentGridBgColor = color
        invalidate() // 这里使用这个好点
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
    override fun getPixelColors(): Array<IntArray> {
        val colors = Array(rows * cols) { index ->
            val color = if (index < pixelColors.size) {
                pixelColors[index]
            } else {
                getGridBgColor()
            }
            intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
        }
        return colors
    }

    /**
     * 获取所有像素颜色，并且替换背景色返回（不影响当前的ui背景色，只是影响这份返回的数据）
     */
    override fun getPixelColorsReplaceNewBgColor(newBgColor: Int): Array<IntArray> {
        val colors = Array(rows * cols) { index ->
            val curBgColor = getGridBgColor()

            var color = if (index < pixelColors.size) {
                pixelColors[index]
            } else {
                curBgColor
            }
            // 替换背景色返回
            if (color == curBgColor) {
                color = newBgColor
            }
            intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
        }
        return colors
    }

    /**
     * 设置所有像素颜色
     */
    override fun setPixelColors(colors: Array<IntArray>) {
        val totalCells = rows * cols
        val copyCount = minOf(totalCells, colors.size, pixelColors.size)

        for (index in 0 until copyCount) {
            // 如果是不可用的格子，跳过不设置
            if (index in disabledCellIndices) {
                pixelColors[index] = disabledCellColor
                continue
            }

            val rgb = colors[index]
            if (rgb.size >= 3) {
                val color = Color.rgb(rgb[0], rgb[1], rgb[2])
                pixelColors[index] = if (isNotApplyIfPixelBlackColor && color == Color.BLACK) {
                    getGridBgColor()
                } else {
                    color
                }
            }
        }

        // 如果有剩余格子，用背景色填充
        // for (index in copyCount until minOf(totalCells, pixelColors.size)) {
        //     if (index !in disabledCellIndices) {
        //         pixelColors[index] = getGridBgColor()
        //     }
        // }

        requestSelfInvalidate()
    }


    /**
     * 设置单个像素颜色
     */
    override fun setPixelColor(row: Int, col: Int, color: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col

            // 如果是不可用的格子，不设置颜色
            if (index in disabledCellIndices) {
                pixelColors[index] = disabledCellColor
                return
            }
            pixelColors[index] = color
            invalidatePixel(row, col)
        }
    }

    /**
     * 获取单个像素颜色，同样需要修复Y轴反转
     */
    override fun getPixelColor(row: Int, col: Int): Int {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col

            // 如果是不可用的格子，可以返回特殊颜色或抛异常
            if (index in disabledCellIndices) {
                return disabledCellColor
            }
            return pixelColors[index]
        }
        return getGridBgColor()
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
     * 设置格子是否可用
     * @param row 行索引
     * @param col 列索引
     * @param enabled 是否可用（true=可用，false=不可用）
     */
    override fun setCellEnabled(row: Int, col: Int, enabled: Boolean) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            if (enabled) {
                disabledCellIndices.remove(index)
            } else {
                disabledCellIndices.add(index)
            }
        }
    }

    /**
     * 批量设置不可用格子
     */
    override fun setDisabledCells(indices: Set<Int>) {
        disabledCellIndices.clear()
        disabledCellIndices.addAll(indices.filter { it in 0 until rows * cols })
    }

    /**
     * 通过行列设置不可用格子
     */
    override fun setDisabledCellsByRowCol(cells: List<Pair<Int, Int>>) {
        disabledCellIndices.clear()
        cells.forEach { (row, col) ->
            if (row in 0 until rows && col in 0 until cols) {
                disabledCellIndices.add(row * cols + col)
            }
        }
    }

    /**
     * 检查格子是否不可用
     */
    override fun isCellDisabled(row: Int, col: Int): Boolean {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            return index in disabledCellIndices
        }
        return false
    }

    /**
     * 清除所有不可用格子
     */
    override fun clearDisabledCells() {
        disabledCellIndices.clear()
    }

    /**
     * 获取所有不可用格子的索引
     */
    override fun getDisabledCellIndices(): Set<Int> {
        return disabledCellIndices.toSet()
    }

    /**
     * 获取所有不可用格子的行列位置
     */
    override fun getDisabledCellPositions(): List<Pair<Int, Int>> {
        return disabledCellIndices.map { index ->
            val row = index / cols
            val col = index % cols
            Pair(row, col)
        }
    }

    /**
     *特殊方法 - 强制设置不可用格子的颜色（用于特殊显示）
     */
    override fun setDisabledCellColor(row: Int, col: Int, color: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            if (index in disabledCellIndices) {
                pixelColors[index] = color
                requestSelfInvalidate()
            }
        }
    }

    /**
     * 批量设置不可用格子的颜色
     */
    override fun setAllDisabledCellsColor(color: Int) {
        disabledCellIndices.forEach { index ->
            if (index in pixelColors.indices) {
                pixelColors[index] = color
            }
        }
        requestSelfInvalidate()
    }

    /**
     * 清除像素格子
     */
    override fun clearPixelGrid() {
        // 清空前保存状态
        savePixelState()

        // 清空所有像素
        for (index in pixelColors.indices) {
            // 如果是不可用的格子，保持原样
            if (index in disabledCellIndices) {
                pixelColors[index] = disabledCellColor
                continue
            }
            pixelColors[index] = getGridBgColor()
        }
        invalidate()  // 要更新

        pixelChangeListener?.onPixelsCleared()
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

    override fun setNotApplyIfPixelBlackColor(isNotApply: Boolean) {
        isNotApplyIfPixelBlackColor = isNotApply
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