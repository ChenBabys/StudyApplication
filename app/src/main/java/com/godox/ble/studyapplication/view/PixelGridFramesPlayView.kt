//package com.godox.ble.studyapplication.view
//
//class PixelGridFramesPlayView @JvmOverloads constructor(
//    context: Context,
//    attrs: AttributeSet? = null,
//    defStyleAttr: Int = 0
//) : ViewGroup(context, attrs, defStyleAttr), CommonConfigImpl {
//
//    private val TAG = "PixelGridFramesPlayView"
//
//    private val pixelGridView = GLPixelGridView(context)
//    private var frames: List<Array<Array<IntArray>>> = emptyList()
//    private var currentFrame = 0
//    private var isPlaying = false
//    private var isRepeatPlay = true
//    private var frameDelay = 100L
//    private val handler = Handler(Looper.getMainLooper())
//
//    // 🔔 新增：播放模式
//    enum class PlayMode {
//        FRAME_ANIMATION,  // 普通帧播放
//        SCROLLING_TEXT    // 跑马灯字幕
//    }
//
//    private var playMode = PlayMode.FRAME_ANIMATION
//
//    // 🔔 新增：用于字幕滚动的数据
//    private var textPixels = listOf<BooleanArray>()  // 7 行，多列
//    private var scrollOffset = 0
//    private val textColor = Color.WHITE
//    private val bgColor = Color.BLACK
//
//    init {
//        pixelGridView.setRowAndCols(12, 12)
//        pixelGridView.setTouchDrawEnable(false)
//        addView(pixelGridView)
//    }
//
//    // 🆕 字体点阵库（5x7）
//    private val fontMap = mapOf(
//        'A' to listOf(
//            booleanArrayOf(false, true,  true,  true,  false),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  true,  true,  true,  true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        'B' to listOf(
//            booleanArrayOf(true,  true,  true,  true,  false),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  true,  true,  true,  false),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  true,  true,  true,  false),
//            booleanArrayOf(false, false, false, false, false),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        'C' to listOf(
//            booleanArrayOf(false, true,  true,  true,  true),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(false, true,  true,  true,  true),
//            booleanArrayOf(false, false, false, false, false),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        'D' to listOf(
//            booleanArrayOf(true,  true,  true,  true,  false),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  true,  true,  true,  false),
//            booleanArrayOf(false, false, false, false, false),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        'E' to listOf(
//            booleanArrayOf(true,  true,  true,  true,  true),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  true,  true,  false, false),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  true,  true,  true,  true),
//            booleanArrayOf(false, false, false, false, false),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        'H' to listOf(
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  true,  true,  true,  true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        'L' to listOf(
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  false, false, false, false),
//            booleanArrayOf(true,  true,  true,  true,  true),
//            booleanArrayOf(false, false, false, false, false),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        'O' to listOf(
//            booleanArrayOf(false, true,  true,  true,  false),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(true,  false, false, false, true),
//            booleanArrayOf(false, true,  true,  true,  false),
//            booleanArrayOf(false, false, false, false, false),
//            booleanArrayOf(false, false, false, false, false)
//        ),
//        ' ' to List(7) { BooleanArray(5) { false } },
//        // 可继续扩展...
//    )
//
//    // 🆕 构建文本像素矩阵（横向拼接）
//    private fun buildTextPixels(text: String): List<BooleanArray> {
//        val rows = MutableList(7) { mutableListOf<Boolean>() }
//
//        for (char in text.uppercase()) {
//            val pixels = fontMap[char] ?: fontMap[' ']!!
//            for (i in 0..6) {
//                rows[i].addAll(pixels[i].toList())
//            }
//            // 字符间加一列空隙
//            for (i in 0..6) {
//                rows[i].add(false)
//            }
//        }
//
//        return rows.map { it.toBooleanArray() }
//    }
//
//    // 🆕 绘制当前滚动帧
//    private fun drawScrollingTextFrame() {
//        val canvasRows = min(pixelGridView.getRow(), 7) // 最多显示7行
//        val canvasCols = pixelGridView.getCols()
//
//        // 清屏
//        for (r in 0 until canvasRows) {
//            for (c in 0 until canvasCols) {
//                pixelGridView.setPixelColor(r, c, bgColor)
//            }
//        }
//
//        // 绘制当前可见部分
//        for (rowIndex in 0 until canvasRows) {
//            val row = textPixels.getOrNull(rowIndex) ?: continue
//            for (colIndex in row.indices) {
//                val screenCol = scrollOffset + colIndex
//                if (screenCol in 0 until canvasCols && row[colIndex]) {
//                    pixelGridView.setPixelColor(rowIndex, screenCol, textColor)
//                }
//            }
//        }
//    }
//
//    // 🔁 主运行逻辑（根据模式执行不同任务）
//    private val frameRunnable = object : Runnable {
//        override fun run() {
//            if (!isPlaying) return
//
//            when (playMode) {
//                PlayMode.FRAME_ANIMATION -> {
//                    if (frames.isNotEmpty()) {
//                        showFrame(currentFrame)
//                        if (currentFrame >= frames.size - 1 && !isRepeatPlay) {
//                            isPlaying = false
////                            onPlayStateChanged?.invoke(false)
//                            return
//                        }
//                        currentFrame = (currentFrame + 1) % frames.size
//                    }
//                    handler.postDelayed(this, frameDelay)
//                }
//
//                PlayMode.SCROLLING_TEXT -> {
//                    drawScrollingTextFrame()
//                    pixelGridView.requestSelfInvalidate()
//
//                    scrollOffset--
//                    val totalWidth = textPixels.getOrNull(0)?.size ?: 0
//                    val canvasWidth = pixelGridView.getCols()
//
//                    // 完全移出左侧后，从右侧重新进入
//                    if (scrollOffset + totalWidth < 0) {
//                        scrollOffset = canvasWidth
//                    }
//
//                    handler.postDelayed(this, frameDelay)
//                }
//            }
//        }
//    }
//
//    // ✅ 设置帧数据（原功能不变）
//    fun setFrames(newFrames: List<Array<Array<IntArray>>>) {
//        frames = newFrames
//        currentFrame = 0
//        if (playMode == PlayMode.FRAME_ANIMATION && !isPlaying) {
//            showFrame(0)
//        }
//    }
//
//    // ✅ 设置帧率（通用）
//    fun setFrameRate(fps: Int) {
//        var delay = 1000L / fps.coerceAtLeast(1)
//        if (delay < 16L) delay = 16L
//        frameDelay = delay
//    }
//
//    // ✅ 是否重复播放（仅对帧动画有效）
//    fun setRepeatPlay(isRepeat: Boolean) {
//        this.isRepeatPlay = isRepeat
//    }
//
//    // ✅ 播放（根据当前模式启动）
//    fun play() {
//        if (isPlaying) return
//
//        isPlaying = true
////        onPlayStateChanged?.invoke(true)
//
//        when (playMode) {
//            PlayMode.FRAME_ANIMATION -> {
//                if (frames.isEmpty()) {
//                    isPlaying = false
//                    return
//                }
//                currentFrame = currentFrame % frames.size
//            }
//            PlayMode.SCROLLING_TEXT -> {
//                scrollOffset = pixelGridView.getCols() // 从右边开始
//            }
//        }
//
//        handler.post(frameRunnable)
//    }
//
//    // ✅ 暂停
//    fun pause() {
//        if (!isPlaying) return
//        isPlaying = false
////        onPlayStateChanged?.invoke(false)
//        handler.removeCallbacks(frameRunnable)
//    }
//
//    // ✅ 停止
//    fun stop() {
//        isPlaying = false
//        handler.removeCallbacks(frameRunnable)
//
//        when (playMode) {
//            PlayMode.FRAME_ANIMATION -> {
//                currentFrame = 0
//                if (frames.isNotEmpty()) {
//                    showFrame(0)
//                }
//            }
//            PlayMode.SCROLLING_TEXT -> {
//                // 可选：停止时清屏或保留最后一帧
//                clearCanvas()
//            }
//        }
//    }
//
//    // ✅ 显示指定帧（原功能）
//    fun showFrame(frameIndex: Int) {
//        if (frameIndex in frames.indices) {
//            pixelGridView.setPixelColors(frames[frameIndex])
//            currentFrame = frameIndex
//        }
//    }
//
//    // 🆕 启动字幕滚动播放
//    fun startScrollingText(text: String, fps: Int = 6) {
//        pause() // 先暂停任何播放
//
//        playMode = PlayMode.SCROLLING_TEXT
//        textPixels = buildTextPixels(text.take(10)) // 限制长度
//        scrollOffset = pixelGridView.getCols() // 从右侧开始
//
//        setFrameRate(fps)
//        play()
//    }
//
//    // 🆕 切换回帧动画模式
//    fun switchToFrameAnimation() {
//        pause()
//        playMode = PlayMode.FRAME_ANIMATION
//        clearCanvas()
//        if (frames.isNotEmpty()) {
//            showFrame(0)
//        }
//    }
//
//    // 🛠️ 辅助：清屏
//    private fun clearCanvas() {
//        val blank = Array(pixelGridView.getRow()) {
//            Array(pixelGridView.getCols()) {
//                intArrayOf(Color.red(bgColor), Color.green(bgColor), Color.blue(bgColor))
//            }
//        }
//        pixelGridView.setPixelColors(blank)
//        pixelGridView.requestSelfInvalidate()
//    }
//
//    // 其他已有方法保持不变...
//    override fun setRowAndCols(rows: Int, cols: Int) {
//        pixelGridView.setRowAndCols(rows, cols)
//    }
//
//    override fun showBorders(show: Boolean) {
//        pixelGridView.showBorders(show)
//    }
//
//    fun getRow(): Int = pixelGridView.getRow()
//    fun getCols(): Int = pixelGridView.getCols()
//
//    fun isPlaying(): Boolean = isPlaying
//
//    fun getPlaybackState(): PlaybackState {
//        return PlaybackState(
//            isPlaying = isPlaying,
//            currentFrame = currentFrame,
//            totalFrames = frames.size,
////            isTouchEnabled = if (isPlaying) false else isTouchEnabled,
////            isUndoRedoEnabled = if (isPlaying) false else isUndoRedoEnabled
//        )
//    }
//
//    fun release() {
//        stop()
//        frames = emptyList()
//        handler.removeCallbacksAndMessages(null)
//    }
//
//    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
//        val left = paddingLeft
//        val top = paddingTop
//        val right = width - paddingRight
//        val bottom = height - paddingBottom
//        pixelGridView.layout(left, top, right, bottom)
//    }
//
//    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
//        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
//    }
//
//    data class PlaybackState(
//        val isPlaying: Boolean,
//        val currentFrame: Int,
//        val totalFrames: Int,
////        val isTouchEnabled: Boolean,
////        val isUndoRedoEnabled: Boolean
//    )
//}