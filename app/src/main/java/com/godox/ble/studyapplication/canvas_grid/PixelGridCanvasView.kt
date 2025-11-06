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
import java.util.Stack

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 可以绘制、编辑的格子布局
 * GLPixelGridView和TexturePixelGridView以及PixelGridView都可以用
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
    }

    private val selectionFillPaint = Paint().apply {
        color = Color.argb(50, 255, 255, 0) // 半透明黄色填充
        style = Paint.Style.FILL
    }

    // 撤销和重做栈
    private val undoStack = Stack<Array<Array<IntArray>>>()
    private val redoStack = Stack<Array<Array<IntArray>>>()
    private var isUndoRedoOperation = false
    private var pixelCanvasChangeListener: OnPixelCanvasChangeListener? = null

    // 选择模式
    private var isSelectionMode = false
    private var selectedPixels: Array<Array<IntArray>>? = null

    init {
        // 让ViewGroup调用onDraw
        setWillNotDraw(false)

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

        // 设置触摸监听来处理选择
        setupTouchListener()

        // 添加到父布局
        addView(pixelGridView)
    }

    /**
     * 设置触摸监听
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun setupTouchListener() {
        pixelGridView.setOnTouchListener { _, event ->
            if (!isSelectionMode) return@setOnTouchListener false

            val row = pixelGridView.getRowFromY(event.y)
            val col = pixelGridView.getColFromX(event.x)

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    if (selectionManager.hasSelection() && isInSelection(row, col)) {
                        // 在选区内开始拖动
                        selectionManager.startDrag(row, col)
                    } else {
                        // 开始新的选择
                        selectionManager.startSelection(row, col)
                        selectedPixels = null
                    }
                    invalidate()
                    return@setOnTouchListener true
                }

                MotionEvent.ACTION_MOVE -> {
                    if (selectionManager.isSelecting) {
                        // 更新选择区域
                        selectionManager.updateSelection(row, col)
                        invalidate()
                    } else if (selectionManager.isDragging) {
                        // 更新拖动位置
                        handleDragMove(row, col)
                        invalidate()
                    }
                    return@setOnTouchListener true
                }


                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (selectionManager.isSelecting) {
                        // 结束选择
                        selectionManager.endSelection()
                        selectedPixels = selectionManager.getSelectedPixels(getPixelColors())
                        invalidate()
                    } else if (selectionManager.isDragging) {
                        // 结束拖动
                        handleDragEnd(row, col)
                        selectionManager.clear()
                        selectedPixels = null
                        invalidate()
                    }
                    return@setOnTouchListener true
                }
            }
            false
        }
    }

    /**
     * 检查是否在选区内
     */
    private fun isInSelection(row: Int, col: Int): Boolean {
        return row in selectionManager.startRow..selectionManager.endRow &&
                col in selectionManager.startCol..selectionManager.endCol
    }

    /**
     * 处理拖动移动
     */
    private fun handleDragMove(row: Int, col: Int) {
        // 计算新的选择区域位置
        val newStartRow = row - selectionManager.dragOffsetY
        val newStartCol = col - selectionManager.dragOffsetX
        val rows = selectionManager.endRow - selectionManager.startRow
        val cols = selectionManager.endCol - selectionManager.startCol

        selectionManager.startRow = newStartRow
        selectionManager.startCol = newStartCol
        selectionManager.endRow = newStartRow + rows
        selectionManager.endCol = newStartCol + cols
    }

    /**
     * 处理拖动结束
     */
    private fun handleDragEnd(row: Int, col: Int) {
        savePixelState()

        val newStartRow = row - selectionManager.dragOffsetY
        val newStartCol = col - selectionManager.dragOffsetX
        val selected = selectedPixels ?: return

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
            if (r !in 0 until getRow()) {
                Log.w(TAG, "Clear row out of bounds: $r")
                continue
            }

            for (c in selectionManager.startCol..selectionManager.endCol) {
                if (c !in 0 until getCols()) {
                    Log.w(TAG, "Clear col out of bounds: $c")
                    continue
                }


               // if (r in 0 until getRow() && c in 0 until getCols()) {
                    pixelGridView.setPixelColor(r, c, Color.TRANSPARENT)
                // }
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

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 绘制选择框
        if (selectionManager.hasSelection()) {
            drawSelection(canvas)
        }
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

        // 绘制半透明填充
        canvas.drawRect(left, top, right, bottom, selectionFillPaint)

        // 绘制虚线边框
        canvas.drawRect(left, top, right, bottom, selectionPaint)
    }

    /**
     * 设置选择模式
     */
    fun setSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
        if (!enabled) {
            selectionManager.clear()
            selectedPixels = null
            invalidate()
        }
    }

    /**
     * 是否在选择模式
     */
    fun isInSelectionMode(): Boolean {
        return isSelectionMode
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