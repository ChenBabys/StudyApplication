package com.godox.ble.studyapplication.canvas_grid.impl

/**
 * Author: ChenBabys
 * Date: 2025/11/18
 * Description: 格子播放器的实现接口
 */
interface PixelPlayViewImpl : CommonConfigImpl {
    fun showBorders(show: Boolean)
    fun isPlaying(): Boolean
    fun setFrameRate(fps: Int)
    fun setRepeatPlay(isRepeat: Boolean)
    fun play()
    fun pause()
    fun stop()
    fun setFrames(newFrames: List<Array<IntArray>>)
    fun getFrames(): List<Array<IntArray>>
    fun showFrame(frameIndex: Int)
    fun release()
}