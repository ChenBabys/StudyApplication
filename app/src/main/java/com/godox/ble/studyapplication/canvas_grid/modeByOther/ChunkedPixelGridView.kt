package com.godox.ble.studyapplication.canvas_grid.modeByOther

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 直接基于一个View+Canvas的方式的分块绘制格子画布，
 * 性能上要更优[PixelGridView],更
 * 别说[com.godox.ble.studyapplication.canvas_grid.modeByViewGroup.PixelGridView]
 *
 * 但目前这个不完整，有问题，没展示到位，暂不启用
 */
@Deprecated("但目前这个不完整，有问题，没展示到位，暂不启用，设置为抽象类好不用管理")
abstract class ChunkedPixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr), CommonViewImpl {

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

    // 分块系统
    private val chunkSize = 8 // 每8x8像素一个块
    private val dirtyChunks = mutableSetOf<ChunkCoord>()
    private val chunkBitmaps = mutableMapOf<ChunkCoord, Bitmap>()
    private val chunkCanvases = mutableMapOf<ChunkCoord, Canvas>()
    private var fullRedrawNeeded = true

    private var isDrawingEnabled = false
    private var currentColor = Color.BLACK
    private var isErasing = false
    private var pixelChangeListener: OnPixelChangeListener? = null

    data class ChunkCoord(val chunkX: Int, val chunkY: Int)

    init {
        isClickable = true
        isFocusable = true
        setLayerType(LAYER_TYPE_HARDWARE, null) // 启用硬件加速
        initializeChunks()
    }

    private fun initializeChunks() {
        val chunkRows = (rows + chunkSize - 1) / chunkSize
        val chunkCols = (cols + chunkSize - 1) / chunkSize

        for (i in 0 until chunkRows) {
            for (j in 0 until chunkCols) {
                val coord = ChunkCoord(j, i)
                createChunkBitmap(coord)
            }
        }
    }

    private fun createChunkBitmap(coord: ChunkCoord) {
        val bitmap = Bitmap.createBitmap(chunkSize, chunkSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        chunkBitmaps[coord] = bitmap
        chunkCanvases[coord] = canvas
        redrawChunk(coord)
    }

    private fun redrawChunk(coord: ChunkCoord) {
        val canvas = chunkCanvases[coord] ?: return
        val startRow = coord.chunkY * chunkSize
        val startCol = coord.chunkX * chunkSize

        // 清空块
        canvas.drawColor(getGridBgColor())

        // 绘制块内的像素
        for (i in 0 until chunkSize) {
            for (j in 0 until chunkSize) {
                val row = startRow + i
                val col = startCol + j

                if (row < rows && col < cols) {
                    val index = row * cols + col
                    if (index < pixelColors.size && pixelColors[index] != getGridBgColor()) {
                        paint.color = pixelColors[index]
                        canvas.drawRect(
                            j.toFloat(), i.toFloat(),
                            (j + 1).toFloat(), (i + 1).toFloat(),
                            paint
                        )
                    }
                }
            }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cellSize = minOf(w, h) / maxOf(rows, cols).toFloat()
        fullRedrawNeeded = true
    }

    override fun onDraw(canvas: Canvas) {
        if (fullRedrawNeeded) {
            drawFullFrame(canvas)
            fullRedrawNeeded = false
        } else {
            drawDirtyChunks(canvas)
        }

        // 绘制网格线（如果需要）
        if (showBorder) {
            drawGridLines(canvas)
        }
    }

    private fun drawFullFrame(canvas: Canvas) {
        canvas.drawColor(getGridBgColor())
        chunkBitmaps.forEach { (coord, bitmap) ->
            val left = coord.chunkX * chunkSize * cellSize
            val top = coord.chunkY * chunkSize * cellSize
            canvas.drawBitmap(bitmap, left, top, null)
        }
    }

    private fun drawDirtyChunks(canvas: Canvas) {
        val chunksToRedraw = dirtyChunks.toList()
        dirtyChunks.clear()

        chunksToRedraw.forEach { coord ->
            val bitmap = chunkBitmaps[coord]
            if (bitmap != null) {
                val left = coord.chunkX * chunkSize * cellSize
                val top = coord.chunkY * chunkSize * cellSize
                canvas.drawBitmap(bitmap, left, top, null)
            }
        }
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
        if (!isDrawingEnabled) return super.onTouchEvent(event)

        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                handleTouch(event.x, event.y)
                return true
            }

            MotionEvent.ACTION_UP -> {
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

                // 更新对应的块
                updateChunkForPixel(row, col, newColor)
            }
        }
    }

    private fun updateChunkForPixel(row: Int, col: Int, color: Int) {
        val chunkX = col / chunkSize
        val chunkY = row / chunkSize
        val coord = ChunkCoord(chunkX, chunkY)

        // 更新块内的像素
        val canvas = chunkCanvases[coord]
        if (canvas != null) {
            val localCol = col % chunkSize
            val localRow = row % chunkSize

            paint.color = color
            canvas.drawRect(
                localCol.toFloat(), localRow.toFloat(),
                (localCol + 1).toFloat(), (localRow + 1).toFloat(),
                paint
            )
        }

        // 标记块为脏
        dirtyChunks.add(coord)

        // 只重绘受影响的区域
        val left = chunkX * chunkSize * cellSize
        val top = chunkY * chunkSize * cellSize
        val right = left + chunkSize * cellSize
        val bottom = top + chunkSize * cellSize

        invalidate(
            left.toInt(), top.toInt(),
            right.toInt(), bottom.toInt()
        )
    }

    override fun setRowAndCols(rows: Int, cols: Int) {
        if (this.rows == rows && this.cols == cols) return

        val oldColors = getPixelColors()
        this.rows = rows
        this.cols = cols

        //  重要，要更新数组的固定大小
        pixelColors = IntArray(rows * cols) { getGridBgColor() }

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

        // 重新初始化块系统
        initializeChunks()
        fullRedrawNeeded = true
        invalidate()
    }

    /**
     * 是否开启触摸修改功能
     */
    fun setTouchDrawEnable(enabled: Boolean) {
        this.isDrawingEnabled = enabled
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
        invalidate()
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
                    }
                }
            }
        }
        fullRedrawNeeded = true
        invalidate()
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
    override fun requestSelfInvalidate() {
        postInvalidateOnAnimation()
    }

    override fun clearPixelGrid() {
        savePixelState()
        pixelColors.fill(getGridBgColor())
        // 重新绘制所有块
        chunkBitmaps.keys.forEach { coord ->
            redrawChunk(coord)
        }
        fullRedrawNeeded = true
        invalidate()
    }

    override fun savePixelState() {
        pixelChangeListener?.onSavePixelState()
    }

    fun getIsErasing(): Boolean {
        return isErasing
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

    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        pixelChangeListener = listener
    }

    fun release() {
        // 释放Bitmap资源
        chunkBitmaps.values.forEach { it.recycle() }
        chunkBitmaps.clear()
        chunkCanvases.clear()
    }
}