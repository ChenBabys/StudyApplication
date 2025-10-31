package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.CommonConfigImpl
import com.godox.ble.studyapplication.canvas_grid.modeByOpenGL.GLPixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeBySurface.SurfacePixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByTexture.TexturePixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByViewCanvas.ChunkedPixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByViewCanvas.PixelGridView


/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 用于播放多帧格子动画的
 */
class PixelGridFramesPlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), CommonConfigImpl {
    private val TAG = "PixelGridFramesPlayView"

    private val pixelGridView = TexturePixelGridView(context)
    private var frames: List<Array<Array<IntArray>>> = emptyList()
    private var currentFrame = 0
    private var isPlaying = false
    private var isRepeatPlay = true
    private var frameDelay = 100L
    private val handler = Handler(Looper.getMainLooper())

    init {
        pixelGridView.setRowAndCols(12, 12)
        pixelGridView.setTouchDrawEnable(false)
        // 添加到父布局
        addView(pixelGridView)
    }

    private val frameRunnable = object : Runnable {
        override fun run() {
            if (isPlaying && frames.isNotEmpty()) {
                showFrame(currentFrame)
                // onFrameChanged?.invoke(currentFrame, frames.size)
                if (currentFrame >= frames.size - 1 && !isRepeatPlay) {
                    return
                }
                currentFrame = (currentFrame + 1) % frames.size
                handler.postDelayed(this, frameDelay)
            }
        }
    }

    /**
     * 设置帧数据
     */
    fun setFrames(newFrames: List<Array<Array<IntArray>>>) {
        frames = newFrames
        currentFrame = 0
    }

    /**
     * 设置帧率
     * 最小符合系统的16帧
     */
    fun setFrameRate(fps: Int) {
        var delay = 1000L / fps
        if (delay < 16L) {
            delay = 16L
        }
        frameDelay = delay
    }

    /**
     * 是否重复播放
     */
    fun setRepeatPlay(isRepeat: Boolean) {
        this.isRepeatPlay = isRepeat
    }

    /**
     * 播放动画
     */
    fun play() {
        if (frames.isEmpty() || isPlaying) return

        isPlaying = true
        //disableUserInteractions()
        //onPlayStateChanged?.invoke(true)
        handler.post(frameRunnable)
    }

    /**
     * 暂停
     */
    fun pause() {
        if (!isPlaying) return

        isPlaying = false
//        enableUserInteractions()
//        onPlayStateChanged?.invoke(false)
        handler.removeCallbacks(frameRunnable)
    }

    // 停止并重置
    fun stop() {
        isPlaying = false
        currentFrame = 0
//        enableUserInteractions()
//        onPlayStateChanged?.invoke(false)
        handler.removeCallbacks(frameRunnable)
        // 显示第一帧
        if (frames.isNotEmpty()) {
            showFrame(0)
        }
    }

    /**
     * 显示指定帧
     */
    fun showFrame(frameIndex: Int) {
        if (frameIndex in frames.indices) {
            pixelGridView.setPixelColors(frames[frameIndex])
            currentFrame = frameIndex
            //    onFrameChanged?.invoke(frameIndex, frames.size)
        }
    }


    override fun setRowAndCols(rows: Int, cols: Int) {
        pixelGridView.setRowAndCols(rows, cols)
    }

    override fun showBorders(show: Boolean) {
        pixelGridView.showBorders(show)
    }

    /**
     * 检查是否正在播放
     */
    fun isPlaying(): Boolean = isPlaying

    // 获取当前状态
    fun getPlaybackState(): PlaybackState {
        return PlaybackState(
            isPlaying = isPlaying,
            currentFrame = currentFrame,
            totalFrames = frames.size,
//            isTouchEnabled = if (isPlaying) false else isTouchEnabled,
//            isUndoRedoEnabled = if (isPlaying) false else isUndoRedoEnabled
        )
    }

    /**
     * 释放资源
     */
    fun release() {
        stop()
        frames = emptyList()
        handler.removeCallbacksAndMessages(null)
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
        // 确保子View被测量,可不要
        //   if (childCount > 0) {
        //       val child = getChildAt(0)
        //       measureChild(child, widthMeasureSpec, heightMeasureSpec)
        //   }
    }

    /**
     * 播放状态数据类
     */
    data class PlaybackState(
        val isPlaying: Boolean,
        val currentFrame: Int,
        val totalFrames: Int,
//        val isTouchEnabled: Boolean,
//        val isUndoRedoEnabled: Boolean
    )

}