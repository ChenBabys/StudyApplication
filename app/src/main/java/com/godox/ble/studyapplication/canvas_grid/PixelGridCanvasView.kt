package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.CommonConfigImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelCanvasChangeListener
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import com.godox.ble.studyapplication.canvas_grid.impl.PixelCanvasViewImpl
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager
import com.godox.ble.studyapplication.canvas_grid.modeByOther.GLPixelGridView
import com.godox.ble.studyapplication.canvas_grid.util.flipHorizontal
import com.godox.ble.studyapplication.canvas_grid.util.flipVertical
import com.godox.ble.studyapplication.canvas_grid.util.rotateClockwise
import com.godox.ble.studyapplication.canvas_grid.util.rotateCounterClockwise
import java.util.Stack
import kotlin.math.max
import kotlin.math.min

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 可以绘制、编辑的格子布局
 * GLPixelGridView和TexturePixelGridView以及PixelGridView都可以用
 *
 * 一些注意点：
 * setWillNotDraw(true)：告诉系统这个View不需要调用onDraw()，可以优化性能
 * setWillNotDraw(false)：告诉系统需要调用onDraw()进行自定义绘制
 * 另：ViewGroup默认行为：ViewGroup默认不会调用onDraw()，但会调用dispatchDraw()
 *
 * 使用dispatchDraw而不是onDraw，可以自定义绘制顺序了
 * dispatchDraw在子View绘制之后调用，
 *
 * 若在onDraw绘制：这个绘制会直接绘制在ViewGroup层面。会比pixelGridView还下层
 *
 */
class PixelGridCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), PixelCanvasViewImpl, CommonConfigImpl {
    private val TAG = "PixelGridCanvasView"

    private val pixelGridView = GLPixelGridView(context)
    private val selectionManager = SelectionManager()

    // 空白时颜色
    private var emptyCanvasColor = Color.WHITE

    // 选择框绘制相关
    private val selectionPaint = Paint().apply {
        color = Color.YELLOW
        style = Paint.Style.STROKE
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(10f, 5f), 0f) // 虚线效果
        isAntiAlias = true
        alpha = 255
    }

    // 选中区域填充
    private val selectionFillPaint = Paint().apply {
        color = Color.argb(80, 255, 255, 0) // 半透明黄色填充
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // 添加拖拽时的临时绘制
    private val dragPaint = Paint().apply {
        color = Color.argb(120, 255, 255, 0)  // 拖拽时的半透明效果
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // 撤销和重做栈
    private val undoStack = Stack<Array<Array<IntArray>>>()
    private val redoStack = Stack<Array<Array<IntArray>>>()
    private var isUndoRedoOperation = false
    private var pixelCanvasChangeListener: OnPixelCanvasChangeListener? = null

    // 选择模式
    private var isSelectionMode = false
    private var selectedPixels: Array<Array<IntArray>>? = null
    private var isHandlingSelection = false


    // 拖拽模式
    private var dragMode = DragMode.COPY
    private var originalSelectionPixels: Array<Array<IntArray>>? = null
    private var originalSelectionBounds: Rect? = null


    init {
        // 让ViewGroup调用onDraw
        // 但使用 dispatchDraw 时，setWillNotDraw(false) 是多余的
        //setWillNotDraw(false)

        pixelGridView.setRowAndCols(12, 12)
        pixelGridView.setTouchDrawEnable(true)
        pixelGridView.setOnPixelChangeListener(object : OnPixelChangeListener {
            override fun onPixelChanged(row: Int, col: Int, color: Int) {
                pixelCanvasChangeListener?.onPixelChanged(row, col, color)
            }

            override fun onSavePixelState() {
                savePixelState()
            }
        })
        addView(pixelGridView)
    }

    /**
     * 分发事件
     */
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (isSelectionMode || isHandlingSelection) {
            val row = pixelGridView.getRowFromY(event.y)
            val col = pixelGridView.getColFromX(event.x)

            // 确保坐标在有效范围内
            val isValidPosition = row in 0 until getRow() && col in 0 until getCols()

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    if (isValidPosition) {
                        if (selectionManager.hasSelection() && isInSelection(row, col)) {
                            handleDragStart(row, col)
                        } else {
                            // 开始新的选择
                            selectionManager.startSelection(row, col)
                            selectedPixels = null
                        }
                        requestSelfInvalidate()
                        return true
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    if (isValidPosition) {
                        if (selectionManager.isSelecting) {
                            // 更新选择区域
                            selectionManager.updateSelection(row, col)
                            // 立即重绘，确保跟手
                            requestSelfInvalidate()
                        } else if (selectionManager.isDragging) {
                            // 更新拖动位置
                            handleDragMove(row, col)
                            requestSelfInvalidate()
                        }
                        return true
                    }
                }


                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    when {
                        selectionManager.isSelecting && isValidPosition -> {
                            // 结束选择
                            selectionManager.endSelection()
                            selectedPixels = selectionManager.getSelectedPixels(getPixelColors())
                            isHandlingSelection = false
                            requestSelfInvalidate()
                            return true
                        }

                        selectionManager.isDragging && isValidPosition -> {
                            // 结束拖动
                            handleDragEnd(row, col)
                            selectionManager.clear()
                            selectedPixels = null
                            isHandlingSelection = false
                            requestSelfInvalidate()
                            return true
                        }

                        selectionManager.isSelecting -> {
                            // 如果移动过程中超出边界，也结束选择
                            selectionManager.endSelection()
                            if (selectionManager.hasSelection()) {
                                selectedPixels = selectionManager.getSelectedPixels(getPixelColors())
                            }
                            isHandlingSelection = false
                            requestSelfInvalidate()
                            return true
                        }
                    }
                }
            }
        }

        return super.dispatchTouchEvent(event)
    }

    /**
     * 检查是否在选区内
     */
//    private fun isInSelection(row: Int, col: Int): Boolean {
//        return row in selectionManager.startRow..selectionManager.endRow &&
//                col in selectionManager.startCol..selectionManager.endCol
//    }

    /**
     * 检查是否在选区内（支持任意方向的框选）
     */
    private fun isInSelection(row: Int, col: Int): Boolean {
        val startRow = min(selectionManager.startRow, selectionManager.endRow)
        val endRow = max(selectionManager.startRow, selectionManager.endRow)
        val startCol = min(selectionManager.startCol, selectionManager.endCol)
        val endCol = max(selectionManager.startCol, selectionManager.endCol)

        return row in startRow..endRow && col in startCol..endCol
    }

    /**
     * 处理拖动开始 - 保存原始选择区域
     */
    private fun handleDragStart(row: Int, col: Int) {
        // 在选区内开始拖动
        selectionManager.startDrag(row, col)

        if (selectionManager.hasSelection()) {
            // 保存原始选择区域和像素
            originalSelectionBounds = selectionManager.getSelectionBounds()
            originalSelectionPixels = selectionManager.getSelectedPixels(getPixelColors())

            Log.d(TAG, "Drag started - mode: $dragMode, bounds: $originalSelectionBounds")
        }
    }

    /**
     * 处理拖动移动
     */
    private fun handleDragMove(row: Int, col: Int) {
        // 计算新的选择区域位置
        val newStartRow = row - selectionManager.dragOffsetY
        val newStartCol = col - selectionManager.dragOffsetX

        // 获取原选择区域尺寸
        val startRow = min(selectionManager.startRow, selectionManager.endRow)
        val endRow = max(selectionManager.startRow, selectionManager.endRow)
        val startCol = min(selectionManager.startCol, selectionManager.endCol)
        val endCol = max(selectionManager.startCol, selectionManager.endCol)

        val rows = endRow - startRow
        val cols = endCol - startCol

        // 更新选择区域位置（不限制在格子边沿）
        selectionManager.startRow = newStartRow
        selectionManager.startCol = newStartCol
        selectionManager.endRow = newStartRow + rows
        selectionManager.endCol = newStartCol + cols

        // 实时预览效果
        showDragPreview(newStartRow, newStartCol)

        Log.d(TAG, "Drag moving: ($newStartRow, $newStartCol) to (${newStartRow + rows}, ${newStartCol + cols})")
    }

    /**
     * 处理拖动结束
     */
    private fun handleDragEnd(row: Int, col: Int) {
        savePixelState()

        val newStartRow = row - selectionManager.dragOffsetY
        val newStartCol = col - selectionManager.dragOffsetX
        val selected = selectedPixels ?: return
        val originalBounds = originalSelectionBounds ?: return

        when (dragMode) {
            DragMode.COPY -> {
                handleCopyOperation(newStartRow, newStartCol, selected)
            }

            DragMode.MOVE -> {
                handleMoveOperation(newStartRow, newStartCol, selected, originalBounds)
            }
        }

        // 清除原区域
        clearSelectionArea()

        // 在新位置绘制选中的像素
        for (r in selected.indices) {
            // 检查行边界
            val targetRow = newStartRow + r
            if (targetRow !in 0 until getRow()) {
                Log.w(TAG, "Target row out of bounds: $targetRow")
                continue
            }

            for (c in selected[r].indices) {
                // 检查列边界
                val targetCol = newStartCol + c
                if (targetCol !in 0 until getCols()) {
                    Log.w(TAG, "Target col out of bounds: $targetCol")
                    continue
                }

                // 检查颜色数组长度
                val color = selected[r][c]
                if (color.size < 3) {
                    Log.w(TAG, "Invalid color array at ($r, $c): size=${color.size}")
                    continue
                }

                // 安全设置像素颜色
                val alpha = if (color.size >= 4) color[3] else 255
                val finalColor = Color.argb(alpha, color[0], color[1], color[2])
                pixelGridView.setPixelColor(targetRow, targetCol, finalColor)

//                if (targetRow in 0 until getRow() && targetCol in 0 until getCols()) {
//                    val color = selected[r][c]
//                    pixelGridView.setPixelColor(
//                        targetRow, targetCol,
//                        Color.argb(color[3], color[0], color[1], color[2])
//                    )
//                }

            }
        }

        pixelCanvasChangeListener?.onPixelsMoved()
        cleanupAfterDrag()
    }


    /**
     * 显示拖拽预览 - 简化版本，不使用灰色
     */
    private fun showDragPreview(newStartRow: Int, newStartCol: Int) {
        val selected = selectedPixels ?: return
        val originalBounds = originalSelectionBounds ?: return

        // 保存当前状态用于恢复
        val currentState = getPixelColors()

        when (dragMode) {
            DragMode.MOVE -> {
                // 移动模式：原位置半透明，新位置预览
                showMovePreview(newStartRow, newStartCol, selected, originalBounds, currentState)
            }
            DragMode.COPY -> {
                // 复制模式：只在新位置显示预览
                showCopyPreview(newStartRow, newStartCol, selected)
            }
        }
    }

    /**
     * 复制模式预览 - 简化
     */
    private fun showCopyPreview(newStartRow: Int, newStartCol: Int,
                                selected: Array<Array<IntArray>>) {
        // 复制模式：只在新位置显示半透明预览
        showNewPositionPreview(newStartRow, newStartCol, selected, 0.7f)
    }

//    /**
//     * 显示拖拽移动预览
//     */
//    private fun showMovePreview(newStartRow: Int, newStartCol: Int) {
//        val selected = selectedPixels ?: return
//        val originalBounds = originalSelectionBounds ?: return
//
//        // 临时绘制预览效果
//        for (r in selected.indices) {
//            for (c in selected[r].indices) {
//                val targetRow = newStartRow + r
//                val targetCol = newStartCol + c
//
//                // 在原位置显示半透明效果
//                val originalRow = originalBounds.top + r
//                val originalCol = originalBounds.left + c
//
//                if (originalRow in 0 until getRow() && originalCol in 0 until getCols()) {
//                    // val originalColor = pixelGridView.getPixelColor(originalRow, originalCol)
//                    // val previewColor = blendColor(originalColor, Color.TRANSPARENT, 0.5f) // TODO 先不用透明的，后面看看合不合用先
//                    // val previewColor = blendColor(originalColor, emptyCanvasColor, 0.5f) // 不混合，直接还原颜色
//                    pixelGridView.setPixelColor(originalRow, originalCol, emptyCanvasColor)
//                }
//
//                // 在新位置显示预览
//                if (targetRow in 0 until getRow() && targetCol in 0 until getCols()) {
//                    val color = selected[r][c]
//                    if (color.size >= 3) {
//                        val alpha = if (color.size >= 4) color[3] else 255
//                        val finalColor = Color.argb((alpha * 0.7f).toInt(), color[0], color[1], color[2])
//                        pixelGridView.setPixelColor(targetRow, targetCol, finalColor)
//                    }
//                }
//            }
//        }
//    }

    /**
     * 移动模式预览 - 移除灰色
     */
    private fun showMovePreview(
        newStartRow: Int, newStartCol: Int,
        selected: Array<Array<IntArray>>, originalBounds: Rect,
        currentState: Array<Array<IntArray>>
    ) {
        //  在原位置显示半透明效果（使用原颜色变透明）
        for (r in selected.indices) {
            for (c in selected[r].indices) {
                val originalRow = originalBounds.top + r
                val originalCol = originalBounds.left + c

                if (originalRow in 0 until getRow() && originalCol in 0 until getCols()) {
                    val originalColorArray = currentState[originalRow][originalCol]
                    val originalColor = if (originalColorArray.size >= 3) {
                        Color.rgb(originalColorArray[0], originalColorArray[1], originalColorArray[2])
                    } else {
                        emptyCanvasColor
                    }
                    // 直接使用原颜色但降低透明度
                    val previewColor = Color.argb(
                        80,
                        Color.red(originalColor),
                        Color.green(originalColor),
                        Color.blue(originalColor)
                    )
                    pixelGridView.setPixelColor(originalRow, originalCol, previewColor)
                }
            }
        }

        // 在新位置显示预览（半透明）
        showNewPositionPreview(newStartRow, newStartCol, selected, 0.7f)
    }

    /**
     * 在新位置显示预览（共用逻辑）
     */
    private fun showNewPositionPreview(
        newStartRow: Int,
        newStartCol: Int,
        selected: Array<Array<IntArray>>,
        alphaMultiplier: Float
    ) {
        for (r in selected.indices) {
            for (c in selected[r].indices) {
                val targetRow = newStartRow + r
                val targetCol = newStartCol + c

                if (targetRow in 0 until getRow() && targetCol in 0 until getCols()) {
                    val color = selected[r][c]
                    if (color.size >= 3) {
                        val alpha = if (color.size >= 4) color[3] else 255
                        // 使用半透明显示预览
                        val finalColor = Color.argb((alpha * alphaMultiplier).toInt(), color[0], color[1], color[2])
                        pixelGridView.setPixelColor(targetRow, targetCol, finalColor)
                    }
                }
            }
        }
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

    /**
     * 复制操作
     */
    private fun handleCopyOperation(newStartRow: Int, newStartCol: Int, selected: Array<Array<IntArray>>) {
        // 直接在新位置绘制选中的像素
        for (r in selected.indices) {
            for (c in selected[r].indices) {
                val targetRow = newStartRow + r
                val targetCol = newStartCol + c

                if (targetRow in 0 until getRow() && targetCol in 0 until getCols()) {
                    val color = selected[r][c]
                    if (color.size >= 3) {
                        val alpha = if (color.size >= 4) color[3] else 255
                        val finalColor = Color.argb(alpha, color[0], color[1], color[2])
                        pixelGridView.setPixelColor(targetRow, targetCol, finalColor)
                    }
                }
            }
        }
    }

    /**
     * 移动操作
     */
    private fun handleMoveOperation(newStartRow: Int, newStartCol: Int, selected: Array<Array<IntArray>>, originalBounds: Rect) {
        //清除原区域
        for (r in originalBounds.top..originalBounds.bottom) {
            for (c in originalBounds.left..originalBounds.right) {
                if (r in 0 until getRow() && c in 0 until getCols()) {
                    // pixelGridView.setPixelColor(r, c, Color.TRANSPARENT) // TODO 先不用透明的，后面看看合不合用先
                    pixelGridView.setPixelColor(r, c, emptyCanvasColor)
                }
            }
        }

        // 在新位置绘制像素
        for (r in selected.indices) {
            for (c in selected[r].indices) {
                val targetRow = newStartRow + r
                val targetCol = newStartCol + c

                if (targetRow in 0 until getRow() && targetCol in 0 until getCols()) {
                    val color = selected[r][c]
                    if (color.size >= 3) {
                        val alpha = if (color.size >= 4) color[3] else 255
                        val finalColor = Color.argb(alpha, color[0], color[1], color[2])
                        pixelGridView.setPixelColor(targetRow, targetCol, finalColor)
                    }
                }
            }
        }
    }

    /**
     * 清除选择区域（设置为背景色）
     */
    private fun clearSelectionArea() {
        for (r in selectionManager.startRow..selectionManager.endRow) {
            for (c in selectionManager.startCol..selectionManager.endCol) {
                if (r in 0 until getRow() && c in 0 until getCols()) {
                    // pixelGridView.setPixelColor(r, c, Color.TRANSPARENT) // TODO 先不用透明的，后面看看合不合用先
                    pixelGridView.setPixelColor(r, c, emptyCanvasColor)
                }
            }
        }
    }

    /**
     * 拖拽后清理
     */
    private fun cleanupAfterDrag() {
        originalSelectionPixels = null
        originalSelectionBounds = null
    }

    /**
     * 让子ViewGroup完全填充这个容器,所以不写onMeasure了
     */
    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val left = paddingLeft
        val top = paddingTop
        val right = width - paddingRight
        val bottom = height - paddingBottom
        pixelGridView.layout(left, top, right, bottom)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        // 确保子View被测量，可不要
        //   if (childCount > 0) {
        //       val child = getChildAt(0)
        //       measureChild(child, widthMeasureSpec, heightMeasureSpec)
        //   }
    }

    /**
     * 这边只负责绘制背景即可，但目前pixelView是覆盖全部的，所以估计绘制不了什么背景了
     * 这个绘制会直接绘制在ViewGroup层面。会比pixelGridView还下层
     */
    // override fun onDraw(canvas: Canvas) {
    //     super.onDraw(canvas)
    // }

    /**
     * 使用dispatchDraw而不是onDraw，可以自定义绘制顺序了
     * dispatchDraw在子View绘制之后调用
     */
    override fun dispatchDraw(canvas: Canvas) {
        // 先绘制所有子View（包括pixelGridView）
        super.dispatchDraw(canvas)
        // 然后在最顶层绘制选择框
        if (selectionManager.hasSelection()) {
            drawSelection(canvas)
        }
    }

    /**
     * 设置选择模式
     */
    fun setSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled

        // 在选择模式下完全禁用GLPixelGridView的触摸处理
        // pixelGridView.isEnabled = !enabled
        pixelGridView.setTouchDrawEnable(!enabled)

        if (!enabled) {
            selectionManager.clear()
            selectedPixels = null
            // invalidate()
        }
        // 强制重绘以显示/隐藏选择框
        requestSelfInvalidate()
    }

    /**
     * 是否在选择模式
     */
    fun isInSelectionMode(): Boolean {
        return isSelectionMode
    }

    /**
     * 绘制选择框
     */
    private fun drawSelection(canvas: Canvas) {
        val bounds = selectionManager.getSelectionBounds()
        val cellWidth = pixelGridView.getCellWidth()
        val cellHeight = pixelGridView.getCellHeight()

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

        val fillPaint = if (selectionManager.isDragging) dragPaint else selectionFillPaint
        // 绘制半透明填充
        canvas.drawRect(left, top, right, bottom, fillPaint)

        // 绘制虚线边框
        canvas.drawRect(left, top, right, bottom, selectionPaint)


        // 绘制角标（增强视觉效果）,四个角要好看些
        drawSelectionCorners(canvas, left, top, right, bottom)

        Log.d(TAG, "绘制选框完成 drawing selection at: ($left, $top, $right, $bottom)")
    }

    /**
     * 清除选择
     */
    fun clearSelection() {
        selectionManager.clear()
        selectedPixels = null
        invalidate()
    }

    /**
     * 绘制选择框角标
     */
    private fun drawSelectionCorners(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        val cornerPaint = Paint().apply {
            color = Color.YELLOW
            style = Paint.Style.FILL
            isAntiAlias = true
        }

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
     * 获取选择区域像素
     */
    fun getSelectedPixels(): Array<Array<IntArray>>? {
        return selectedPixels
    }

    /**
     * 画布变换
     */
    fun transformCanvas(transformType: TransformType) {
        savePixelState()

        val currentColors = getPixelColors()
        val transformedColors = when (transformType) {
            TransformType.ROTATE_CLOCKWISE -> currentColors.rotateClockwise()
            TransformType.ROTATE_COUNTERCLOCKWISE -> currentColors.rotateCounterClockwise()
            TransformType.FLIP_HORIZONTAL -> currentColors.flipHorizontal()
            TransformType.FLIP_VERTICAL -> currentColors.flipVertical()
        }

        setPixelColors(transformedColors)
        pixelCanvasChangeListener?.onCanvasTransformed(transformType)

        Log.d(TAG, "Canvas transformed: $transformType")
    }


    /**
     * 保存当前状态到撤销栈
     */
    override fun savePixelState() {
        if (isUndoRedoOperation) return

        val currentState = getPixelColors()
        undoStack.push(currentState)
        redoStack.clear() // 新的操作会清除重做历史

        // 通知历史状态变化
        pixelCanvasChangeListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d(TAG, "State saved. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
    }

    /**
     * 撤销操作
     */
    fun undo(): Boolean {
        if (undoStack.size <= 1) return false // 至少保留一个初始状态

        // 保存当前状态到重做栈
        redoStack.push(getPixelColors())

        // 恢复到上一个状态
        val previousState = undoStack.pop()
        isUndoRedoOperation = true
        setPixelColors(previousState)
        isUndoRedoOperation = false

        // 通知历史状态变化
        pixelCanvasChangeListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d(TAG, "Undo performed. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
        return true
    }

    /**
     * 重做操作
     */
    fun redo(): Boolean {
        if (redoStack.isEmpty()) return false

        // 保存当前状态到撤销栈
        undoStack.push(getPixelColors())

        // 恢复到下一个状态
        val nextState = redoStack.pop()
        isUndoRedoOperation = true
        setPixelColors(nextState)
        isUndoRedoOperation = false

        // 通知历史状态变化
        pixelCanvasChangeListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d(TAG, "Redo performed. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
        return true
    }

    /**
     * 检查是否可以撤销
     */
    fun canUndo(): Boolean {
        return undoStack.size > 1 // 至少有一个操作可以撤销（除了初始状态）
    }

    /**
     * 检查是否可以重做
     */
    fun canRedo(): Boolean {
        return redoStack.isNotEmpty()
    }

    /**
     * 设置是否开启撤销重做功能
     */
    fun setUndoRedoOperation(isUndoRedoOperation: Boolean) {
        this.isUndoRedoOperation = isUndoRedoOperation
    }

    // 设置拖拽模式
    fun setDragMode(mode: DragMode) {
        this.dragMode = mode
        Log.d(TAG, "Drag mode set to: $mode")
    }

    fun getDragMode(): DragMode {
        return dragMode
    }

    /**
     * 绘制自己
     * 使用 postInvalidateOnAnimation() 实现流畅重绘，解决拖拽过程中跟手问题
     * 使用这个实现更流畅的动画
     */
    override fun requestSelfInvalidate() {
        postInvalidateOnAnimation()
    }

    override fun getRow(): Int {
        return pixelGridView.getRow()
    }

    override fun getCols(): Int {
        return pixelGridView.getCols()
    }

    override fun getPixelColors(): Array<Array<IntArray>> {
        return pixelGridView.getPixelColors()
    }

    override fun setPixelColors(colors: Array<Array<IntArray>>) {
        pixelGridView.setPixelColors(colors)
    }

    override fun setPixelColor(row: Int, col: Int, color: Int) {
        pixelGridView.setPixelColor(row, col, color)
    }

    override fun getPixelColor(row: Int, col: Int): Int {
        return pixelGridView.getPixelColor(row, col)
    }

    override fun getColFromX(x: Float): Int {
        return pixelGridView.getColFromX(x)
    }

    override fun getRowFromY(y: Float): Int {
        return pixelGridView.getRowFromY(y)
    }

    override fun getCellWidth(): Float {
        return pixelGridView.getCellWidth()
    }

    override fun getCellHeight(): Float {
        return pixelGridView.getCellHeight()
    }

    override fun clearPixelGrid() {
        pixelGridView.clearPixelGrid()
    }

    fun setOnPixelCanvasChangeListener(listener: OnPixelCanvasChangeListener) {
        this.pixelCanvasChangeListener = listener
    }

    override fun setTouchDrawEnable(isTouchDrawEnable: Boolean) {
        pixelGridView.setTouchDrawEnable(isTouchDrawEnable)
    }

    override fun setDrawingColor(color: Int) {
        pixelGridView.setDrawingColor(color)
    }

    override fun setErasing(erasing: Boolean) {
        pixelGridView.setErasing(erasing)
    }

    override fun getIsErasing(): Boolean {
        return pixelGridView.getIsErasing()
    }

    override fun setRowAndCols(rows: Int, cols: Int) {
        pixelGridView.setRowAndCols(rows, cols)
    }

    override fun showBorders(show: Boolean) {
        pixelGridView.showBorders(show)
    }

    /**
     * 拖拽类型
     */
    enum class DragMode {
        COPY,    // 复制模式
        MOVE     // 移动模式
    }

    /**
     * 变换类型
     */
    enum class TransformType {
        ROTATE_CLOCKWISE,     // 顺时针旋转90度
        ROTATE_COUNTERCLOCKWISE, // 逆时针旋转90度
        FLIP_HORIZONTAL,      // 水平翻转
        FLIP_VERTICAL         // 垂直翻转
    }

}