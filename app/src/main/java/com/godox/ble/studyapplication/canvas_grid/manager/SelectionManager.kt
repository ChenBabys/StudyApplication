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
import com.godox.ble.studyapplication.canvas_grid.util.normalize
import kotlin.math.max
import kotlin.math.min

/**
 * 选择区域管理类（优化版：支持拖拽预览，松手不应用，需外部确认）
 */
class SelectionManager(private val pixelCanvasView: PixelGridCanvasView) : SelectionCanvasImpl {
    private val TAG = "SelectionManager"

    private var mActionListener: ActionListener? = null

    // 选择模式
    private var isSelectionMode: Boolean = false

    // 拖拽类型是整体还是区域
    private var dragScopeType = DragScopeType.WHOLE

    // 拖拽模式
    private var dragMode = DragMode.MOVE

    // 变换模式，目前还是只有SCALE，没有旋转的
    private var transformType = TransformType.SCALE

    // 添加循环边界标志
    private var enableLoopBoundary = true

    /**
     * 拖拽范围类型
     */
    enum class DragScopeType {
        AREA,    // 区域拖拽（框选区域）
        WHOLE    // 整体拖拽（整个画布）
    }

    /**
     * 拖拽类型
     */
    enum class DragMode {
        COPY,    // 复制模式
        MOVE,    // 移动模式
        TRANSFORM  // 自由变换模式
    }

    /**
     * 自由变换类型
     */
    enum class TransformType {
        SCALE,      // 缩放变换
        ROTATE      // 旋转变换
    }

    /**
     * 变换控制点
     */
    enum class TransformHandle {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT,
        TOP, BOTTOM, LEFT, RIGHT
    }

    private var transformHandle: TransformHandle? = null
    private var originalTransformBounds: Rect? = null

    // 用于保存拖拽开始时的画布备份（用于取消时恢复）
    private var backupPixels: Array<IntArray>? = null

    // 用于保存原始选区矩形（用于移动时清空原位置）
    private var originalSelectionRect: Rect? = null

    // 用于区分选中的像素（始终是原始选区内的像素，拖拽中不变）
    private var selectedPixels: Array<IntArray>? = null

    // 始终保存用户最初框选的原始像素，变换时用得到
    private var originalSelectedPixels: Array<IntArray>? = null

    // 预览偏移量（相对于原始选区左上角）
    private var previewOffsetX = 0
    private var previewOffsetY = 0

    // 是否有预览待应用（拖拽结束后仍为 true，直到外部调用 apply/cancel）
    private var isPreviewActive = false

    // 选择框绘制相关
    private val selectionPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(10f, 5f), 0f) // 虚线效果
        isAntiAlias = true
        alpha = 255
    }

    // 选中区域填充（预览时半透明）
    private val selectionFillPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.FILL
        isAntiAlias = true
        alpha = 128
    }

    // 预览像素绘制画笔
    private val previewPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.FILL
        isAntiAlias = true
        alpha = 128
    }

    // 框选角标
    private val cornerPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // 基本参数
    private var isSelecting = false
    private var startRow = -1
    private var startCol = -1
    private var endRow = -1
    private var endCol = -1
    private var isDragging = false
    private var dragOffsetX = 0
    private var dragOffsetY = 0

    // 双击检测
    private var lastTapTime: Long = 0
    private val doubleTapInterval = 300L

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
                    if (isValidPosition) {
                        when (dragScopeType) {
                            DragScopeType.WHOLE -> {
                                // 检查是否在有颜色的格子上（非背景色）
                                val isOnColoredPixel = isOnColoredPixel(row, col)
                                if (isOnColoredPixel && (!hasSelection() || !isInSelection(row, col))) {
                                    // 开始整体拖拽
                                    startWholeDrag(row, col)
                                }
                            }

                            DragScopeType.AREA -> {
                                // 在选区内开始拖动
                                if (this.hasSelection() && isInSelection(row, col)) {
                                    this.startDrag(row, col)
                                } else {
                                    // 开始新的选择
                                    this.startSelection(row, col)
                                }
                            }
                        }
                        pixelCanvasView.requestSelfInvalidate()
                        return true
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    if (isValidPosition) {
                        when {
                            this.isSelecting -> {
                                // 更新选择区域
                                this.updateSelection(row, col)
                                pixelCanvasView.requestSelfInvalidate()
                            }

                            this.isDragging -> {
                                // 更新预览位置（不修改画布）
                                updatePreviewPosition(row, col)
                                pixelCanvasView.requestSelfInvalidate()
                            }
                        }
                        return true
                    }
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    when {
                        this.isDragging && isValidPosition -> {
                            // 结束拖拽，但保留预览状态
                            finishDrag()
                            pixelCanvasView.requestSelfInvalidate()
                            return true
                        }
                        // 其他情况（如框选结束）由外部调用 confirmEndSelection 处理
                    }
                }
            }
        }
        return false
    }

    /**
     * 开始整体拖拽
     */
    private fun startWholeDrag(row: Int, col: Int) {
        // 设置整个画布为选区
        startRow = 0
        startCol = 0
        endRow = pixelCanvasView.getRow() - 1
        endCol = pixelCanvasView.getCols() - 1

        // 保存原始选区矩形
        originalSelectionRect = getSelectionBounds()

        // 获取整个画布的像素作为选区
        selectedPixels = pixelCanvasView.getPixelColors().deepCopy()

        // 备份当前画布（用于取消时恢复）
        backupPixels = pixelCanvasView.getPixelColors().deepCopy()

        // 设置拖拽偏移量（基于鼠标位置）
        dragOffsetX = col
        dragOffsetY = row

        // 初始化预览偏移
        previewOffsetX = dragOffsetX
        previewOffsetY = dragOffsetY

        // 立即更新选区边界到预览位置
        updateSelectionBoundsFromPreview()

        isDragging = true
        isPreviewActive = true

        Log.d(TAG, "Started whole drag at ($row, $col), preview offset ($previewOffsetX, $previewOffsetY)")
    }

    /**
     * 开始进入选择
     */
    fun startSelection(row: Int, col: Int) {
        // 如果有未完成的预览，先取消
        if (isPreviewActive) {
            cancelDrag()
        }

        isSelecting = true
        isDragging = false
        startRow = row
        startCol = col
        endRow = row
        endCol = col

        // 在复制模式下，保存原始画布备份（用于取消）
        if (dragMode == DragMode.COPY) {
            backupPixels = pixelCanvasView.getPixelColors().deepCopy()
        }

        Log.d(TAG, "Started selection at ($row, $col)")
    }

    /**
     * 根据末尾行和列更新
     */
    fun updateSelection(row: Int, col: Int) {
        endRow = row
        endCol = col
    }

    /**
     * 开始拖拽（区域拖拽时调用）
     */
    fun startDrag(row: Int, col: Int) {
        // 如果还没有 selectedPixels，立即生成它
        if (selectedPixels == null) {
            val currentPixels = pixelCanvasView.getPixelColors()
            selectedPixels = this.getSelectedPixels(currentPixels)
        }

        // 确保有选中的像素数据
        if (selectedPixels == null) {
            Log.e(TAG, "Cannot start drag: failed to generate selectedPixels")
            return
        }

        // 保存原始选区矩形
        originalSelectionRect = getSelectionBounds()

        // 备份当前画布（用于取消时恢复）
        backupPixels = pixelCanvasView.getPixelColors().deepCopy()

        val bounds = originalSelectionRect!!
        dragOffsetX = col - bounds.left
        dragOffsetY = row - bounds.top

        // 初始化预览偏移
        previewOffsetX = dragOffsetX
        previewOffsetY = dragOffsetY

        // 立即更新选区边界到预览位置
        updateSelectionBoundsFromPreview()

        // 在变换模式下，检查是否点击在控制点上
        if (dragMode == DragMode.TRANSFORM) {
            val handle = getTransformHandleAt(row, col)
            if (handle != null) {
                transformHandle = handle
                originalTransformBounds = getSelectionBounds()
                Log.d(TAG, "Started transform drag with handle: $handle")
            }
        }

        isDragging = true
        isPreviewActive = true

        Log.d(TAG, "Started drag from ($row, $col), offset=($dragOffsetX, $dragOffsetY), preview offset set")
    }

    /**
     * 更新预览位置（根据当前鼠标位置）
     */
    private fun updatePreviewPosition(row: Int, col: Int) {
        val originalBounds = originalSelectionRect ?: return

        // 计算新的预览偏移
        previewOffsetX = col - originalBounds.left
        previewOffsetY = row - originalBounds.top

        // 更新选区边界以匹配预览位置
        updateSelectionBoundsFromPreview()
    }

    /**
     * 根据预览偏移更新选区边界
     */
    private fun updateSelectionBoundsFromPreview() {
        val originalBounds = originalSelectionRect ?: return
        val rows = originalBounds.height() + 1
        val cols = originalBounds.width() + 1

        startRow = originalBounds.top + previewOffsetY
        startCol = originalBounds.left + previewOffsetX
        endRow = startRow + rows - 1
        endCol = startCol + cols - 1
    }

    /**
     * 结束拖拽（仅停止拖动，保留预览）
     */
    private fun finishDrag() {
        isDragging = false
        // isPreviewActive 保持 true，预览仍存在
        Log.d(TAG, "Drag finished, preview active at offset ($previewOffsetX, $previewOffsetY)")
    }

    /**
     * 外部调用：应用当前预览到画布
     */
    fun applyDrag() {
        if (!isPreviewActive) {
            Log.w(TAG, "applyDrag called but no preview active")
            return
        }

        val selected = selectedPixels ?: return
        val originalBounds = originalSelectionRect ?: return
        val currentBounds = getSelectionBounds()

        when (dragMode) {
            DragMode.COPY -> {
                // 复制模式：恢复备份，在目标位置绘制选中像素
                backupPixels?.let { pixelCanvasView.setPixelColors(it) }
                drawPixelsAt(currentBounds, selected)
            }

            DragMode.MOVE -> {
                // 移动模式：恢复备份，在目标位置绘制选中像素，并清空原位置
                backupPixels?.let { pixelCanvasView.setPixelColors(it) }
                drawPixelsAt(currentBounds, selected)
                clearArea(originalBounds) // 原位置清空为背景色
            }

            DragMode.TRANSFORM -> {
                // 变换模式：应用变换
                applyTransformInternal(currentBounds, selected)
            }
        }

        // 保存画布状态
        pixelCanvasView.savePixelState()

        // 更新 selectedPixels 为当前选区内的像素（选区已移动/变换）
        selectedPixels = getSelectedPixels(pixelCanvasView.getPixelColors())

        // 清除预览状态
        clearPreviewState()

        // 通知监听器
        mActionListener?.onPixelsMoved()

        pixelCanvasView.requestSelfInvalidate()
        Log.d(TAG, "Drag applied")
    }

    /**
     * 外部调用：取消当前预览，恢复到拖拽前状态
     */
    fun cancelDrag() {
        if (!isPreviewActive) {
            Log.w(TAG, "cancelDrag called but no preview active")
            return
        }

        // 恢复备份
        backupPixels?.let { pixelCanvasView.setPixelColors(it) }

        // 恢复选区为原始选区
        val originalBounds = originalSelectionRect ?: return
        startRow = originalBounds.top
        startCol = originalBounds.left
        endRow = originalBounds.bottom
        endCol = originalBounds.right

        // 清除预览状态
        clearPreviewState()

        pixelCanvasView.requestSelfInvalidate()
        Log.d(TAG, "Drag cancelled")
    }

    /**
     * 清除预览相关状态
     */
    private fun clearPreviewState() {
        isPreviewActive = false
        isDragging = false
        backupPixels = null
        originalSelectionRect = null
        previewOffsetX = 0
        previewOffsetY = 0
        transformHandle = null
        originalTransformBounds = null
    }

    /**
     * 在指定矩形内绘制像素数组（处理循环边界）
     */
    private fun drawPixelsAt(bounds: Rect, pixels: Array<IntArray>) {
        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()
        val selectedRows = bounds.height() + 1
        val selectedCols = bounds.width() + 1

        for (r in 0 until selectedRows) {
            for (c in 0 until selectedCols) {
                val targetRow = bounds.top + r
                val targetCol = bounds.left + c
                val pixelIndex = r * selectedCols + c

                if (pixelIndex < pixels.size) {
                    val (adjustedRow, adjustedCol) = getLoopAdjustedPosition(targetRow, targetCol)
                    if (adjustedRow in 0 until rows && adjustedCol in 0 until cols) {
                        val colorArray = pixels[pixelIndex]
                        if (colorArray.size >= 3) {
                            val color = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                            pixelCanvasView.setPixelColor(adjustedRow, adjustedCol, color)
                        }
                    }
                }
            }
        }
    }

    /**
     * 将指定矩形区域清空为背景色
     */
    private fun clearArea(bounds: Rect) {
        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()
        val bgColor = getGridBgColor()
        val bgRed = Color.red(bgColor)
        val bgGreen = Color.green(bgColor)
        val bgBlue = Color.blue(bgColor)

        for (r in bounds.top..bounds.bottom) {
            for (c in bounds.left..bounds.right) {
                val (adjustedRow, adjustedCol) = getLoopAdjustedPosition(r, c)
                if (adjustedRow in 0 until rows && adjustedCol in 0 until cols) {
                    pixelCanvasView.setPixelColor(adjustedRow, adjustedCol, bgColor)
                }
            }
        }
    }

    /**
     * 变换模式的内部应用
     */
    private fun applyTransformInternal(newBounds: Rect, selected: Array<IntArray>) {
        val originalBounds = originalTransformBounds ?: return
        val originalSelected = originalSelectedPixels ?: return
        val originalWidth = originalBounds.width() + 1
        val originalHeight = originalBounds.height() + 1
        val newWidth = newBounds.width() + 1
        val newHeight = newBounds.height() + 1

        val safeWidth = newWidth.coerceAtLeast(1)
        val safeHeight = newHeight.coerceAtLeast(1)

        val backgroundColor = getGridBgColor()
        val bgRed = Color.red(backgroundColor)
        val bgGreen = Color.green(backgroundColor)
        val bgBlue = Color.blue(backgroundColor)

        val transformed = Array(safeHeight * safeWidth) { intArrayOf(bgRed, bgGreen, bgBlue) }

        for (newRow in 0 until safeHeight) {
            for (newCol in 0 until safeWidth) {
                val newIndex = newRow * safeWidth + newCol

                val originalRow = (newRow * originalHeight / safeHeight.toFloat())
                    .toInt()
                    .coerceIn(0, originalHeight - 1)

                val originalCol = (newCol * originalWidth / safeWidth.toFloat())
                    .toInt()
                    .coerceIn(0, originalWidth - 1)

                val originalIndex = originalRow * originalWidth + originalCol
                if (originalIndex < originalSelected.size) {
                    transformed[newIndex] = originalSelected[originalIndex].copyOf()
                }
            }
        }

        // 恢复备份（如果有）并绘制变换后的像素
        backupPixels?.let { pixelCanvasView.setPixelColors(it) }
        drawPixelsAt(newBounds, transformed)

        // 更新 selectedPixels 为变换后的像素
        selectedPixels = transformed
        // 更新选区边界为新的边界
        updateSelectionBounds(newBounds)
    }

    /**
     * 根据选框更新选择区域边界，适合自由变换
     */
    fun updateSelectionBounds(newBounds: Rect) {
        startRow = newBounds.top
        startCol = newBounds.left
        endRow = newBounds.bottom
        endCol = newBounds.right
    }

    /**
     * 获取循环调整后的位置（实现循环边界）
     */
    private fun getLoopAdjustedPosition(row: Int, col: Int): Pair<Int, Int> {
        if (!enableLoopBoundary) {
            return Pair(row, col)
        }

        val totalRows = pixelCanvasView.getRow()
        val totalCols = pixelCanvasView.getCols()

        var adjustedRow = row
        var adjustedCol = col

        if (adjustedCol < 0) {
            adjustedCol = totalCols + (adjustedCol % totalCols)
        } else if (adjustedCol >= totalCols) {
            adjustedCol %= totalCols
        }

        if (adjustedRow < 0) {
            adjustedRow = totalRows + (adjustedRow % totalRows)
        } else if (adjustedRow >= totalRows) {
            adjustedRow %= totalRows
        }

        adjustedRow = adjustedRow.coerceIn(0, totalRows - 1)
        adjustedCol = adjustedCol.coerceIn(0, totalCols - 1)

        return Pair(adjustedRow, adjustedCol)
    }

    /**
     * 绘制选择框和预览像素
     */
    override fun drawSelection(canvas: Canvas) {
        if (!hasSelection() && !isPreviewActive) return

        val bounds = getSelectionBounds()
        val cellWidth = pixelCanvasView.getCellWidth()
        val cellHeight = pixelCanvasView.getCellHeight()

        if (cellWidth <= 0f || cellHeight <= 0f) return

        val left = bounds.left * cellWidth
        val top = bounds.top * cellHeight
        val right = (bounds.right + 1) * cellWidth
        val bottom = (bounds.bottom + 1) * cellHeight

        // 绘制半透明填充（如果处于预览状态，使用预览画笔）
        val fillPaint = if (isPreviewActive) selectionFillPaint else selectionFillPaint
        canvas.drawRect(left, top, right, bottom, fillPaint)

        // 绘制虚线边框
        canvas.drawRect(left, top, right, bottom, selectionPaint)

        // 绘制角标
        drawSelectionCorners(canvas, left, top, right, bottom)

        // 如果有预览，绘制预览像素（半透明）
        if (isPreviewActive && selectedPixels != null) {
            drawPreviewPixels(canvas, bounds, cellWidth, cellHeight)
        }

        // 在变换模式下绘制控制点
        if (dragMode == DragMode.TRANSFORM && hasSelection() && !isDragging) {
            drawTransformHandles(canvas, left, top, right, bottom)
        }
    }

    /**
     * 绘制预览像素（半透明）
     */
    private fun drawPreviewPixels(canvas: Canvas, bounds: Rect, cellWidth: Float, cellHeight: Float) {
        val selected = selectedPixels ?: return
        val rows = bounds.height() + 1
        val cols = bounds.width() + 1
        val bgColor = getGridBgColor()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val targetRow = bounds.top + r
                val targetCol = bounds.left + c
                val pixelIndex = r * cols + c

                if (pixelIndex < selected.size) {
                    val (adjustedRow, adjustedCol) = getLoopAdjustedPosition(targetRow, targetCol)
                    // 计算屏幕坐标
                    val left = adjustedCol * cellWidth
                    val top = adjustedRow * cellHeight
                    val right = left + cellWidth
                    val bottom = top + cellHeight

                    val colorArray = selected[pixelIndex]
                    if (colorArray.size >= 3) {
                        val color = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                        // 如果不是背景色，绘制半透明预览
                        if (!isBackgroundColor(color, bgColor)) {
                            previewPaint.color = color
                            previewPaint.alpha = 128
                            canvas.drawRect(left, top, right, bottom, previewPaint)
                        }
                    }
                }
            }
        }
    }

    /**
     * 绘制选择框角标
     */
    private fun drawSelectionCorners(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val cornerSize = 12f
        canvas.drawRect(left - 2, top - 2, left + cornerSize, top + 2, cornerPaint)
        canvas.drawRect(left - 2, top - 2, left + 2, top + cornerSize, cornerPaint)
        canvas.drawRect(right - cornerSize, top - 2, right + 2, top + 2, cornerPaint)
        canvas.drawRect(right - 2, top - 2, right + 2, top + cornerSize, cornerPaint)
        canvas.drawRect(left - 2, bottom - 2, left + cornerSize, bottom + 2, cornerPaint)
        canvas.drawRect(left - 2, bottom - cornerSize, left + 2, bottom + 2, cornerPaint)
        canvas.drawRect(right - cornerSize, bottom - 2, right + 2, bottom + 2, cornerPaint)
        canvas.drawRect(right - 2, bottom - cornerSize, right + 2, bottom + 2, cornerPaint)
    }

    /**
     * 绘制变换控制点
     */
    private fun drawTransformHandles(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val handleSize = 24f
        drawTransformHandle(canvas, left, top, handleSize, Color.BLUE)
        drawTransformHandle(canvas, right, top, handleSize, Color.BLUE)
        drawTransformHandle(canvas, left, bottom, handleSize, Color.BLUE)
        drawTransformHandle(canvas, right, bottom, handleSize, Color.BLUE)
    }

    private fun drawTransformHandle(canvas: Canvas, x: Float, y: Float, size: Float, color: Int) {
        val halfSize = size / 2
        val handlePaint = Paint().apply {
            this.color = color
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val strokePaint = Paint().apply {
            this.color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }
        canvas.drawRect(x - halfSize, y - halfSize, x + halfSize, y + halfSize, handlePaint)
        canvas.drawRect(x - halfSize, y - halfSize, x + halfSize, y + halfSize, strokePaint)
    }

    /**
     * 检查是否点击在变换控制点上
     */
    private fun getTransformHandleAt(row: Int, col: Int): TransformHandle? {
        if (!hasSelection()) return null
        val bounds = getSelectionBounds()
        val handleSize = 1
        return when {
            row in bounds.top..(bounds.top + handleSize) && col in bounds.left..(bounds.left + handleSize) -> TransformHandle.TOP_LEFT
            row in bounds.top..(bounds.top + handleSize) && col in (bounds.right - handleSize)..bounds.right -> TransformHandle.TOP_RIGHT
            row in (bounds.bottom - handleSize)..bounds.bottom && col in bounds.left..(bounds.left + handleSize) -> TransformHandle.BOTTOM_LEFT
            row in (bounds.bottom - handleSize)..bounds.bottom && col in (bounds.right - handleSize)..bounds.right -> TransformHandle.BOTTOM_RIGHT
            else -> null
        }
    }

    //******************************************************辅助方法****************************************//

    /**
     * 检查是否在有颜色（非背景色）的格子上
     */
    private fun isOnColoredPixel(row: Int, col: Int): Boolean {
        if (row !in 0 until pixelCanvasView.getRow() || col !in 0 until pixelCanvasView.getCols()) return false
        val pixelColor = pixelCanvasView.getPixelColor(row, col)
        val backgroundColor = getGridBgColor()
        return !isBackgroundColor(pixelColor, backgroundColor)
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
     * 获取选中的像素数组
     */
    fun getSelectedPixels(pixelColors: Array<IntArray>): Array<IntArray>? {
        if (!hasSelection()) return null
        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()
        val startRow = min(this.startRow, this.endRow)
        val endRow = max(this.startRow, this.endRow)
        val startCol = min(this.startCol, this.endCol)
        val endCol = max(this.startCol, this.endCol)

        val selectedRows = endRow - startRow + 1
        val selectedCols = endCol - startCol + 1
        val totalSelected = selectedRows * selectedCols

        return Array(totalSelected) { index ->
            val r = index / selectedCols
            val c = index % selectedCols
            val sourceRow = startRow + r
            val sourceCol = startCol + c
            val sourceIndex = sourceRow * cols + sourceCol

            if (sourceIndex < pixelColors.size) {
                pixelColors[sourceIndex].copyOf()
            } else {
                val backgroundColor = getGridBgColor()
                intArrayOf(Color.red(backgroundColor), Color.green(backgroundColor), Color.blue(backgroundColor))
            }
        }
    }

    /**
     * 获取没有选中的像素（返回背景色填充的数组，仅用于特定场景）
     */
    fun getUnSelectedPixels(pixelColors: Array<IntArray>): Array<IntArray>? {
        if (!hasSelection()) {
            return Array(pixelColors.size) { pixelColors[it].copyOf() }
        }
        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()
        val backgroundColor = getGridBgColor()
        val bgRed = Color.red(backgroundColor)
        val bgGreen = Color.green(backgroundColor)
        val bgBlue = Color.blue(backgroundColor)

        val result = Array(pixelColors.size) { pixelColors[it].copyOf() }
        val startRow = min(this.startRow, this.endRow)
        val endRow = max(this.startRow, this.endRow)
        val startCol = min(this.startCol, this.endCol)
        val endCol = max(this.startCol, this.endCol)

        for (row in startRow..endRow) {
            for (col in startCol..endCol) {
                val index = row * cols + col
                if (index < result.size) {
                    result[index] = intArrayOf(bgRed, bgGreen, bgBlue)
                }
            }
        }
        return result
    }

    /**
     * 获取空白画布（所有像素都是背景色）
     */
    fun getBlankCanvas(): Array<IntArray> {
        val totalRows = pixelCanvasView.getRow()
        val totalCols = pixelCanvasView.getCols()
        val totalPixels = totalRows * totalCols
        val backgroundColor = getGridBgColor()
        val bgRed = Color.red(backgroundColor)
        val bgGreen = Color.green(backgroundColor)
        val bgBlue = Color.blue(backgroundColor)

        return Array(totalPixels) { intArrayOf(bgRed, bgGreen, bgBlue) }
    }

    /**
     * 检查颜色是否是背景色
     */
    private fun isBackgroundColor(color: Int, backgroundColor: Int): Boolean {
        return Color.red(color) == Color.red(backgroundColor)
                && Color.green(color) == Color.green(backgroundColor)
                && Color.blue(color) == Color.blue(backgroundColor)
                && Color.alpha(color) == Color.alpha(backgroundColor)
    }

    /**
     * 检测双击
     */
    private fun isDoubleTap(): Boolean {
        val currentTime = System.currentTimeMillis()
        val isDoubleTap = currentTime - lastTapTime < doubleTapInterval
        lastTapTime = currentTime
        return isDoubleTap
    }

    //******************************************************对外接口****************************************//

    override fun setLoopBoundaryEnabled(enabled: Boolean) {
        enableLoopBoundary = enabled
    }

    override fun isLoopBoundaryEnabled(): Boolean = enableLoopBoundary

    override fun setDragMode(mode: DragMode) {
        this.dragMode = mode
    }

    override fun getDragMode(): DragMode = dragMode

    override fun setDragScopeType(type: DragScopeType) {
        this.dragScopeType = type
        if (dragScopeType == DragScopeType.WHOLE) {
            isSelecting = false
            pixelCanvasView.requestSelfInvalidate()
        }
    }

    override fun getDragScopeType(): DragScopeType = dragScopeType

    override fun setSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
        pixelCanvasView.setTouchDrawEnable(!enabled)
        if (!enabled) {
            this.clear()
            selectedPixels = null
        }
        pixelCanvasView.requestSelfInvalidate()
    }

    override fun isInSelectionMode(): Boolean = isSelectionMode

    override fun clearSelection() {
        clearPreviewState()
        this.clear()
        selectedPixels = null
        originalSelectedPixels = null
        pixelCanvasView.requestSelfInvalidate()
    }

    override fun getGridBgColor(): Int = pixelCanvasView.getGridBgColor()

    /**
     * 外部调用的结束框选方法
     */
    fun confirmEndSelection() {
        if (isSelecting) {
            endSelection()
            pixelCanvasView.requestSelfInvalidate()
        }
    }

    /**
     * 外部调用的取消框选方法
     */
    fun cancelSelection() {
        if (isSelecting) {
            clear()
            pixelCanvasView.requestSelfInvalidate()
        }
    }

    /**
     * 结束选中（生成 selectedPixels）
     */
    fun endSelection() {
        if (!isSelecting) return
        isSelecting = false

        // 确保 start 在左上角，end 在右下角
        val (top, bottom) = if (startRow <= endRow) startRow to endRow else endRow to startRow
        val (left, right) = if (startCol <= endCol) startCol to endCol else endCol to startCol
        startRow = top
        startCol = left
        endRow = bottom
        endCol = right

        val currentPixels = pixelCanvasView.getPixelColors()
        selectedPixels = this.getSelectedPixels(currentPixels)

        if (dragMode == DragMode.TRANSFORM) {
            originalSelectedPixels = getSelectedPixels(currentPixels)
        }

        Log.d(TAG, "Ended selection, final bounds: ${getSelectionBounds()}")
    }

    fun hasSelection(): Boolean {
        return startRow >= 0 && startCol >= 0 && endRow >= 0 && endCol >= 0 && (startRow != endRow || startCol != endCol)
    }

    fun getSelectionBounds(): Rect {
        return Rect(
            min(startCol, endCol),
            min(startRow, endRow),
            max(startCol, endCol),
            max(startRow, endRow)
        )
    }

    fun getSelectionState(): SelectionState {
        return SelectionState(
            isSelecting = isSelecting,
            isDragging = isDragging,
            hasSelection = hasSelection(),
            bounds = getSelectionBounds(),
            startRow = startRow,
            startCol = startCol,
            endRow = endRow,
            endCol = endCol,
            isPreviewActive = isPreviewActive
        )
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
    }

    fun setActionListener(listener: ActionListener) {
        mActionListener = listener
    }

    interface ActionListener {
        fun onPixelsMoved()
    }

    data class SelectionState(
        val isSelecting: Boolean,
        val isDragging: Boolean,
        val hasSelection: Boolean,
        val bounds: Rect,
        val startRow: Int,
        val startCol: Int,
        val endRow: Int,
        val endCol: Int,
        val isPreviewActive: Boolean
    )
}