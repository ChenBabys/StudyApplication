package com.godox.ble.studyapplication.canvas_grid.manager

import android.util.Log
import com.godox.ble.studyapplication.canvas_grid.PixelGridCanvasView
import com.godox.ble.studyapplication.canvas_grid.util.flipHorizontal
import com.godox.ble.studyapplication.canvas_grid.util.flipVertical
import com.godox.ble.studyapplication.canvas_grid.util.rotateClockwise
import com.godox.ble.studyapplication.canvas_grid.util.rotateCounterClockwise


/**
 * Author: ChenBabys
 * Date: 2025/11/8
 * Description: 方向变换管理器
 */
class TransformManager(private val pixelCanvasView: PixelGridCanvasView) {
    private val TAG = "TransformManager"
    private var mActionListener: ActionListener? = null

    /**
     * 变换类型
     */
    enum class TransformDetailType {
        ROTATE_CLOCKWISE,     // 顺时针旋转90度
        ROTATE_COUNTERCLOCKWISE, // 逆时针旋转90度
        FLIP_HORIZONTAL,      // 水平翻转
        FLIP_VERTICAL         // 垂直翻转
    }


    /**
     * 画布变换
     */
    fun transformCanvas(transformType: TransformDetailType) {
        pixelCanvasView.savePixelState()

        val rows = pixelCanvasView.getRow()
        val cols = pixelCanvasView.getCols()

        val currentColors = pixelCanvasView.getPixelColors()
        val transformedColors = when (transformType) {
            TransformDetailType.ROTATE_CLOCKWISE -> currentColors.rotateClockwise(rows, cols)
            TransformDetailType.ROTATE_COUNTERCLOCKWISE -> currentColors.rotateCounterClockwise(rows, cols)
            TransformDetailType.FLIP_HORIZONTAL -> currentColors.flipHorizontal(rows, cols)
            TransformDetailType.FLIP_VERTICAL -> currentColors.flipVertical(rows, cols)
        }

        pixelCanvasView.setPixelColors(transformedColors)
        mActionListener?.onCanvasTransformed(transformType)

        Log.d(TAG, "Canvas transformed: $transformType")
    }


    fun setActionListener(mActionListener: ActionListener) {
        this.mActionListener = mActionListener
    }

    interface ActionListener {
        fun onCanvasTransformed(transformType: TransformDetailType)
    }

}