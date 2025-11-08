package com.godox.ble.studyapplication.canvas_grid.manager

import android.util.Log
import com.godox.ble.studyapplication.canvas_grid.PixelGridCanvasView
import com.godox.ble.studyapplication.canvas_grid.impl.StackHistoryImpl
import java.util.Stack
import kotlin.text.clear

/**
 * Author: ChenBabys
 * Date: 2025/11/8
 * Description: 历史栈的记录，用于重做和撤销使用
 */
class StackHistoryManager(private val pixelCanvasView: PixelGridCanvasView) : StackHistoryImpl {
    private val TAG = "StackHistoryManager"

    // 撤销和重做栈
    private val undoStack = Stack<Array<Array<IntArray>>>()
    private val redoStack = Stack<Array<Array<IntArray>>>()
    private var isUndoRedoOperation = false
    private var mActionListener: ActionListener? = null

    /**
     * 撤销操作
     */
    override fun undo(): Boolean {
        if (undoStack.size <= 1) return false // 至少保留一个初始状态

        // 保存当前状态到重做栈
        redoStack.push(pixelCanvasView.getPixelColors())

        // 恢复到上一个状态
        val previousState = undoStack.pop()
        isUndoRedoOperation = true
        pixelCanvasView.setPixelColors(previousState)
        isUndoRedoOperation = false

        // 通知历史状态变化
        mActionListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d(TAG, "Undo performed. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
        return true
    }

    fun savePixelState() {
        if (isUndoRedoOperation) return

        val currentState = pixelCanvasView.getPixelColors()
        undoStack.push(currentState)
        redoStack.clear() // 新的操作会清除重做历史

        // 通知历史状态变化
        mActionListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d(TAG, "State saved. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
    }

    /**
     * 重做操作
     */
    override fun redo(): Boolean {
        if (redoStack.isEmpty()) return false

        // 保存当前状态到撤销栈
        undoStack.push(pixelCanvasView.getPixelColors())

        // 恢复到下一个状态
        val nextState = redoStack.pop()
        isUndoRedoOperation = true
        pixelCanvasView.setPixelColors(nextState)
        isUndoRedoOperation = false

        // 通知历史状态变化
        mActionListener?.onHistoryChanged(undoStack.isNotEmpty(), redoStack.isNotEmpty())

        Log.d(TAG, "Redo performed. Undo stack: ${undoStack.size}, Redo stack: ${redoStack.size}")
        return true
    }

    /**
     * 检查是否可以撤销
     */
    override fun canUndo(): Boolean {
        return undoStack.size > 1 // 至少有一个操作可以撤销（除了初始状态）
    }

    /**
     * 检查是否可以重做
     */
    override fun canRedo(): Boolean {
        return redoStack.isNotEmpty()
    }

    /**
     * 设置是否开启撤销重做功能
     */
    override fun setUndoRedoOperation(isUndoRedoOperation: Boolean) {
        this.isUndoRedoOperation = isUndoRedoOperation
    }

    override fun isUndoRedoOperation(): Boolean {
        return isUndoRedoOperation
    }

    fun setActionListener(mActionListener: ActionListener) {
        this.mActionListener = mActionListener
    }

    interface ActionListener {
        fun onHistoryChanged(undoAvailable: Boolean, redoAvailable: Boolean)
    }

}