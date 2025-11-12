package com.godox.ble.studyapplication.canvas_grid.modeByOther

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.SurfaceTexture
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.TextureView
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import com.godox.ble.studyapplication.canvas_grid.util.isSameRgb

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 性能也相对优秀，这个方案是完整的，还不错
 *
 */
class TexturePixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : TextureView(context, attrs, defStyleAttr), TextureView.SurfaceTextureListener, CommonViewImpl {

    private var rows = 12
    private var cols = 12
    private var cellSize = 0f
    private var showBorder = true

    private var currentGridBgColor = Color.WHITE
    private var pixelColors = IntArray(rows * cols) { currentGridBgColor }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }

    private var isDrawingEnabled = false
    private var currentColor = Color.BLACK
    private var isErasing = false
    private var isDrawing = false
    private var pixelChangeListener: OnPixelChangeListener? = null

    // 使用Handler在UI线程绘制，避免闪烁
    private val handler = Handler(Looper.getMainLooper())
    private val drawRunnable = Runnable { drawContent() }
    private var isSurfaceAvailable = false

    init {
        surfaceTextureListener = this
        isClickable = true
        isFocusable = true
        isOpaque = false // 设置不透明为false
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        isSurfaceAvailable = true
        cellSize = minOf(width, height) / maxOf(rows, cols).toFloat()
        drawContent()
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        cellSize = minOf(width, height) / maxOf(rows, cols).toFloat()
        drawContent()
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        isSurfaceAvailable = false
        handler.removeCallbacks(drawRunnable)
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}

    private fun drawContent() {
        if (!isSurfaceAvailable) return

        val canvas = lockCanvas() ?: return

        try {
            // 使用离屏Bitmap避免闪烁
            drawToCanvas(canvas)
        } finally {
            unlockCanvasAndPost(canvas)
        }
    }

    private fun drawToCanvas(canvas: Canvas) {
        // 清除画布为白色
        canvas.drawColor(getGridBgColor())

        // 绘制所有像素
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                if (index < pixelColors.size) {
                    drawPixel(canvas, i, j, pixelColors[index])
                }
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
        if (!isDrawingEnabled) {
            return super.onTouchEvent(event)
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                isDrawing = true
                handleTouch(event.x, event.y)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (isDrawing) {
                    handleTouch(event.x, event.y)
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isDrawing = false
                savePixelState()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun handleTouch(x: Float, y: Float) {
        if (cellSize <= 0f) return

        val col = (x / cellSize).toInt()
        val row = (y / cellSize).toInt()

        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            val newColor = if (isErasing) getGridBgColor() else currentColor

            if (pixelColors[index] != newColor) {
                pixelColors[index] = newColor
                pixelChangeListener?.onPixelChanged(row, col, newColor)
                invalidate() // TextureView可以使用标准的invalidate
            }
        }
    }

    override fun invalidate() {
        super.invalidate()
        if (isSurfaceAvailable) {
            handler.removeCallbacks(drawRunnable)
            handler.post(drawRunnable)
        }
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
        // requestLayout()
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
        // requestLayout()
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
    fun setTouchDrawEnable(enable: Boolean) {
        this.isDrawingEnabled = enable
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
            invalidate()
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

    override fun getGridBgColor(): Int {
        return currentGridBgColor
    }

    /**
     * 绘制自己
     * 使用 postInvalidateOnAnimation() 实现流畅重绘，解决拖拽过程中跟手问题
     */
    override fun requestSelfInvalidate(){
        postInvalidateOnAnimation()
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

    /**
     * 监听事件回调
     */
    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        this.pixelChangeListener = listener
    }
}