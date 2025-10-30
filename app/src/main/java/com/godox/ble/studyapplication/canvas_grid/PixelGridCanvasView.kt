package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.CommonConfigImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelCanvasChangeListener
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import com.godox.ble.studyapplication.canvas_grid.impl.PixelCanvasViewImpl
import com.godox.ble.studyapplication.canvas_grid.modeByOpenGL.GLPixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeBySurface.SurfacePixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByTexture.TexturePixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByViewCanvas.ChunkedPixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByViewCanvas.PixelGridView
import java.util.Stack

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 可以绘制、编辑的格子布局
 */
class PixelGridCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), PixelCanvasViewImpl, CommonConfigImpl {
    private val TAG = "PixelGridCanvasView"

    private val pixelGridView = GLPixelGridView(context)

    // 撤销和重做栈
    private val undoStack = Stack<Array<Array<IntArray>>>()
    private val redoStack = Stack<Array<Array<IntArray>>>()
    private var isUndoRedoOperation = false
    private var pixelCanvasChangeListener: OnPixelCanvasChangeListener? = null

    init {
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


    override fun getPixelColors(): Array<Array<IntArray>> {
        return pixelGridView.getPixelColors()
    }

    override fun setPixelColors(colors: Array<Array<IntArray>>) {
        pixelGridView.setPixelColors(colors)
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