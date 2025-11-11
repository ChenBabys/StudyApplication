package com.godox.ble.studyapplication.canvas_grid.modeByOther

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 性能也相对优秀,但有个缺点还没优化，即会闪烁,这个方案是不完整的
 */
@Deprecated("但目前这个不完整，有问题，没展示到位，暂不启用，设置为抽象类好不用管理")
abstract class SurfacePixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr), SurfaceHolder.Callback, CommonViewImpl {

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

    private var drawingThread: DrawingThread? = null
    private var isDrawingEnabled = false
    private var isDrawing = false
    private var currentColor = Color.BLACK
    private var isErasing = false
    private var pixelChangeListener: OnPixelChangeListener? = null

    // 线程安全的更新队列
    private val updateQueue = ConcurrentLinkedQueue<PixelUpdate>()

    private data class PixelUpdate(val row: Int, val col: Int, val color: Int)

    init {
        // 这以下两项设置让其默认加载时不闪屏
        // 确保SurfaceView位于顶层
        setZOrderOnTop(true)
        // 设置格式为透明
        holder.setFormat(PixelFormat.TRANSLUCENT)

        holder.addCallback(this)
        isClickable = true
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        drawingThread = DrawingThread(holder)
        drawingThread?.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        cellSize = minOf(width, height) / maxOf(rows, cols).toFloat()
        redrawAll()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        drawingThread?.stopDrawing()
        drawingThread = null
    }

    private inner class DrawingThread(private val holder: SurfaceHolder) : Thread() {
        @Volatile
        private var running = true
        private var needsFullRedraw = true

        override fun run() {
            while (running) {
                val canvas = holder.lockCanvas()
                try {
                    synchronized(holder) {
                        if (needsFullRedraw) {
                            drawFullFrame(canvas)
                            needsFullRedraw = false
                        } else {
                            processUpdates(canvas)
                        }
                    }
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }

                // 控制帧率，避免过度绘制
                sleep(16) // ~60fps
            }
        }

        private fun drawFullFrame(canvas: Canvas) {
            canvas.drawColor(getGridBgColor())

            // 绘制所有像素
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

        private fun processUpdates(canvas: Canvas) {
            // 处理累积的更新
            var update: PixelUpdate?
            while (updateQueue.poll().also { update = it } != null) {
                update?.let {
                    drawPixel(canvas, it.row, it.col, it.color)
                }
            }

            // 始终绘制网格线（如果需要）
            if (showBorder) {
                drawGridLines(canvas)
            }
        }

        fun stopDrawing() {
            running = false
            interrupt()
        }

        fun requestFullRedraw() {
            needsFullRedraw = true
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
        val col = (x / cellSize).toInt()
        val row = (y / cellSize).toInt()

        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            val newColor = if (isErasing) getGridBgColor() else currentColor

            if (pixelColors[index] != newColor) {
                pixelColors[index] = newColor
                pixelChangeListener?.onPixelChanged(row, col, newColor)

                // 添加到更新队列
                updateQueue.offer(PixelUpdate(row, col, newColor))
            }
        }
    }

    override fun setRowAndCols(rows: Int, cols: Int) {
        if (this.rows == rows && this.cols == cols) {
            return
        }

        val oldColors = getPixelColors()
        this.rows = rows
        this.cols = cols

        // 重要，要更新这个数组长度
        pixelColors = IntArray(rows * cols) { getGridBgColor()}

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

        drawingThread?.requestFullRedraw()
    }

    fun setTouchDrawEnable(enabled: Boolean) {
        isDrawingEnabled = enabled
    }

    fun setDrawingColor(color: Int) {
        currentColor = color
        isErasing = false
    }

    fun setErasing(erasing: Boolean) {
        isErasing = erasing
    }

    fun showBorders(show: Boolean) {
        showBorder = show
        drawingThread?.requestFullRedraw()
    }

    override fun getPixelColors(): Array<Array<IntArray>> {
        val colors = Array(rows) { i ->
            Array(cols) { j ->
                val index = i * cols + j
                val color = if (index < pixelColors.size) pixelColors[index] else getGridBgColor()
                intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
            }
        }
        return colors
    }

    override fun setPixelColors(colors: Array<Array<IntArray>>) {
        for (i in 0 until minOf(rows, colors.size)) {
            for (j in 0 until minOf(cols, colors[i].size)) {
                val index = i * cols + j
                if (index < pixelColors.size) {
                    val colorArray = colors[i][j]
                    if (colorArray.size == 3) {
                        pixelColors[index] = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                        updateQueue.offer(PixelUpdate(i, j, pixelColors[index]))
                    }
                }
            }
        }
    }

    override fun clearPixelGrid() {
        savePixelState()
        pixelColors.fill(getGridBgColor())
        drawingThread?.requestFullRedraw()
    }

    override fun savePixelState() {
        pixelChangeListener?.onSavePixelState()
    }

    fun getIsErasing(): Boolean {
        return isErasing
    }

    override fun getRow(): Int {
        return rows
    }

    override fun getCols(): Int {
        return cols
    }

    /**
     * 设置单个像素颜色
     */
    override fun setPixelColor(row: Int, col: Int, color: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            pixelColors[index] = color
            drawingThread?.requestFullRedraw()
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

    override fun setGridBgColor(color: Int) {
        this.currentGridBgColor = color
    }

    /**
     * 绘制自己
     * 使用 postInvalidateOnAnimation() 实现流畅重绘，解决拖拽过程中跟手问题
     */
    override fun requestSelfInvalidate(){
        postInvalidateOnAnimation()
    }

    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        pixelChangeListener = listener
    }

    private fun redrawAll() {
        drawingThread?.requestFullRedraw()
    }

    fun release() {
        drawingThread?.stopDrawing()
    }
}