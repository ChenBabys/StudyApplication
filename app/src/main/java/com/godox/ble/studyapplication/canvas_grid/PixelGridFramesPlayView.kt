package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.PixelPlayViewImpl
import com.godox.ble.studyapplication.canvas_grid.manager.SimpleBarrameManager
import com.godox.ble.studyapplication.canvas_grid.modeByOther.GLPixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByOther.PixelGridView
import com.godox.ble.studyapplication.canvas_grid.modeByOther.TexturePixelGridView
import com.godox.ble.studyapplication.canvas_grid.util.CharMatrixLoader
import kotlin.compareTo
import kotlin.div
import kotlin.math.max
import kotlin.math.min
import kotlin.text.compareTo
import kotlin.times
import kotlin.unaryMinus


/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 用于播放多帧格子动画的
 */
class PixelGridFramesPlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ViewGroup(context, attrs, defStyleAttr), PixelPlayViewImpl {
    private val TAG = "PixelGridFramesPlayView"

    private val pixelGridView = TexturePixelGridView(context)
    private var frames: MutableList<Array<IntArray>> = mutableListOf()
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

    // 滚动相关参数,初始滚动数值，是首帧居中开始
    private var scrollOffset = 0
    private var isScrollingLoop = true // 是否循环滚动
    private var textSpacing = 2 // 文本之间的间距（列数）

    init {
        pixelGridView.setTouchDrawEnable(false)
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
                            return
                        }
                        currentFrame = (currentFrame + 1) % frames.size
                    }
                    handler.postDelayed(this, frameDelay)
                }

                PlayMode.SCROLLING_TEXT -> {
                    drawMultiFrameScrolling()

                    // 根据滚动方向更新偏移量
                    scrollOffset = scrollOffset + 1

                    // 检查是否需要重置
                    checkAndResetScroll()
                    handler.postDelayed(this, frameDelay)
                }
            }
        }
    }

    /**
     * 获取当前画布尺寸下的每帧像素数
     */
    private fun getPixelsPerFrame(): Int {
        val canvasRows = pixelGridView.getRow()
        val canvasCols = pixelGridView.getCols()
        return canvasRows * canvasCols
    }

    /**
     * 获取当前画布的行数（帧高度）
     */
    private fun getFrameHeight(): Int {
        return pixelGridView.getRow()
    }

    /**
     * 获取当前画布的列数（帧宽度）
     */
    private fun getFrameWidth(): Int {
        return pixelGridView.getCols()
    }

    /**
     * 设置帧数据
     */
    override fun setFrames(newFrames: List<Array<IntArray>>) {
        clearCanvas()
        frames.clear()
        frames.addAll(newFrames)
        currentFrame = 0

        // 验证帧尺寸
        validateFrameSizes()

        // 重置滚动位置
        resetScrollPosition()
    }

    override fun getFrames(): List<Array<IntArray>> {
        return frames
    }

    /**
     * 验证帧尺寸是否匹配当前画布
     */
    private fun validateFrameSizes() {
        val pixelsPerFrame = getPixelsPerFrame()
        frames.forEachIndexed { index, frame ->
            if (frame.size != pixelsPerFrame) {
                Log.w(TAG, "Frame $index size mismatch: expected $pixelsPerFrame (${getFrameHeight()}x${getFrameWidth()}), got ${frame.size}")
            }
        }
    }

    /**
     * 设置帧率
     */
    override fun setFrameRate(fps: Int) {
        var delay = 1000L / fps
        if (delay < 16L) {
            delay = 16L
        }
        frameDelay = delay
    }

    /**
     * 是否重复播放（仅对FRAME_ANIMATION模式有效）
     */
    override fun setRepeatPlay(isRepeat: Boolean) {
        this.isRepeatPlay = isRepeat
    }

    /**
     * 播放动画
     */
    override fun play() {
        if (isPlaying) return

        if (frames.isEmpty()) return

        isPlaying = true
        handler.post(frameRunnable)
    }

    /**
     * 暂停
     */
    override fun pause() {
        if (!isPlaying) return
        isPlaying = false
        handler.removeCallbacks(frameRunnable)
    }

    /**
     * 停止并重置
     */
    override fun stop() {
        isPlaying = false
        currentFrame = 0
        resetScrollPosition()

        when (playMode) {
            PlayMode.FRAME_ANIMATION -> {
                if (frames.isNotEmpty()) showFrame(0)
            }

            PlayMode.SCROLLING_TEXT -> {
                drawMultiFrameScrolling()
            }
        }

        handler.removeCallbacks(frameRunnable)
    }

    /**
     * 显示指定帧
     */
    override fun showFrame(frameIndex: Int) {
        if (frameIndex in frames.indices) {
            pixelGridView.setPixelColors(frames[frameIndex])
            currentFrame = frameIndex
        }
    }

    //***********************************字幕滚动相关******************************//

    /**
     * 切换到字幕滚动模式
     */
    fun switchToScrollingMode(
        loop: Boolean = true,
        spacing: Int = 0,
    ) {
        pause()
        playMode = PlayMode.SCROLLING_TEXT

        isScrollingLoop = loop
        this.textSpacing = spacing

        // 重置滚动位置
        resetScrollPosition()
        currentFrame = 0
        pixelGridView.clearPixelGrid()
        if (frames.isNotEmpty()) {
            showFrame(0)
        }
    }

    /**
     * 切换到帧动画模式
     */
    fun switchToFrameAnimation() {
        pause()
        playMode = PlayMode.FRAME_ANIMATION
        currentFrame = 0
        pixelGridView.clearPixelGrid()
        if (frames.isNotEmpty()) {
            showFrame(0)
        }
    }

    /**
     * 设置文本间距
     */
    fun setTextSpacing(spacing: Int) {
        if (playMode == PlayMode.SCROLLING_TEXT) {
            this.textSpacing = max(0, spacing)
            resetScrollPosition()
        }
    }

    /**
     * 设置字幕滚动参数
     */
    fun setScrollingParams(
        fps: Int? = null,
        loop: Boolean? = null,
        spacing: Int? = null,
    ) {
        if (playMode == PlayMode.SCROLLING_TEXT) {
            fps?.let { setFrameRate(it) }
            loop?.let { isScrollingLoop = it }
            spacing?.let { textSpacing = max(0, it) }
        }
    }

    /**
     * 多帧滚动绘制 - 动态适配画布尺寸
     */
    private fun drawMultiFrameScrolling() {
        if (frames.isEmpty()) return

        val canvasRows = pixelGridView.getRow()
        val canvasCols = pixelGridView.getCols()
        val totalPixels = canvasRows * canvasCols
        val frameWidth = canvasCols
        val frameHeight = canvasRows
        // val pixelsPerFrame = frameWidth * frameHeight

        // 背景颜色
        val bgColor = pixelGridView.getGridBgColor()
        val bgRGB = intArrayOf(
            Color.red(bgColor),
            Color.green(bgColor),
            Color.blue(bgColor),
        )

        // 初始化缓冲区
        val frameBuffer = Array(totalPixels) { bgRGB.copyOf() }

        // 计算文本垂直居中位置
        val topRow = max(0, (canvasRows - frameHeight) / 2)
        val bottomRow = min(topRow + frameHeight, canvasRows)

        // 计算每帧的宽度（包括间距）
        val frameTotalWidth = frameWidth + textSpacing

        // 遍历所有帧，绘制可见部分
        for (frameIndex in frames.indices) {
            val frame = frames[frameIndex]

            // 不要这句，会影响小图的字幕播放
            // if (frame.size != pixelsPerFrame) continue

            // 计算这一帧在合并坐标系中的起始列
            val frameStartCol = frameIndex * frameTotalWidth

            // 计算这一帧在屏幕上的可见范围
            val visibleStartCol = frameStartCol - scrollOffset

            // 如果这一帧完全不在屏幕内，跳过
            if (visibleStartCol + frameWidth <= 0 || visibleStartCol >= canvasCols) {
                continue
            }

            // 绘制这一帧的可见部分
            for (row in 0 until frameHeight) {
                val screenRow = topRow + row
                if (screenRow >= canvasRows) break

                for (col in 0 until frameWidth) {
                    val screenCol = visibleStartCol + col

                    // 检查是否在屏幕范围内
                    if (screenCol in 0 until canvasCols) {
                        val pixelIndex = screenRow * canvasCols + screenCol
                        val framePixelIndex = row * frameWidth + col

                        if (framePixelIndex < frame.size) {
                            val sourceColor = frame[framePixelIndex]
                            if (sourceColor.size >= 3) {
                                frameBuffer[pixelIndex][0] = sourceColor[0]
                                frameBuffer[pixelIndex][1] = sourceColor[1]
                                frameBuffer[pixelIndex][2] = sourceColor[2]
                            }
                        }
                    }
                }
            }
        }

        pixelGridView.setPixelColors(frameBuffer)
    }

    /**
     * 检查并重置滚动
     */
    private fun checkAndResetScroll() {
        val canvasWidth = pixelGridView.getCols()
        val totalFrames = frames.size
        val frameWidth = canvasWidth
        val frameTotalWidth = frameWidth + textSpacing

        // 计算所有帧的总宽度（最后一帧没有右边的间距）
        val totalContentWidth = totalFrames * frameWidth + (totalFrames - 1) * textSpacing

        // 从左到右：当第一帧完全移出屏幕时重置
        if (scrollOffset >= totalContentWidth) {
            if (isScrollingLoop) {
                scrollOffset = -canvasWidth / 2
            } else {
                isPlaying = false
            }
        }
    }

    /**
     * 重置滚动位置
     */
    private fun resetScrollPosition() {
        val canvasWidth = pixelGridView.getCols()
        val totalFrames = frames.size
        val frameWidth = canvasWidth
        val totalContentWidth = totalFrames * frameWidth + (totalFrames - 1) * textSpacing

        // scrollOffset = -canvasWidth  // 从左侧外开始
        scrollOffset = -canvasWidth / 2  // 从左侧居中开始

        Log.d(TAG, "Reset scroll: offset=$scrollOffset, contentWidth=$totalContentWidth")
    }

    /**
     * 获取当前滚动状态
     */
    fun getScrollingState(): ScrollingState {
        val totalFrames = frames.size
        val frameWidth = pixelGridView.getCols()
        val frameHeight = pixelGridView.getRow()
        val totalContentWidth = totalFrames * frameWidth + (totalFrames - 1) * textSpacing

        return ScrollingState(
            isPlaying = isPlaying,
            currentFrame = currentFrame,
            totalFrames = totalFrames,
            scrollOffset = scrollOffset,
            isLoop = isScrollingLoop,
            fps = (1000 / frameDelay).toInt(),
            spacing = textSpacing,
            contentWidth = totalContentWidth,
            frameWidth = frameWidth,
            frameHeight = frameHeight,
        )
    }

    /**
     * 测试滚动显示
     */
    fun testScrollDisplay() {
        pause()

        val frameWidth = pixelGridView.getCols()
        val frameHeight = pixelGridView.getRow()

        Log.d(TAG, "=== Test Scroll Display ===")
        Log.d(TAG, "Frames count: ${frames.size}")
        Log.d(TAG, "Frame width: $frameWidth, height: $frameHeight")
        Log.d(TAG, "Text spacing: $textSpacing")
        Log.d(TAG, "Scroll offset: $scrollOffset")

        // 立即绘制一帧看看
        drawMultiFrameScrolling()
    }

    /**
     * 设置滚动循环模式
     */
    fun setScrollingLoop(loop: Boolean) {
        if (playMode == PlayMode.SCROLLING_TEXT) {
            isScrollingLoop = loop
        }
    }

    /**
     * 清空画布
     */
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

    @Deprecated("播放器这边这几个方法可以不用，这是单帧的")
    override fun getPixelColors(): Array<IntArray> {
        return pixelGridView.getPixelColors()
    }

    @Deprecated("播放器这边这几个方法可以不用，这是单帧的")
    override fun getPixelColorsReplaceNewBgColor(newBgColor: Int): Array<IntArray> {
        return pixelGridView.getPixelColorsReplaceNewBgColor(newBgColor)
    }

    @Deprecated("播放器这边这几个方法可以不用，这是单帧的")
    override fun setPixelColors(colors: Array<IntArray>) {
        // pixelGridView.setPixelColors(colors)
    }

    /**
     * 检查是否正在播放
     */
    override fun isPlaying(): Boolean = isPlaying

    /**
     * 获取当前播放模式
     */
    fun getPlayMode(): PlayMode = playMode

    /**
     * 释放资源
     */
    override fun release() {
        stop()
        frames.clear()
        handler.removeCallbacksAndMessages(null)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val left = paddingLeft
        val top = paddingTop
        val right = width - paddingRight
        val bottom = height - paddingBottom
        pixelGridView.layout(left, top, right, bottom)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    fun getPlaybackState(): PlaybackState {
        return PlaybackState(
            isPlaying = isPlaying,
            currentFrame = currentFrame,
            totalFrames = frames.size,
            playMode = playMode,
            scrollOffset = scrollOffset,
            isScrollingLoop = isScrollingLoop,
        )
    }

    /**
     * 获取当前画布尺寸
     */
    fun getCanvasSize(): Pair<Int, Int> = Pair(getRow(), getCols())

    /**
     * 播放状态数据类
     */
    data class PlaybackState(
        val isPlaying: Boolean,
        val currentFrame: Int,
        val totalFrames: Int,
        val playMode: PlayMode,
        val scrollOffset: Int,
        val isScrollingLoop: Boolean,
    )

    /**
     * 滚动状态数据类
     */
    data class ScrollingState(
        val isPlaying: Boolean,
        val currentFrame: Int,
        val totalFrames: Int,
        val scrollOffset: Int,
        val isLoop: Boolean,
        val fps: Int,
        val spacing: Int,
        val contentWidth: Int,
        val frameWidth: Int,
        val frameHeight: Int,
    )
}