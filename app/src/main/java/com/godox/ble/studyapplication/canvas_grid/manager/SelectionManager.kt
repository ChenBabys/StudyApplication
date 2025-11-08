package com.godox.ble.studyapplication.canvas_grid.manager

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.util.Log
import android.view.MotionEvent
import com.godox.ble.studyapplication.canvas_grid.PixelGridCanvasView
import com.godox.ble.studyapplication.canvas_grid.impl.SelectionCanvasImpl
import com.godox.ble.studyapplication.canvas_grid.util.deepCopy
import kotlin.math.max
import kotlin.math.min

/**
 * 选择区域管理类
 */
class SelectionManager(private val pixelCanvasView: PixelGridCanvasView) : SelectionCanvasImpl {
    private val TAG = "SelectionManager"

    private var mActionListener: ActionListener? = null

    // 选择模式
    private var isSelectionMode : Boolean = false
    private var selectedPixels: Array<Array<IntArray>>? = null

    // 拖拽模式
    private var dragMode = DragMode.COPY

    /**
     * 拖拽类型
     */
    enum class DragMode {
        COPY,    // 复制模式
        MOVE     // 移动模式
    }

    // 上一帧
    private var previousDragBounds: Rect? = null

    // 用于保存原始画布状态的备份
    private var originalPixels: Array<Array<IntArray>>? = null

    // 选择框绘制相关
    private val selectionPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(10f, 5f), 0f) // 虚线效果
        isAntiAlias = true
        alpha = 255
    }

    // 选中区域填充
    private val selectionFillPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.FILL
        isAntiAlias = true
        alpha = 128
    }

    // 添加拖拽时的临时绘制
    private val dragPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.FILL
        isAntiAlias = true
        alpha = 64
    }

    // 框选角标
    private val cornerPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // 基本参数
    var isSelecting = false
    var startRow = -1
    var startCol = -1
    var endRow = -1
    var endCol = -1
    var isDragging = false
    var dragOffsetX = 0
    var dragOffsetY = 0


    //******************************************************实现方法****************************************//
    /**
     * 触摸事件的处理
     */
    fun onTouchEvent(event: MotionEvent): Boolean {
        if (isSelectionMode) {
            val row = pixelCanvasView.getRowFromY(event.y)
            val col = pixelCanvasView.getColFromX(event.x)

            // 确保坐标在有效范围内
            val isValidPosition = row in 0 until pixelCanvasView.getRow() && col in 0 until pixelCanvasView.getCols()

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // 检查是否是双击取消选择
                    if (isDoubleTap() && this.hasSelection()) {
                        clearSelection()
                        return true
                    }

                    if (isValidPosition) {
                        // 在选区内开始拖动
                        if (this.hasSelection() && isInSelection(row, col)) {
                            this.startDrag(row, col)
                            // 只能在框选中处理
                            if (dragMode == DragMode.MOVE) {
                                originalPixels = this.getUnSelectedPixels(pixelCanvasView.getPixelColors(), getBackgroundColor())
                            }
                        } else {
                            // 开始新的选择
                            this.startSelection(row, col)

                            // 保存原始选择区域和像素，只有在复制模式下，
                            // 这个就得在框选前做了，框选是不可做
                            if (dragMode == DragMode.COPY) {
                                originalPixels = pixelCanvasView.getPixelColors().deepCopy()
                            }

                            // previousDragBounds = null
                            Log.d(TAG, "Drag started - mode: $dragMode, bounds: $originalPixels")
                            selectedPixels = null
                        }
                        pixelCanvasView.requestSelfInvalidate()
                        return true
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    if (isValidPosition) {
                        if (this.isSelecting) {
                            // 更新选择区域
                            this.updateSelection(row, col)
                            // 立即重绘，确保跟手
                            pixelCanvasView.requestSelfInvalidate()
                        } else if (this.isDragging) {
                            // 更新拖动位置
                            handleDragMoveImmediate(row, col)
                            pixelCanvasView.requestSelfInvalidate()
                        }
                        return true
                    }
                }


                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    when {
                        this.isSelecting && isValidPosition -> {
                            this.endSelection() // 结束选择
                            selectedPixels = this.getSelectedPixels(pixelCanvasView.getPixelColors())
                            pixelCanvasView.requestSelfInvalidate()
                            return true
                        }

                        this.isDragging && isValidPosition -> {
                            // 拖拽结束，保持选择状态
                            handleDragEndImmediate(row, col)
                            // 不清理选择状态，保持框选
                            this.isDragging = false
                            pixelCanvasView.requestSelfInvalidate()
                            return true
                        }

                        this.isSelecting -> {
                            // 如果移动过程中超出边界，也结束选择
                            this.endSelection()
                            selectedPixels = this.getSelectedPixels(pixelCanvasView.getPixelColors())
                            pixelCanvasView.requestSelfInvalidate()
                            return true
                        }
                    }
                }
            }
        }
        return false
    }


    /**
     * 检查是否在选区内（支持任意方向的框选）
     */
    private fun isInSelection(row: Int, col: Int): Boolean {
        val startRow = min(this.startRow, this.endRow)
        val endRow = max(this.startRow, this.endRow)
        val startCol = min(this.startCol, this.endCol)
        val endCol = max(this.startCol, this.endCol)

        return row in startRow..endRow && col in startCol..endCol
    }

    /**
     * 处理拖动移动
     */
    private fun handleDragMoveImmediate(row: Int, col: Int) {
        // 计算新的选择区域位置
        val newStartRow = row - this.dragOffsetY
        val newStartCol = col - this.dragOffsetX

        // 获取原选择区域尺寸
        val startRow = min(this.startRow, this.endRow)
        val endRow = max(this.startRow, this.endRow)
        val startCol = min(this.startCol, this.endCol)
        val endCol = max(this.startCol, this.endCol)

        val rows = endRow - startRow
        val cols = endCol - startCol

        // 更新选择区域位置（不限制在格子边沿）
        this.startRow = newStartRow
        this.startCol = newStartCol
        this.endRow = newStartRow + rows
        this.endCol = newStartCol + cols

        // 立即应用拖拽效果
        applyDragImmediate(newStartRow, newStartCol)

        Log.d(TAG, "Drag moving immediate : ($newStartRow, $newStartCol) to (${newStartRow + rows}, ${newStartCol + cols})")
    }


    /**
     * 立即应用拖拽效果
     */
    private fun applyDragImmediate(newStartRow: Int, newStartCol: Int) {
        val selected = selectedPixels ?: return

        when (dragMode) {
            DragMode.COPY -> {
                applyCopyImmediate(newStartRow, newStartCol, selected)
            }

            DragMode.MOVE -> {
                applyMoveImmediate(newStartRow, newStartCol, selected)
            }
        }

        //  最后保存当前拖拽位置，用于下次清除
        // previousDragBounds = this.getSelectionBounds()
    }

    /**
     * 立即应用复制效果
     */
    private fun applyCopyImmediate(
        newStartRow: Int, newStartCol: Int,
        selected: Array<Array<IntArray>>,
    ) {
        // clearPreviousDragPosition(true)

        // 在复制模式下，先恢复到原始画布状态，
        // setPixelColors调用了，都不用再处理clearPreviousDragPosition了
        originalPixels?.let { backup ->
            pixelCanvasView.setPixelColors(backup)
        }

        //  在新位置绘制像素（不透明，立即显示）
        for (r in selected.indices) {
            for (c in selected[r].indices) {
                val targetRow = newStartRow + r
                val targetCol = newStartCol + c

                //  // 跳过原位置，避免覆盖
                //  val isOriginalPosition = targetRow in originalBounds.top..originalBounds.bottom &&
                //          targetCol in originalBounds.left..originalBounds.right

                if (targetRow in 0 until pixelCanvasView.getRow() && targetCol in 0 until pixelCanvasView.getCols()) {
                    val color = selected[r][c]
                    if (color.size >= 3) {
                        val alpha = if (color.size >= 4) color[3] else 255
                        val finalColor = Color.argb(alpha, color[0], color[1], color[2])
                        pixelCanvasView.setPixelColor(targetRow, targetCol, finalColor)
                    }
                }
            }
        }
    }

    /**
     * 立即应用移动效果
     */
    private fun applyMoveImmediate(
        newStartRow: Int, newStartCol: Int,
        selected: Array<Array<IntArray>>,
    ) {
        // 清除原位置像素
        // clearPreviousDragPosition()

        // setPixelColors调用了，都不用再处理clearPreviousDragPosition了
        originalPixels?.let { backup ->
            pixelCanvasView.setPixelColors(backup)
        }

        // 在新位置绘制像素（不透明，立即显示）
        for (r in selected.indices) {
            for (c in selected[r].indices) {
                val targetRow = newStartRow + r
                val targetCol = newStartCol + c

                if (targetRow in 0 until pixelCanvasView.getRow() && targetCol in 0 until pixelCanvasView.getCols()) {
                    val color = selected[r][c]
                    if (color.size >= 3) {
                        val alpha = if (color.size >= 4) color[3] else 255
                        val finalColor = Color.argb(alpha, color[0], color[1], color[2])
                        pixelCanvasView.setPixelColor(targetRow, targetCol, finalColor)
                    }
                }
            }
        }
    }

    /**
     * 清除之前拖拽位置的内容
     * 若调用了setPixelColors去设置整体的，则不用单独清除了
     */
    private fun clearPreviousDragPosition() {
        val previousBounds = previousDragBounds ?: return

        for (r in previousBounds.top..previousBounds.bottom) {
            for (c in previousBounds.left..previousBounds.right) {
                if (r in 0 until pixelCanvasView.getRow() && c in 0 until pixelCanvasView.getCols()) {

                    // 检查是否在原选择区域内，如果是则跳过（保持原内容）
                    //    val isInOriginalSelection = originalPixels?.let { bounds ->
                    //        bounds[c][r] != intArrayOf(
                    //            Color.red(backgroundColor),
                    //            Color.green(backgroundColor),
                    //            Color.blue(backgroundColor)
                    //        )
                    //    } == true

                    //if (!isInOriginalSelection) {
                    pixelCanvasView.setPixelColor(r, c, getBackgroundColor())
                    //}
                }
            }
        }
    }

    /**
     * 处理拖动结束
     */
    private fun handleDragEndImmediate(row: Int, col: Int) {
        pixelCanvasView.savePixelState()

        val newStartRow = row - this.dragOffsetY
        val newStartCol = col - this.dragOffsetX

        // 应用最终位置（与实时拖拽逻辑相同）
        applyDragImmediate(newStartRow, newStartCol)

        // 更新选择区域为最终位置
        val selected = selectedPixels ?: return
        val rows = selected.size
        val cols = if (rows > 0) selected[0].size else 0

        this.startRow = newStartRow
        this.startCol = newStartCol
        this.endRow = newStartRow + rows - 1
        this.endCol = newStartCol + cols - 1

        mActionListener?.onPixelsMoved()
    }

    /**
     * 颜色混合
     */
    private fun blendColor(color1: Int, color2: Int, ratio: Float): Int {
        val inverseRatio = 1f - ratio
        val a = (Color.alpha(color1) * inverseRatio + Color.alpha(color2) * ratio).toInt()
        val r = (Color.red(color1) * inverseRatio + Color.red(color2) * ratio).toInt()
        val g = (Color.green(color1) * inverseRatio + Color.green(color2) * ratio).toInt()
        val b = (Color.blue(color1) * inverseRatio + Color.blue(color2) * ratio).toInt()
        return Color.argb(a, r, g, b)
    }

    // 设置拖拽模式
    override fun setDragMode(mode: DragMode) {
        this.dragMode = mode
        Log.d(TAG, "Drag mode set to: $mode")
    }

    override fun getDragMode(): DragMode {
        return dragMode
    }

    /**
     * 设置选择模式
     */
    override fun setSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled

        // 在选择模式下完全禁用GLpixelCanvasView的触摸处理
        // pixelCanvasView.isEnabled = !enabled
        pixelCanvasView.setTouchDrawEnable(!enabled)

        if (!enabled) {
            this.clear()
            selectedPixels = null
            // invalidate()
        }
        // 强制重绘以显示/隐藏选择框
        pixelCanvasView.requestSelfInvalidate()
    }

    /**
     * 是否在选择模式
     */
    override fun isInSelectionMode(): Boolean {
        return isSelectionMode
    }

    /**
     * 绘制选择框
     */
    override fun drawSelection(canvas: Canvas) {
        val bounds = getSelectionBounds()
        val cellWidth = pixelCanvasView.getCellWidth()
        val cellHeight = pixelCanvasView.getCellHeight()

        // 检查单元格尺寸是否有效
        if (cellWidth <= 0f || cellHeight <= 0f) {
            Log.w(TAG, "Invalid cell dimensions: $cellWidth x $cellHeight")
            return
        }

        // 计算选择框在屏幕上的实际位置
        val left = bounds.left * cellWidth
        val top = bounds.top * cellHeight
        val right = (bounds.right + 1) * cellWidth
        val bottom = (bounds.bottom + 1) * cellHeight

        val fillPaint = if (isDragging) dragPaint else selectionFillPaint
        // 绘制半透明填充
        canvas.drawRect(left, top, right, bottom, fillPaint)

        // 绘制虚线边框
        canvas.drawRect(left, top, right, bottom, selectionPaint)


        // 绘制角标（增强视觉效果）,四个角要好看些
        drawSelectionCorners(canvas, left, top, right, bottom)

        Log.d(TAG, "绘制选框完成 drawing selection at: ($left, $top, $right, $bottom)")
    }

    override fun getBackgroundColor(): Int {
        return pixelCanvasView.getBackgroundColor()
    }

    /**
     * 绘制选择框角标
     */
    private fun drawSelectionCorners(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val cornerSize = 12f
        // 四个角
        canvas.drawRect(left - 2, top - 2, left + cornerSize, top + 2, cornerPaint) // 左上横
        canvas.drawRect(left - 2, top - 2, left + 2, top + cornerSize, cornerPaint) // 左上竖

        canvas.drawRect(right - cornerSize, top - 2, right + 2, top + 2, cornerPaint) // 右上横
        canvas.drawRect(right - 2, top - 2, right + 2, top + cornerSize, cornerPaint) // 右上竖

        canvas.drawRect(left - 2, bottom - 2, left + cornerSize, bottom + 2, cornerPaint) // 左下横
        canvas.drawRect(left - 2, bottom - cornerSize, left + 2, bottom + 2, cornerPaint) // 左下竖

        canvas.drawRect(right - cornerSize, bottom - 2, right + 2, bottom + 2, cornerPaint) // 右下横
        canvas.drawRect(right - 2, bottom - cornerSize, right + 2, bottom + 2, cornerPaint) // 右下竖
    }


    /**
     * 清除选择
     */
    override fun clearSelection() {
        this.clear()
        selectedPixels = null
        originalPixels = null
        pixelCanvasView.requestSelfInvalidate()
    }


    //**************************************************************基本参数************************************//

    /**
     * 开始进入选择
     */
    fun startSelection(row: Int, col: Int) {
        isSelecting = true
        isDragging = false
        startRow = row
        startCol = col
        endRow = row
        endCol = col
        Log.d(TAG, "Started selection at ($row, $col)")
    }

    fun updateSelection(row: Int, col: Int) {
        endRow = row
        endCol = col
        Log.d(TAG, "Updated selection to ($row, $col), bounds: ${getSelectionBounds()}")
    }

    fun endSelection() {
        isSelecting = false
        // 确保start在左上角，end在右下角
        val (top, bottom) = if (startRow <= endRow) startRow to endRow else endRow to startRow
        val (left, right) = if (startCol <= endCol) startCol to endCol else endCol to startCol
        startRow = top
        startCol = left
        endRow = bottom
        endCol = right

        Log.d(TAG, "Ended selection, final bounds: ${getSelectionBounds()}")
    }

    /**
     * 开始拖拽
     */
    fun startDrag(row: Int, col: Int) {
        isDragging = true
        isSelecting = false

        //   dragOffsetX = col - startCol
        //   dragOffsetY = row - startRow

        dragOffsetX = col - min(startCol, endCol)
        dragOffsetY = row - min(startRow, endRow)

        Log.d(TAG, "Started drag from ($row, $col), offset=($dragOffsetX, $dragOffsetY)")
    }

    /**
     * 获取选中的像素数组
     * @param pixelColors 整个画布的像素数据
     */
    fun getSelectedPixels(pixelColors: Array<Array<IntArray>>): Array<Array<IntArray>>? {
        if (!hasSelection()) return null

        val rows = endRow - startRow + 1
        val cols = endCol - startCol + 1
        val selected = Array(rows) { Array(cols) { IntArray(4) } }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val sourceRow = startRow + r
                val sourceCol = startCol + c
                if (sourceRow in pixelColors.indices && sourceCol in pixelColors[0].indices) {
                    selected[r][c] = pixelColors[sourceRow][sourceCol].copyOf()
                }
            }
        }
        return selected
    }

    /**
     * 获取没有选中的像素
     * @param pixelColors 整个画布的像素数据
     * 这个方法就得在[hasSelection]中调用了，否则无效的，没法判断
     */
    fun getUnSelectedPixels(
        pixelColors: Array<Array<IntArray>>,
        backgroundColor: Int = Color.WHITE
    ): Array<Array<IntArray>>? {
        if (!hasSelection()) {
            return pixelColors
        }
        val unSelectedPixels = pixelColors.deepCopy()
        val bounds = getSelectionBounds()
        for (row in bounds.top..bounds.bottom) {
            for (col in bounds.left..bounds.right) {

                if (row in unSelectedPixels.indices
                    && col in unSelectedPixels[row].indices
                ) {
                    unSelectedPixels[row][col] = intArrayOf(
                        Color.red(backgroundColor),
                        Color.green(backgroundColor),
                        Color.blue(backgroundColor),
                    )
                }
            }
        }
        return unSelectedPixels
    }

    fun hasSelection(): Boolean {
        //val hasSel=startRow >= 0 && startCol >= 0 && endRow >= 0 && endCol >= 0
        val hasSel = (startRow != endRow || startCol != endCol)
        Log.d(TAG, "hasSelection: $hasSel (start=($startRow,$startCol), end=($endRow,$endCol))")
        return hasSel
    }

    fun getSelectionBounds(): Rect {
        // return android.graphics.Rect(startCol, startRow, endCol, endRow)
        val rect = Rect(
            min(startCol, endCol),
            min(startRow, endRow),
            max(startCol, endCol),
            max(startRow, endRow)
        )
        Log.d(TAG, "getSelectionBounds: $rect")
        return rect
    }

    fun clear() {
        isSelecting = false
        isDragging = false
        startRow = -1
        startCol = -1
        endRow = -1
        endCol = -1
        dragOffsetX = 0
        dragOffsetY = 0
        Log.d(TAG, "Cleared selection")
    }

    // 添加调试方法
    fun debugState(): String {
        return "${TAG}: selecting=$isSelecting, dragging=$isDragging, " +
                "start=($startRow,$startCol), end=($endRow,$endCol), " +
                "hasSelection=${hasSelection()}"
    }

    /**
     * 检测双击
     */
    // 双击检测相关
    private var lastTapTime: Long = 0
    private val doubleTapInterval = 300L // 双击间隔300毫秒
    fun isDoubleTap(): Boolean {
        val currentTime = System.currentTimeMillis()
        val isDoubleTap = currentTime - lastTapTime < doubleTapInterval
        lastTapTime = currentTime
        return isDoubleTap
    }

    fun setActionListener(mActionListener: ActionListener) {
        this.mActionListener = mActionListener
    }

    interface ActionListener {
        fun onPixelsMoved()
    }

}