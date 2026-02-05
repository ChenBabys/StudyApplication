package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.PixelPlayViewImpl
import com.godox.ble.studyapplication.canvas_grid.manager.SimpleBarrameManager
import com.godox.ble.studyapplication.canvas_grid.modeByOther.GLPixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByOther.PixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByOther.TexturePixelGridView
import com.godox.ble.studyapplication.canvas_grid.util.CharMatrixLoader
import kotlin.math.max
import kotlin.math.min


/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 用于播放多帧格子动画的
 */
class PixelGridFramesPlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), PixelPlayViewImpl {
    private val TAG = "PixelGridFramesPlayView"

    private val pixelGridView = TexturePixelGridView(context)
    private var frames: List<Array<IntArray>> = emptyList()
    private var currentFrame = 0
    private var isPlaying = false
    private var isRepeatPlay = true
    private var frameDelay = 100L
    private val handler = Handler(Looper.getMainLooper())

    enum class PlayMode {
        FRAME_ANIMATION,  // 原位帧动画播放，默认
        SCROLLING_TEXT    // 字幕滚动
    }

    private var playMode = PlayMode.FRAME_ANIMATION

    // 用于字幕滚动的数据
    private var scrollingTextColors = emptyArray<IntArray>() // 12 x N

    private val mCharManager by lazy {
        SimpleBarrameManager(context)
    }

    //偏移量
    private var scrollOffset = 0

    init {
        pixelGridView.setTouchDrawEnable(false)
        // 添加到父布局
        addView(pixelGridView)
    }

    private val frameRunnable = object : Runnable {
        override fun run() {
            if (!isPlaying) return

            when (playMode) {
                PlayMode.FRAME_ANIMATION -> {
                    if (frames.isNotEmpty()) {
                        showFrame(currentFrame)
                        if (currentFrame >= frames.size - 1 && !isRepeatPlay) {
                            isPlaying = false
                            // onPlayStateChanged?.invoke(false)
                            return
                        }
                        currentFrame = (currentFrame + 1) % frames.size
                    }
                    handler.postDelayed(this, frameDelay)
                }

                PlayMode.SCROLLING_TEXT -> {
                    drawScrollingFrame()

                    scrollOffset-- // 向左移动一列

                    // 当完全移出左侧后，重新从右边出现
                    val textWidth = scrollingTextColors.getOrNull(0)?.size ?: 0
                    val canvasWidth = pixelGridView.getCols()

                    if (scrollOffset + textWidth < 0) {
                        scrollOffset = canvasWidth
                    }

                    handler.postDelayed(this, frameDelay)
                }
            }
        }
    }


    /**
     * 设置帧数据
     */
    override fun setFrames(newFrames: List<Array<IntArray>>) {
        frames = newFrames
        currentFrame = 0
    }

    /**
     * 设置帧率
     * 最小符合系统的16帧
     */
    override fun setFrameRate(fps: Int) {
        var delay = 1000L / fps
        if (delay < 16L) {
            delay = 16L
        }
        frameDelay = delay
    }

    /**
     * 是否重复播放
     */
    override fun setRepeatPlay(isRepeat: Boolean) {
        this.isRepeatPlay = isRepeat
    }

    /**
     * 播放动画
     */
    override fun play() {
        if (frames.isEmpty() || isPlaying) return

        isPlaying = true
        //disableUserInteractions()
        //onPlayStateChanged?.invoke(true)
        handler.post(frameRunnable)
    }

    /**
     * 暂停
     */
    override fun pause() {
        if (!isPlaying) return

        isPlaying = false
//        enableUserInteractions()
//        onPlayStateChanged?.invoke(false)
        handler.removeCallbacks(frameRunnable)
    }

    // 停止并重置
    override fun stop() {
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
    override fun showFrame(frameIndex: Int) {
        if (frameIndex in frames.indices) {
            pixelGridView.setPixelColors(frames[frameIndex])
            currentFrame = frameIndex
            //    onFrameChanged?.invoke(frameIndex, frames.size)
        }
    }

    //***********************************字幕相关******************************//

    /**
     * 启动字幕滚动播放
     * @param text 要显示的文字（支持数字、大小写字母）
     * @param fps 滚动速度（每秒移动几列）
     */
    fun startScrollingText(text: String, textColor: Int = Color.WHITE, fps: Int = 6) {
        pause() // 先暂停

        playMode = PlayMode.SCROLLING_TEXT
        scrollingTextColors = mCharManager.buildScrollingTextColors(
            text, textColor, pixelGridView.getGridBgColor()
        )
        scrollOffset = pixelGridView.getCols() // 从右侧开始进入

        setFrameRate(fps)
        play()
    }

    /**
     * 绘制当前滚动帧
     * 用不着清屏，直接处理即可
     */
    private fun drawScrollingFrame() {
        val canvasRows = pixelGridView.getRow()
        val canvasCols = pixelGridView.getCols()
        val totalPixels = canvasRows * canvasCols

        // 背景颜色
        val bgColor = pixelGridView.getGridBgColor()
        val bgRGB = intArrayOf(
            Color.red(bgColor),
            Color.green(bgColor),
            Color.blue(bgColor)
        )

        // 初始化缓冲区为背景色
        val frameBuffer = Array(totalPixels) { bgRGB.copyOf() }

        // 文本尺寸
        val fontHeight = mCharManager.getMatrixLoadLength()
        val textHeight = min(fontHeight, canvasRows)
        val textTotalWidth = scrollingTextColors.size / textHeight

        // 垂直居中
        val topRow = max(0, (canvasRows - fontHeight) / 2)

        // 绘制可见文本部分
        for (pixelIndex in 0 until totalPixels) {
            val row = pixelIndex / canvasCols
            val col = pixelIndex % canvasCols

            // 检查是否在文本显示区域
            if (row in topRow until (topRow + textHeight)) {
                val textRow = row - topRow
                val textCol = scrollOffset + col

                if (textCol in 0 until textTotalWidth) {
                    val textIndex = textRow * textTotalWidth + textCol
                    if (textIndex < scrollingTextColors.size) {
                        frameBuffer[pixelIndex] = scrollingTextColors[textIndex].copyOf()
                    }
                }
            }
        }

        pixelGridView.setPixelColors(frameBuffer)
    }

    fun switchToFrameAnimation() {
        pause()
        playMode = PlayMode.FRAME_ANIMATION
        pixelGridView.clearPixelGrid()
        if (frames.isNotEmpty()) {
            showFrame(0)
        }
    }

    fun clearCanvas() {
        pixelGridView.clearPixelGrid()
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

    override fun getGridBgColor(): Int {
        return pixelGridView.getGridBgColor()
    }

    override fun setGridBgColor(color: Int) {
        pixelGridView.setGridBgColor(color)
    }

    override fun setNotApplyIfPixelBlackColor(isNotApply: Boolean) {
        pixelGridView.setNotApplyIfPixelBlackColor(isNotApply)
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

    override fun setPixelColors(colors: Array<IntArray>) {
        pixelGridView.setPixelColors(colors)
    }

    /**
     * 检查是否正在播放
     */
    override fun isPlaying(): Boolean = isPlaying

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
    override fun release() {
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