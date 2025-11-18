package com.godox.ble.studyapplication.canvas_grid

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.ViewGroup
import com.godox.ble.studyapplication.canvas_grid.impl.PixelPlayViewImpl
import com.godox.ble.studyapplication.canvas_grid.modeByOther.GLPixelGridView
import com.godox.ble.studyapplication.canvas_grid.util.CharMatrixGenerator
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

    private val pixelGridView = GLPixelGridView(context)
    private var frames: List<Array<Array<IntArray>>> = emptyList()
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
    private var scrollingTextColors = emptyArray<Array<IntArray>>() // 12 x N

    // private val charMatrix = CharMatrixGenerator()

    private val charMatrix by lazy {
        CharMatrixLoader(context).load(
            CharMatrixLoader.MatrixType.Matrix12x12
        )
    }

    // 支持10x10和12x12
    private val charMatrixLength = 12

    //偏移量
    private var scrollOffset = 0

    init {
        pixelGridView.setRowAndCols(12, 12)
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
    override fun setFrames(newFrames: List<Array<Array<IntArray>>>) {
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
        scrollingTextColors = buildScrollingTextColors(text, textColor)
        scrollOffset = pixelGridView.getCols() // 从右侧开始进入

        setFrameRate(fps)
        play()
    }

    /**
     * 将字符串转换为一个超宽的 12xN 颜色矩阵（每一列是一个 IntArray[3] RGB 值）
     */
    private fun buildScrollingTextColors(text: String, textColor: Int = Color.WHITE): Array<Array<IntArray>> {
        val height = charMatrixLength
        var totalWidth = 0
        val charDataList = mutableListOf<Pair<Array<Array<IntArray>>, Int>>() // (colors, width)

        val spaceWidth = 2 // 字符间隔宽度
        val curBackGroundColor = pixelGridView.getGridBgColor()
        for (char in text) {
            val matrix = charMatrix.getCharMatrix(char) ?: continue
            val colorArray = charMatrix.matrixToColorArray(matrix, textColor, curBackGroundColor) // 12x12
            charDataList.add(Pair(colorArray, charMatrixLength))
            totalWidth += charMatrixLength + spaceWidth
        }

        // 减去最后一个字符后的空隙
        if (totalWidth > 0 && text.length > 0) {
            totalWidth -= spaceWidth
        }

        // 创建最终的大矩阵：12 行 × totalWidth 列
        val bgColor = intArrayOf(
            Color.red(curBackGroundColor),
            Color.green(curBackGroundColor),
            Color.blue(curBackGroundColor)
        )
        val result = Array(height) { Array(totalWidth) { bgColor.copyOf() } }

        var xOffset = 0
        for ((colorArray, width) in charDataList) {
            for (y in 0 until height) {
                for (x in 0 until width) {
                    result[y][xOffset + x] = colorArray[y][x].copyOf()
                }
            }
            xOffset += width + spaceWidth
        }

        return result
    }

    /**
     * 绘制当前滚动帧
     * 用不着清屏，直接处理即可
     */
    private fun drawScrollingFrame() {
        val canvasRows = pixelGridView.getRow()
        val canvasCols = pixelGridView.getCols()
        val height = min(canvasRows, charMatrixLength)

        val fontHeight = charMatrixLength  // 字模高度固定为 12
        //val textColorWidth = scrollingTextColors.getOrNull(0)?.size ?: 0

        // 创建当前帧的完整缓冲区（黑底）
        val backGroundColor = pixelGridView.getGridBgColor()
        val frameBuffer = Array(canvasRows) { y ->
            Array(canvasCols) { x ->
                intArrayOf(
                    Color.red(backGroundColor),
                    Color.green(backGroundColor),
                    Color.blue(backGroundColor)
                )
            }
        }

        // 计算垂直居中起始行
        val verticalPadding = max(0, (canvasRows - fontHeight) / 2)
        //val visibleRows = min(fontHeight, canvasRows - verticalPadding)

        // 绘制当前可见部分
        for (row in 0 until height) {
            val rowData = scrollingTextColors.getOrNull(row) ?: continue
            for (col in rowData.indices) {
                val screenX = scrollOffset + col
                if (screenX in 0 until canvasCols) {
                    // 复制颜色值，防止引用共享
                    val colorArray = rowData[col].copyOf()
                    frameBuffer[verticalPadding + row][screenX] = colorArray
                }
            }
        }

        // 一次性刷新整个画面，避免闪烁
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

    override fun setRowAndCols(rows: Int, cols: Int) {
        pixelGridView.setRowAndCols(rows, cols)
    }

    override fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int) {
        pixelGridView.setRowAndColsAndBgColor(rows, cols, bgColor)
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