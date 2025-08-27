// PixelGridView.kt
package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import java.util.Stack

/**
 * 绘制所有格子，并且管理touch事件
 */
class PixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    interface OnPixelChangeListener {
        fun onPixelChanged(row: Int, col: Int, color: Int)
        fun onHistoryChanged(undoAvailable: Boolean, redoAvailable: Boolean)
    }

    private var pixelChangeListener: OnPixelChangeListener? = null
    private var currentColor: Int = Color.BLACK
    private var isErasing: Boolean = false
    private var isDrawing: Boolean = false

    private val rows = 12
    private val cols = 12
    private val pixelViews = mutableListOf<PixelView>()

    // 撤销和重做栈
    private val undoStack = Stack<Array<Array<IntArray>>>()
    private val redoStack = Stack<Array<Array<IntArray>>>()
    private var isUndoRedoOperation = false

    init {
        setupGrid()
        // 启用触摸事件
        isClickable = true
        isFocusable = true
    }

    fun getIsErasing(): Boolean {
        return isErasing
    }

    private fun setupGrid() {
        removeAllViews()
        pixelViews.clear()

        for (i in 0 until rows * cols) {
            val pixel = PixelView(context)
            pixelViews.add(pixel)
            addView(pixel)
        }

        // 保存初始状态
        saveState()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        // 确保网格是正方形的
        val size = minOf(widthSize, heightSize)
        val cellSize = size / maxOf(rows, cols)

        // 测量所有子视图
        for (child in getChildren()) {
            val childWidthSpec = MeasureSpec.makeMeasureSpec(cellSize, MeasureSpec.EXACTLY)
            val childHeightSpec = MeasureSpec.makeMeasureSpec(cellSize, MeasureSpec.EXACTLY)
            child.measure(childWidthSpec, childHeightSpec)
        }

        setMeasuredDimension(size, size)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val width = r - l
        val height = b - t
        val cellSize = minOf(width, height) / maxOf(rows, cols)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                val child = getChildAt(index)

                val left = j * cellSize
                val top = i * cellSize
                val right = left + cellSize
                val bottom = top + cellSize
                child.layout(left, top, right, bottom)
            }
        }
    }

    // PixelView不设置isClickable = true，这里就不用刻意去拦截了，当然这里也可以绝对拦截，反正子格子也不需要touch处理
    // override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
    //     // 拦截触摸事件，由ViewGroup自己处理
    //     return true
    // }

    override fun onTouchEvent(event: MotionEvent): Boolean {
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
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun handleTouch(event: MotionEvent) {
        val x = event.x
        val y = event.y

        // 找出触摸的像素位置
        val cellSize = minOf(width, height) / maxOf(rows, cols)
        val col = (x / cellSize).toInt()
        val row = (y / cellSize).toInt()

        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            val pixel = pixelViews[index]

            if (isErasing) {
                pixel.setColor(Color.WHITE)
            } else {
                pixel.setColor(currentColor)
            }
            pixelChangeListener?.onPixelChanged(row, col, pixel.getColor())
        }
    }

    fun setDrawingColor(color: Int) {
        currentColor = color
        isErasing = false
    }

    fun setErasing(erasing: Boolean) {
        isErasing = erasing
    }

    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        this.pixelChangeListener = listener
    }

    fun getPixelColors(): Array<Array<IntArray>> {
        val colors = Array(rows) { Array(cols) { IntArray(3) } }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                if (index < pixelViews.size) {
                    colors[i][j] = pixelViews[index].getColorArray()
                }
            }
        }
        return colors
    }

    fun setPixelColors(colors: Array<Array<IntArray>>) {
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                if (i < colors.size && j < colors[i].size) {
                    val index = i * cols + j
                    if (index < pixelViews.size) {
                        pixelViews[index].setColorFromArray(colors[i][j])
                    }
                }
            }
        }
    }

    fun clearGrid() {
        // 清空前保存状态
        saveState()
        for (pixel in pixelViews) {
            pixel.setColor(Color.WHITE)
        }
    }

    fun toggleBorders(show: Boolean) {
        for (pixel in pixelViews) {
            pixel.setShowBorder(show)
        }
    }

    private fun getChildren(): List<View> {
        val children = mutableListOf<View>()
        for (i in 0 until childCount) {
            children.add(getChildAt(i))
        }
        return children
    }

    // 保存当前状态到撤销栈
    private fun saveState() {
        if (isUndoRedoOperation) return

        val currentState = getPixelColors()
        undoStack.push(currentState)
        redoStack.clear() // 新的操作会清除重做历史

        // 通知历史状态变化
        pixelChangeListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d("PixelGridView", "State saved. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
    }

    // 撤销操作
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
        pixelChangeListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d("PixelGridView", "Undo performed. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
        return true
    }

    // 重做操作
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
        pixelChangeListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d("PixelGridView", "Redo performed. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
        return true
    }

    // 检查是否可以撤销
    fun canUndo(): Boolean {
        return undoStack.size > 1 // 至少有一个操作可以撤销（除了初始状态）
    }

    // 检查是否可以重做
    fun canRedo(): Boolean {
        return redoStack.isNotEmpty()
    }
}