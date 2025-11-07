package com.godox.ble.studyapplication.canvas_grid

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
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
import com.godox.ble.studyapplication.canvas_grid.modeByOther.PixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByOther.TexturePixelGridView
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

    // 选择框绘制相关
    private val selectionPaint = Paint().apply {
        color = Color.YELLOW
        style = Paint.Style.STROKE
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(10f, 5f), 0f) // 虚线效果
        isAntiAlias = true
        alpha = 255
    }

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

    init {
        // 尝试关闭硬件加速
        // setLayerType(LAYER_TYPE_SOFTWARE, null)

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

        // 添加到父布局
        addView(pixelGridView)
    }

    /**
     * 分发事件
     */
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (isSelectionMode) {
            val row = pixelGridView.getRowFromY(event.y)
            val col = pixelGridView.getColFromX(event.x)

            // 确保坐标在有效范围内
            val isValidPosition = row in 0 until getRow() && col in 0 until getCols()

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    if (isValidPosition) {
                        if (selectionManager.hasSelection() && isInSelection(row, col)) {
                            // 在选区内开始拖动
                            selectionManager.startDrag(row, col)
                        } else {
                            // 开始新的选择
                            selectionManager.startSelection(row, col)
                            selectedPixels = null
                        }
                        invalidate()
                        //pixelGridView.invalidateSelf()
                        return true
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    if (isValidPosition) {
                        if (selectionManager.isSelecting) {
                            // 更新选择区域
                            selectionManager.updateSelection(row, col)
                            // 立即重绘，确保跟手
                            postInvalidateOnAnimation() // 使用这个实现更流畅的动画
                            //pixelGridView.invalidateSelf()
                        } else if (selectionManager.isDragging) {
                            // 更新拖动位置
                            handleDragMove(row, col)
                            // 立即重绘
                            postInvalidateOnAnimation()
                            //pixelGridView.invalidateSelf()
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
                            // 立即重绘
                            postInvalidateOnAnimation()
                            //pixelGridView.invalidateSelf()
                            return true
                        }

                        selectionManager.isDragging && isValidPosition -> {
                            // 结束拖动
                            handleDragEnd(row, col)
                            selectionManager.clear()
                            selectedPixels = null
                            isHandlingSelection = false
                            // 立即重绘
                            postInvalidateOnAnimation()
                            //pixelGridView.invalidateSelf()
                            return true
                        }

                        selectionManager.isSelecting -> {
                            // 如果移动过程中超出边界，也结束选择
                            selectionManager.endSelection()
                            if (selectionManager.hasSelection()) {
                                selectedPixels = selectionManager.getSelectedPixels(getPixelColors())
                            }
                            isHandlingSelection = false
                            // 立即重绘
                            postInvalidateOnAnimation()
                            //pixelGridView.invalidateSelf()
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
     * 处理拖动移动
     */
    private fun handleDragMove(row: Int, col: Int) {
        // 计算新的选择区域位置
//        val newStartRow = row - selectionManager.dragOffsetY
//        val newStartCol = col - selectionManager.dragOffsetX
//        val rows = selectionManager.endRow - selectionManager.startRow
//        val cols = selectionManager.endCol - selectionManager.startCol
//
//        selectionManager.startRow = newStartRow
//        selectionManager.startCol = newStartCol
//        selectionManager.endRow = newStartRow + rows
//        selectionManager.endCol = newStartCol + cols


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

        // 获取原选择区域边界
//        val originalStartRow = min(selectionManager.originalStartRow, selectionManager.originalEndRow)
//        val originalEndRow = max(selectionManager.originalStartRow, selectionManager.originalEndRow)
//        val originalStartCol = min(selectionManager.originalStartCol, selectionManager.originalEndCol)
//        val originalEndCol = max(selectionManager.originalStartCol, selectionManager.originalEndCol)
//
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
    }

    /**
     * 清除选择区域（设置为背景色）
     */
    private fun clearSelectionArea() {
        for (r in selectionManager.startRow..selectionManager.endRow) {
            for (c in selectionManager.startCol..selectionManager.endCol) {
                if (r in 0 until getRow() && c in 0 until getCols()) {
                    pixelGridView.setPixelColor(r, c, Color.TRANSPARENT)
                }
            }
        }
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
        postInvalidateOnAnimation()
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

}