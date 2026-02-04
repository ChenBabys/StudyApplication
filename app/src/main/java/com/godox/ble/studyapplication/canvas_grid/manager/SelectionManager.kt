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
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * 选择区域管理类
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
        MOVE,     // 移动模式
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

    // 用于保存原始画布状态的备份
    private var originalPixels: Array<IntArray>? = null

    // 用于区分选中的像素
    private var selectedPixels: Array<IntArray>? = null

    // 始终保存用户最初框选的原始像素，变换时用得到
    private var originalSelectedPixels: Array<IntArray>? = null


    // 上一帧，用了setPixelColors方法了，是一个整体填充的刷新，也就用不到保留上一帧来清除了，这个性能消耗不小
    // private var previousDragBounds: Rect? = null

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
    private var isSelecting = false
    private var startRow = -1
    private var startCol = -1
    private var endRow = -1
    private var endCol = -1
    private var isDragging = false
    private var dragOffsetX = 0
    private var dragOffsetY = 0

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
                    // 检查是否是双击取消选择.移除自动结束的方法
                    // if (isDoubleTap() && this.hasSelection()) {
                    //     clearSelection()
                    //     return true
                    // }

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
                                if (this.hasSelection() && isInSelectionBeforeDrag(row, col)) {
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
                                // 立即重绘，确保跟手
                                pixelCanvasView.requestSelfInvalidate()
                            }

                            this.isDragging -> {
                                // 更新拖动位置
                                handleDragMoveImmediate(row, col)
                                pixelCanvasView.requestSelfInvalidate()
                            }
                        }
                        return true
                    }
                }


                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    when {
                        // 移除自动结束框选的逻辑
                        //  this.isSelecting && isValidPosition -> {
                        //      this.endSelection() // 结束选择
                        //      pixelCanvasView.requestSelfInvalidate()
                        //      return true
                        //  }

                        // this.isDragging && isValidPosition -> {
                        //     // 拖拽结束，保持选择状态
                        //     handleDragEndImmediate(row, col)
                        //     // 不清理选择状态，保持框选
                        //     this.isDragging = false
                        //     pixelCanvasView.requestSelfInvalidate()
                        //     return true
                        // }

                        // 移除自动结束框选的逻辑
                        // this.isSelecting -> {
                        //     // 如果移动过程中超出边界，也结束选择
                        //     this.endSelection()
                        //     pixelCanvasView.requestSelfInvalidate()
                        //     return true
                        // }
                    }
                }
            }
        }
        return false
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
        applyImmediate(newStartRow, newStartCol, selected)

        when (dragMode) {
            DragMode.COPY, DragMode.MOVE -> {
                // 复制和移动模式使用原有逻辑
                applyImmediate(newStartRow, newStartCol, selected)
            }

            DragMode.TRANSFORM -> {
                // 变换模式应用缩放
                applyTransformImmediate(newStartRow, newStartCol, selected)
            }
        }

        //  最后保存当前拖拽位置，用于下次清除
        // previousDragBounds = this.getSelectionBounds()
    }

    /**
     * 立即应用效果
     */
    private fun applyImmediate(newStartRow: Int, newStartCol: Int, selected: Array<IntArray>) {
        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()

        // 在复制模式下，先恢复到原始画布状态，
        // setPixelColors调用了，都不用再处理clearPreviousDragPosition了
        originalPixels?.let { backup ->
            pixelCanvasView.setPixelColors(backup)
        }

        // 计算选区尺寸
        val startRow = min(this.startRow, this.endRow)
        val endRow = max(this.startRow, this.endRow)
        val startCol = min(this.startCol, this.endCol)
        val endCol = max(this.startCol, this.endCol)

        val selectedRows = endRow - startRow + 1
        val selectedCols = endCol - startCol + 1

        // 在新位置绘制像素
        for (r in 0 until selectedRows) {
            for (c in 0 until selectedCols) {
                val startRowIndex = newStartRow + r
                val startColIndex = newStartCol + c
                val selectedIndex = r * selectedCols + c

                // 使用循环边界计算目标位置
                val (targetRow, targetCol) = getLoopAdjustedPosition(startRowIndex, startColIndex)

                if (targetRow in 0 until rows && targetCol in 0 until cols) {
                    val targetIndex = targetRow * cols + targetCol
                    if (selectedIndex < selected.size) {
                        val selectedColor = selected[selectedIndex]
                        if (selectedColor.size >= 3) {
                            val currentTargetColor = pixelCanvasView.getPixelColor(targetRow, targetCol)
                            val currentColorArray = intArrayOf(
                                Color.red(currentTargetColor),
                                Color.green(currentTargetColor),
                                Color.blue(currentTargetColor)
                            )

                            val currentColor = if (currentColorArray.size >= 3) {
                                Color.rgb(
                                    currentColorArray[0],
                                    currentColorArray[1],
                                    currentColorArray[2]
                                )
                            } else {
                                getGridBgColor()
                            }

                            val finalColor = blendPixelColors(selectedColor, currentColor)
                            pixelCanvasView.setPixelColor(targetRow, targetCol, finalColor)
                        }
                    }
                }
            }
        }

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

        // 水平循环
        if (adjustedCol < 0) {
            adjustedCol = totalCols + (adjustedCol % totalCols)
        } else if (adjustedCol >= totalCols) {
            adjustedCol %= totalCols
        }

        // 垂直循环
        if (adjustedRow < 0) {
            adjustedRow = totalRows + (adjustedRow % totalRows)
        } else if (adjustedRow >= totalRows) {
            adjustedRow %= totalRows
        }

        // 确保在有效范围内
        adjustedRow = adjustedRow.coerceIn(0, totalRows - 1)
        adjustedCol = adjustedCol.coerceIn(0, totalCols - 1)

        return Pair(adjustedRow, adjustedCol)
    }


    /**
     * 应用变换效果
     */
    private fun applyTransformImmediate(newStartRow: Int, newStartCol: Int, selected: Array<IntArray>) {
        val handle = transformHandle ?: return
        val originalBounds = originalTransformBounds ?: return
        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()

        // 计算选区尺寸
        val startRow = min(this.startRow, this.endRow)
        val endRow = max(this.startRow, this.endRow)
        val startCol = min(this.startCol, this.endCol)
        val endCol = max(this.startCol, this.endCol)

        val selectedRows = endRow - startRow + 1
        val selectedCols = endCol - startCol + 1

        // 计算新的边界
        val newBounds = calculateScaleBounds(originalBounds, handle, newStartRow + dragOffsetY, newStartCol + dragOffsetX)

        // 应用缩放变换
        applyScaleTransform(newBounds, selected, selectedRows, selectedCols)
    }

    /**
     * 处理拖动结束
     */
    private fun handleDragEndImmediate(row: Int, col: Int) {
        pixelCanvasView.savePixelState()

        // 保存拖拽前的选框尺寸（用于后续计算）
       // val boundsBeforeDrag = getSelectionBounds()
       // val originalWidth = boundsBeforeDrag.width() + 1
       // val originalHeight = boundsBeforeDrag.height() + 1

        val newStartRow = row - this.dragOffsetY
        val newStartCol = col - this.dragOffsetX

        // 应用最终位置（与实时拖拽逻辑相同）
        applyDragImmediate(newStartRow, newStartCol)

        // 如果是变换模式，需要特殊处理
        when {
            dragScopeType == DragScopeType.WHOLE && dragMode != DragMode.TRANSFORM -> {
                // 如果是整体拖拽，结束后清除选区,注意自由变换不能走这，正常走下面去
                clearSelection()
            }

            else -> {
                // 区域拖拽：更新选择区域为最终位置
                val selected = selectedPixels ?: return
                val rows = selected.size
                val cols = if (rows > 0) selected[0].size else 0

                this.startRow = newStartRow
                this.startCol = newStartCol
                this.endRow = newStartRow + rows - 1
                this.endCol = newStartCol + cols - 1

                // 使用循环调整后的位置更新选择区域(TODO 先看看要不要调整startRow和endRow之类的四个参数,大概率不用的，这样会导致框选框位置跳变不合理)
                // val (adjustedStartRow, adjustedStartCol) = getLoopAdjustedPosition(newStartRow, newStartCol)
                // val (adjustedEndRow, adjustedEndCol) = getLoopAdjustedPosition(newStartRow + rows - 1, newStartCol + cols - 1)
                //
                // this.startRow = adjustedStartRow
                // this.startCol = adjustedStartCol
                // this.endRow = adjustedEndRow
                // this.endCol = adjustedEndCol
            }
        }

        mActionListener?.onPixelsMoved()
    }


    /**
     * 像素颜色混合逻辑
     * 如果选中像素不是背景色，则使用选中像素；否则保持目标位置的原像素
     */
    private fun blendPixelColors(selectedColorArray: IntArray, currentColor: Int): Int {
        val backgroundColor = getGridBgColor()

        // 将选中像素数组转换为颜色值
        val selectedColor = if (selectedColorArray.size >= 3) {
            Color.rgb(
                selectedColorArray[0],
                selectedColorArray[1],
                selectedColorArray[2]
            )
        } else {
            backgroundColor
        }

        // 检查选中像素是否是背景色
        val isSelectedBackground = isBackgroundColor(selectedColor, backgroundColor)

        return if (isSelectedBackground) {
            // 如果选中像素是背景色，保持目标位置的原像素
            currentColor
        } else {
            // TODO 暂时不考虑颜色混合变色，先保留原选中色

            // 如果选中像素不是背景色，使用选中像素（可以考虑alpha混合）
            //if (Color.alpha(selectedColor) < 255) {
            //    // 如果选中像素有透明度，进行alpha混合
            //    blendColorsWithAlpha(selectedColor, currentColor)

            //} else {

            // 完全不透明，直接使用选中像素
            selectedColor

            //}
        }
    }

    /**
     * 检查像素数组是否是背景色
     */
    private fun isBackgroundColorArray(colorArray: IntArray, backgroundColor: Int): Boolean {
        if (colorArray.size < 3) return true

        val color = if (colorArray.size >= 3) {
            Color.rgb(
                colorArray[0],
                colorArray[1],
                colorArray[2]
            )
        } else {
            backgroundColor
        }

        return isBackgroundColor(color, backgroundColor)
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
     * 带alpha通道的颜色混合
     */
    private fun blendColorsWithAlpha(foreground: Int, background: Int): Int {
        val alpha = Color.alpha(foreground) / 255.0f
        val inverseAlpha = 1.0f - alpha

        val r = (Color.red(foreground) * alpha + Color.red(background) * inverseAlpha).toInt()
        val g = (Color.green(foreground) * alpha + Color.green(background) * inverseAlpha).toInt()
        val b = (Color.blue(foreground) * alpha + Color.blue(background) * inverseAlpha).toInt()
        // val a = (Color.alpha(foreground) * alpha + Color.alpha(background) * inverseAlpha).toInt()

        return Color.rgb(r, g, b)
    }

    /**
     * 设置是否启用循环边界
     */
    override fun setLoopBoundaryEnabled(enabled: Boolean) {
        enableLoopBoundary = enabled
        Log.d(TAG, "Loop boundary enabled: $enabled")
    }

    /**
     * 获取循环边界启用状态
     */
    override fun isLoopBoundaryEnabled(): Boolean {
        return enableLoopBoundary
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
     * 设置拖拽类型
     */
    override fun setDragScopeType(type: DragScopeType) {
        this.dragScopeType = type

        // 若是整体了，则不存在框选了
        if (dragScopeType == DragScopeType.WHOLE) {
            isSelecting = false
            pixelCanvasView.requestSelfInvalidate()
        }

        Log.d(TAG, "Drag type set to: $type")
    }

    /**
     * 获取拖拽类型
     */
    override fun getDragScopeType(): DragScopeType {
        return dragScopeType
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

        // val fillPaint = if (isDragging) {
        //     dragPaint
        // } else {
        //     selectionFillPaint
        // }
        // 绘制半透明填充
        // canvas.drawRect(left, top, right, bottom, fillPaint)

        // 绘制虚线边框
        canvas.drawRect(left, top, right, bottom, selectionPaint)

        // 绘制角标（增强视觉效果）,四个角要好看些
        drawSelectionCorners(canvas, left, top, right, bottom)

        // 在变换模式下绘制控制点
        if (dragMode == DragMode.TRANSFORM && hasSelection() && !isDragging) {
            drawTransformHandles(canvas, left, top, right, bottom)
        }

        Log.d(TAG, "绘制选框完成 drawing selection at: ($left, $top, $right, $bottom)")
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

    private fun calculateScaleBounds(original: Rect, handle: TransformHandle, currentRow: Int, currentCol: Int): Rect {
        return when (handle) {
            TransformHandle.TOP_LEFT -> Rect(currentCol, currentRow, original.right, original.bottom)
            TransformHandle.TOP_RIGHT -> Rect(original.left, currentRow, currentCol, original.bottom)
            TransformHandle.BOTTOM_LEFT -> Rect(currentCol, original.top, original.right, currentRow)
            TransformHandle.BOTTOM_RIGHT -> Rect(original.left, original.top, currentCol, currentRow)
            else -> original
        }.normalize()
    }

    /**
     * 原始方法
     * 始终使用originalSelectedPixels来处理，而非selectedPixels
     */
    private fun applyScaleTransform(newBounds: Rect, selected: Array<IntArray>, originalRows: Int, originalCols: Int) {
        val originalSelected = originalSelectedPixels ?: return
        val originalBounds = originalTransformBounds ?: return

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

                val originalIndex = originalRow * originalCols + originalCol
                if (originalIndex < originalSelected.size) {
                    transformed[newIndex] = originalSelected[originalIndex].copyOf()
                }
            }
        }

        applyTransformToCanvas(newBounds, transformed, safeRows = safeHeight, safeCols = safeWidth)
        updateSelectionBounds(newBounds)
        selectedPixels = transformed
    }

    /**
     * 双线性插值采样像素（抗锯齿，防止缩放失真）
     */
    private fun bilinearSample(
        pixels: Array<Array<IntArray>>,
        row: Float,
        col: Float,
        bgColor: Int
    ): IntArray {
        val h = pixels.size
        val w = if (h > 0) pixels[0].size else 0
        if (w == 0 || h == 0) return intArrayOf(Color.red(bgColor), Color.green(bgColor), Color.blue(bgColor))

        val rowFloor = row.toInt().coerceIn(0, h - 1)
        val colFloor = col.toInt().coerceIn(0, w - 1)
        val rowCeil = min(rowFloor + 1, h - 1)
        val colCeil = min(colFloor + 1, w - 1)

        val t = row - floor(row).toFloat()
        val s = col - floor(col).toFloat()

        fun getColor(r: Int, c: Int): FloatArray {
            val p = pixels[r][c]
            return floatArrayOf(p[0] / 255f, p[1] / 255f, p[2] / 255f)
        }

        val c00 = getColor(rowFloor, colFloor)
        val c10 = getColor(rowCeil, colFloor)
        val c01 = getColor(rowFloor, colCeil)
        val c11 = getColor(rowCeil, colCeil)

        val r = lerp(lerp(c00[0], c10[0], t), lerp(c01[0], c11[0], t), s)
        val g = lerp(lerp(c00[1], c10[1], t), lerp(c01[1], c11[1], t), s)
        val b = lerp(lerp(c00[2], c10[2], t), lerp(c01[2], c11[2], t), s)

        return intArrayOf(
            (r * 255f).coerceIn(0f, 255f).toInt(),
            (g * 255f).coerceIn(0f, 255f).toInt(),
            (b * 255f).coerceIn(0f, 255f).toInt()
        )
    }

    private fun lerp(a: Float, b: Float, t: Float) = a * (1 - t) + b * t


    /**
     * 应用变换到画布 - 复用现有的像素绘制逻辑
     */
    private fun applyTransformToCanvas(newBounds: Rect, transformed: Array<IntArray>, safeRows: Int, safeCols: Int) {
        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()

        // 先恢复原始画布
        originalPixels?.let { backup ->
            pixelCanvasView.setPixelColors(backup)
        }

        // 绘制变换后的像素
        for (row in 0 until safeRows) {
            for (col in 0 until safeCols) {
                val canvasRow = newBounds.top + row
                val canvasCol = newBounds.left + col
                val transformedIndex = row * safeCols + col

                if (canvasRow in 0 until rows &&
                    canvasCol in 0 until cols &&
                    transformedIndex < transformed.size
                ) {

                    val colorArray = transformed[transformedIndex]
                    if (colorArray.size >= 3) {
                        val color = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                        pixelCanvasView.setPixelColor(canvasRow, canvasCol, color)
                    }
                }
            }
        }
    }


    /**
     * 检查是否点击在变换控制点上
     */
    private fun getTransformHandleAt(row: Int, col: Int): TransformHandle? {
        if (!hasSelection()) return null

        val bounds = getSelectionBounds()
        val handleSize = 1 // 控制点的大小（格子数）

        return when {
            // 左上角
            row in bounds.top..(bounds.top + handleSize) &&
                    col in bounds.left..(bounds.left + handleSize) -> TransformHandle.TOP_LEFT

            // 右上角
            row in bounds.top..(bounds.top + handleSize) &&
                    col in (bounds.right - handleSize)..bounds.right -> TransformHandle.TOP_RIGHT

            // 左下角
            row in (bounds.bottom - handleSize)..bounds.bottom &&
                    col in bounds.left..(bounds.left + handleSize) -> TransformHandle.BOTTOM_LEFT

            // 右下角
            row in (bounds.bottom - handleSize)..bounds.bottom &&
                    col in (bounds.right - handleSize)..bounds.right -> TransformHandle.BOTTOM_RIGHT

            else -> null
        }
    }

    /**
     * 绘制变换控制点
     */
    private fun drawTransformHandles(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val handleSize = 24f

        // 绘制四个角的控制点
        drawTransformHandle(canvas, left, top, handleSize, Color.BLUE)
        drawTransformHandle(canvas, right, top, handleSize, Color.BLUE)
        drawTransformHandle(canvas, left, bottom, handleSize, Color.BLUE)
        drawTransformHandle(canvas, right, bottom, handleSize, Color.BLUE)
    }

    /**
     * 绘制单个变换控制点
     */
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
            strokeWidth = 10f
            isAntiAlias = true
        }

        canvas.drawRect(x - halfSize, y - halfSize, x + halfSize, y + halfSize, handlePaint)
        canvas.drawRect(x - halfSize, y - halfSize, x + halfSize, y + halfSize, strokePaint)
    }

    override fun getGridBgColor(): Int {
        return pixelCanvasView.getGridBgColor()
    }

    /**
     * 清除选择
     */
    override fun clearSelection() {
        this.clear()
        selectedPixels = null
        // originalPixels = null

        originalSelectedPixels = null

        originalTransformBounds = null
        transformHandle = null

        pixelCanvasView.requestSelfInvalidate()
    }


    //**************************************************************基本参数************************************//

    /**
     * 检查是否在有颜色（非背景色）的格子上
     */
    private fun isOnColoredPixel(row: Int, col: Int): Boolean {
        if (row !in 0 until pixelCanvasView.getRow() || col !in 0 until pixelCanvasView.getCols()) {
            return false
        }

        val pixelColor = pixelCanvasView.getPixelColor(row, col)
        val backgroundColor = getGridBgColor()

        return !isBackgroundColor(pixelColor, backgroundColor)
    }

    /**
     * 开始整体拖拽
     */
    private fun startWholeDrag(row: Int, col: Int) {
        isDragging = true

        // 设置整个画布为选区
        startRow = 0
        startCol = 0
        endRow = pixelCanvasView.getRow() - 1
        endCol = pixelCanvasView.getCols() - 1
        // 设置拖拽偏移量
        dragOffsetX = col
        dragOffsetY = row

        // 获取整个画布的像素作为选区
        selectedPixels = pixelCanvasView.getPixelColors().deepCopy()

        // 复制模式下，保存原始状态
        originalPixels = when (dragMode) {
            DragMode.COPY -> {
                pixelCanvasView.getPixelColors().deepCopy()
            }

            DragMode.MOVE, DragMode.TRANSFORM -> {
                getBlankCanvas()
            }
        }

        Log.d(TAG, "Started whole drag at ($row, $col)")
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

        // 保存原始选择区域和像素，只有在复制模式下，
        // 这个就得在框选前做了，框选是不可做
        if (dragMode == DragMode.COPY) {
            originalPixels = pixelCanvasView.getPixelColors().deepCopy()
        }

        // previousDragBounds = null
        Log.d(TAG, "Drag started - mode: $dragMode, bounds: $originalPixels")
    }

    /**
     * 根据末尾行和列更新
     */
    fun updateSelection(row: Int, col: Int) {
        endRow = row
        endCol = col
        Log.d(TAG, "Updated selection to ($row, $col), bounds: ${getSelectionBounds()}")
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
     * 检查是否在拖拽前的选区内
     * 这个方法用于ACTION_DOWN时判断是否点击在选区内
     */
    private fun isInSelectionBeforeDrag(row: Int, col: Int): Boolean {
        // 如果是正在拖拽中，使用拖拽前的边界检查
        if (isDragging) {
            // 拖拽中时，选框位置已经变化，我们需要用拖拽前的逻辑位置检查
            // 这里我们使用拖拽偏移量来还原点击位置
            val originalRow = row - dragOffsetY
            val originalCol = col - dragOffsetX
            val bounds = getSelectionBounds()

            // 检查还原后的位置是否在选框内
            return originalRow in bounds.top..bounds.bottom &&
                    originalCol in bounds.left..bounds.right
        }

        // 非拖拽状态，使用正常检查
        val startRow = min(this.startRow, this.endRow)
        val endRow = max(this.startRow, this.endRow)
        val startCol = min(this.startCol, this.endCol)
        val endCol = max(this.startCol, this.endCol)

        return row in startRow..endRow && col in startCol..endCol
    }

    /**
     * 结束选中
     */
    fun endSelection() {
        if (!isSelecting) {
            return
        }

        isSelecting = false

        // 使用当前的拖拽偏移量来调整选框位置
        // 如果正在拖拽，需要根据偏移量调整选框位置
        if (isDragging && (dragOffsetX != 0 || dragOffsetY != 0)) {
            // 应用拖拽偏移量到选框位置
            startRow += dragOffsetY
            startCol += dragOffsetX
            endRow += dragOffsetY
            endCol += dragOffsetX

            // 重置拖拽偏移量
            dragOffsetX = 0
            dragOffsetY = 0
        }

        // 确保start在左上角，end在右下角
        val (top, bottom) = if (startRow <= endRow) startRow to endRow else endRow to startRow
        val (left, right) = if (startCol <= endCol) startCol to endCol else endCol to startCol
        startRow = top
        startCol = left
        endRow = bottom
        endCol = right

        // 获取选择的像素
        val currentPixels = pixelCanvasView.getPixelColors()
        selectedPixels = this.getSelectedPixels(currentPixels)

        // 只在这里获取一次原始选区数据
        if (dragMode == DragMode.TRANSFORM) {
            originalSelectedPixels = getSelectedPixels(currentPixels)
        }

        Log.d(TAG, "Ended selection, final bounds: ${getSelectionBounds()}")
    }

    /**
     * 开始拖拽
     */
    fun startDrag(row: Int, col: Int) {
        isDragging = true
        isSelecting = false

        // 如果还没有selectedPixels，立即生成它
        if (selectedPixels == null) {
            val currentPixels = pixelCanvasView.getPixelColors()
            selectedPixels = this.getSelectedPixels(currentPixels)
        }

        // 确保有选中的像素数据
        if (selectedPixels == null) {
            Log.e(TAG, "Cannot start drag: failed to generate selectedPixels")
            return
        }

        val bounds = getSelectionBounds()
        dragOffsetX = col - bounds.left
        dragOffsetY = row - bounds.top
        // 方式二
        // dragOffsetX = col - min(startCol, endCol)
        // dragOffsetY = row - min(startRow, endRow)

        // 只能在框选中处理
        if (dragMode == DragMode.MOVE || dragMode == DragMode.TRANSFORM) {
            originalPixels = this.getUnSelectedPixels(pixelCanvasView.getPixelColors())
        }

        // 在变换模式下，检查是否点击在控制点上
        if (dragMode == DragMode.TRANSFORM) {
            val handle = getTransformHandleAt(row, col)
            if (handle != null) {
                transformHandle = handle
                originalTransformBounds = getSelectionBounds()
                Log.d(TAG, "Started transform drag with handle: $handle")
            }
        }

        Log.d(TAG, "Started drag from ($row, $col), offset=($dragOffsetX, $dragOffsetY)")
    }

    /**
     * 获取选中的像素数组
     * @param pixelColors 整个画布的像素数据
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
            val r = index / selectedCols  // 在选区内的行
            val c = index % selectedCols  // 在选区内的列

            val sourceRow = startRow + r
            val sourceCol = startCol + c
            val sourceIndex = sourceRow * cols + sourceCol

            if (sourceIndex < pixelColors.size) {
                pixelColors[sourceIndex].copyOf()
            } else {
                val backgroundColor = getGridBgColor()
                intArrayOf(
                    Color.red(backgroundColor),
                    Color.green(backgroundColor),
                    Color.blue(backgroundColor)
                )
            }
        }
    }

    /**
     * 获取没有选中的像素
     * @param pixelColors 整个画布的像素数据
     * 这个方法就得在[hasSelection]中调用了，否则无效的，没法判断
     */
    fun getUnSelectedPixels(
        pixelColors: Array<IntArray>,
    ): Array<IntArray>? {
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

    /**
     * 添加一个辅助方法，用于获取当前的选框状态
     */
    fun getSelectionState(): SelectionState {
        return SelectionState(
            isSelecting = isSelecting,
            isDragging = isDragging,
            hasSelection = hasSelection(),
            bounds = getSelectionBounds(),
            startRow = startRow,
            startCol = startCol,
            endRow = endRow,
            endCol = endCol
        )
    }

    /**
     * 外部调用的结束框选方法
     * 调用此方法来确认框选区域
     */
    fun confirmEndSelection() {
        if (isSelecting) {
            endSelection()
            pixelCanvasView.requestSelfInvalidate()
            Log.d(TAG, "Selection confirmed externally")
        }
    }

    /**
     * 外部调用的取消框选方法
     * 调用此方法来取消当前的框选
     */
    fun cancelSelection() {
        if (isSelecting) {
            clear()
            pixelCanvasView.requestSelfInvalidate()
            Log.d(TAG, "Selection cancelled externally")
        }
    }


    /**
     * 将一些缓存数据的背景色更新一波
     * 注意这个方法要在新的背景色生效之前处理，否则无效的
     */
    // fun updateBgColor(newBgColor: Int) {
    //        originalPixels?.apply {
    //            val oldBgColor = getGridBgColor()
    //            for (row in 0 until pixelCanvasView.getRow()) {
    //                for (col in 0 until pixelCanvasView.getCols()) {
    //                    val index = row * pixelCanvasView.getCols() + col
    //                    if (index < this.size) {
    //                        val colorArray = this[row][col]
    //                        val color = Color.rgb(
    //                            colorArray[0],
    //                            colorArray[1],
    //                            colorArray[2]
    //                        )
    //                        if (color == oldBgColor) {
    //                            this[row][col] = intArrayOf(
    //                                Color.red(newBgColor),
    //                                Color.green(newBgColor),
    //                                Color.blue(newBgColor)
    //                            )
    //                        }
    //                    }
    //                }
    //            }
    //        }
    //  }

    /**
     * 清除数据退出
     */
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

    /**
     * 选框状态数据类
     */
    data class SelectionState(
        val isSelecting: Boolean,
        val isDragging: Boolean,
        val hasSelection: Boolean,
        val bounds: Rect,
        val startRow: Int,
        val startCol: Int,
        val endRow: Int,
        val endCol: Int
    )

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