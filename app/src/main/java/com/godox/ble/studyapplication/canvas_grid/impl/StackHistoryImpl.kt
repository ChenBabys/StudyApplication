package com.godox.ble.studyapplication.canvas_grid.impl

interface StackHistoryImpl {
    fun setUndoRedoOperation(isUndoRedoOperation: Boolean)
    fun isUndoRedoOperation(): Boolean
    fun canUndo(): Boolean
    fun canRedo(): Boolean
    fun redo(): Boolean
    fun undo(): Boolean
}