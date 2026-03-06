package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.DisabledViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelCanvasChangeListener
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import com.godox.ble.studyapplication.canvas_grid.impl.PixelCanvasViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.SelectionCanvasImpl
import com.godox.ble.studyapplication.canvas_grid.impl.StackHistoryImpl
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager.DragMode
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager.DragScopeType
import com.godox.ble.studyapplication.canvas_grid.manager.StackHistoryManager
import com.godox.ble.studyapplication.canvas_grid.manager.TransformManager
import com.godox.ble.studyapplication.canvas_grid.manager.TransformManager.TransformDetailType
import com.godox.ble.studyapplication.canvas_grid.modeByOther.GLPixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByOther.PixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByOther.TexturePixelGridView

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
) : ViewGroup(context, attrs, defStyleAttr), PixelCanvasViewImpl, SelectionCanvasImpl, StackHistoryImpl, DisabledViewImpl {
    private val TAG = "PixelGridCanvasView"

    private val pixelGridView = TexturePixelGridView(context)
    private val selectionManager = SelectionManager(this)
    private val stackHistoryManager = StackHistoryManager(this)
    private val transformManager = TransformManager(this)

    private var pixelCanvasChangeListener: OnPixelCanvasChangeListener? = null

    init {
        // 让ViewGroup调用onDraw
        // 但使用 dispatchDraw 时，setWillNotDraw(false) 是多余的
        //setWillNotDraw(false)

        pixelGridView.setTouchDrawEnable(true)
        pixelGridView.setOnPixelChangeListener(object : OnPixelChangeListener {
            override fun onPixelChanged(row: Int, col: Int, color: Int) {
                pixelCanvasChangeListener?.onPixelChanged(row, col, color)
            }

            override fun onSavePixelState() {
                savePixelState()
            }

            override fun onPixelsCleared() {
                pixelCanvasChangeListener?.onPixelsCleared()
            }
        })
        addView(pixelGridView)

        selectionManager.setActionListener(object : SelectionManager.ActionListener {
            override fun onPixelsMoved() {
                pixelCanvasChangeListener?.onPixelsMoved()
            }
        })
        stackHistoryManager.setActionListener(object : StackHistoryManager.ActionListener {
            override fun onHistoryChanged(undoAvailable: Boolean, redoAvailable: Boolean) {
                pixelCanvasChangeListener?.onHistoryChanged(undoAvailable, redoAvailable)
            }
        })
        transformManager.setActionListener(object : TransformManager.ActionListener {
            override fun onCanvasTransformed(transformType: TransformDetailType) {
                pixelCanvasChangeListener?.onCanvasTransformed(transformType)
            }
        })
    }

    /**
     * 分发事件
     */
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        return if (selectionManager.onTouchEvent(event)) {
            true
        } else {
            super.dispatchTouchEvent(event)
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
        if (selectionManager.hasSelection() &&
            getDragScopeType() == DragScopeType.AREA
        ) {
            drawSelection(canvas)
        }
    }

    /**
     * 画布变换
     */
    fun transformCanvas(transformType: TransformDetailType) {
        transformManager.transformCanvas(transformType)
    }

    /**
     * 保存当前状态到撤销栈
     */
    override fun savePixelState() {
        stackHistoryManager.savePixelState()
        pixelCanvasChangeListener?.onSavePixelState()
    }

    override fun setSelectionMode(enabled: Boolean) {
        selectionManager.setSelectionMode(enabled)
    }

    override fun isInSelectionMode(): Boolean {
        return selectionManager.isInSelectionMode()
    }

    // 设置拖拽模式
    override fun setDragMode(mode: DragMode) {
        this.selectionManager.setDragMode(mode)
    }

    override fun getDragMode(): DragMode {
        return selectionManager.getDragMode()
    }

    override fun setDragScopeType(type: DragScopeType) {
        selectionManager.setDragScopeType(type)
    }

    override fun getDragScopeType(): DragScopeType {
        return selectionManager.getDragScopeType()
    }

    override fun drawSelection(canvas: Canvas) {
        selectionManager.drawSelection(canvas)
    }

    fun endSelection(){
        selectionManager.confirmEndSelection()
    }

    fun cancelSelection(){
        selectionManager.cancelSelection()
    }

    override fun getGridBgColor(): Int {
        return pixelGridView.getGridBgColor()
    }

    override fun setLoopBoundaryEnabled(enabled: Boolean) {
        selectionManager.setLoopBoundaryEnabled(enabled)
    }

    override fun isLoopBoundaryEnabled(): Boolean {
        return selectionManager.isLoopBoundaryEnabled()
    }

    override fun setGridBgColor(color: Int) {
        pixelGridView.setGridBgColor(color)
    }

    override fun setNotApplyIfPixelBlackColor(isNotApply: Boolean) {
        pixelGridView.setNotApplyIfPixelBlackColor(isNotApply)
    }

    override fun clearSelection() {
        selectionManager.clearSelection()
    }

    /**
     * 清除选择区域（设置为背景色）
     */
//    fun clearSelectionArea() {
//        for (r in selectionManager.startRow..selectionManager.endRow) {
//            for (c in selectionManager.startCol..selectionManager.endCol) {
//                if (r in 0 until getRow() && c in 0 until getCols()) {
//                    setPixelColor(r, c, getBackgroundColor())
//                }
//            }
//        }
//    }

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

    override fun getPixelColors(): Array<IntArray> {
        return pixelGridView.getPixelColors()
    }

    override fun getPixelColorsReplaceNewBgColor(newBgColor: Int): Array<IntArray> {
        return pixelGridView.getPixelColorsReplaceNewBgColor(newBgColor)
    }

    override fun setPixelColors(colors: Array<IntArray>) {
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

    override fun setRowAndCols(rows: Int, cols: Int, disabledPixels: Set<Int>?) {
        pixelGridView.setRowAndCols(rows, cols, disabledPixels)
    }

    override fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int, disabledPixels: Set<Int>?) {
        pixelGridView.setRowAndColsAndBgColor(rows, cols, bgColor, disabledPixels)
    }

    override fun showBorders(show: Boolean) {
        pixelGridView.showBorders(show)
    }

    override fun setUndoRedoOperation(isUndoRedoOperation: Boolean) {
        stackHistoryManager.setUndoRedoOperation(isUndoRedoOperation)
    }

    override fun isUndoRedoOperation(): Boolean {
        return stackHistoryManager.isUndoRedoOperation()
    }

    override fun canUndo(): Boolean {
        return stackHistoryManager.canUndo()
    }

    override fun canRedo(): Boolean {
        return stackHistoryManager.canRedo()
    }

    override fun redo(): Boolean {
        return stackHistoryManager.redo()
    }

    override fun undo(): Boolean {
        return stackHistoryManager.undo()
    }

    override fun setCellEnabled(row: Int, col: Int, enabled: Boolean) {
        pixelGridView.setCellEnabled(row, col, enabled)
    }

    override fun setDisabledCells(indices: Set<Int>) {
        pixelGridView.setDisabledCells(indices)
    }

    override fun setDisabledCellsByRowCol(cells: List<Pair<Int, Int>>) {
        pixelGridView.setDisabledCellsByRowCol(cells)
    }

    override fun isCellDisabled(row: Int, col: Int): Boolean {
        return pixelGridView.isCellDisabled(row, col)
    }

    override fun clearDisabledCells() {
        pixelGridView.clearDisabledCells()
    }

    override fun getDisabledCellIndices(): Set<Int> {
        return pixelGridView.getDisabledCellIndices()
    }

    override fun getDisabledCellPositions(): List<Pair<Int, Int>> {
        return pixelGridView.getDisabledCellPositions()
    }

    override fun setDisabledCellColor(row: Int, col: Int, color: Int) {
        pixelGridView.setDisabledCellColor(row, col, color)
    }

    override fun setAllDisabledCellsColor(color: Int) {
        pixelGridView.setAllDisabledCellsColor(color)
    }
}