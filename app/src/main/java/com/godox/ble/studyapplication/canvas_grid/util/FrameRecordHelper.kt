package com.godox.ble.studyapplication.canvas_grid.util


/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 帮助用于录制帧数组的帮助类，可以将本次录制的数据保存到外部
 */
class FrameRecordHelper {
    private val recordedFrames = mutableListOf<Array<Array<IntArray>>>()
    private var maxFrames = 60 // 默认最大帧数
    private var isRecording = false
    private var currentFrameCount = 0

    companion object {
        val instance by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
            FrameRecordHelper()
        }
    }

    /**
     * 开始进入录制状态，初始化好资源
     * @param maxFrames 最大帧数，防止内存溢出
     */
    fun startRecording(maxFrames: Int = 60): Boolean {
        if (isRecording) {
            return false // 已经在录制中
        }
        // 设置合理的最大帧数限制,最多300帧防止OOM
        this.maxFrames = maxFrames.coerceIn(1, 300)
        recordedFrames.clear()
        isRecording = true
        currentFrameCount = 0
        return true
    }


    /**
     * 录制一帧
     */
    fun recordFrame(frame: Array<Array<IntArray>>): Boolean {
        if (!isRecording) {
            return false // 未开始录制
        }

        if (currentFrameCount >= maxFrames) {
            return false // 已达到最大帧数
        }

        // 检查内存状况
        if (isMemoryCritical()) {
            stopRecording()
            return false // 内存不足，停止录制
        }

        try {
            recordedFrames.add(frame.deepCopy())
            currentFrameCount++
            return true
        } catch (e: OutOfMemoryError) {
            // 内存溢出时清理并停止
            clearFrames()
            isRecording = false
            return false
        }
    }


    /**
     * 获取当前帧数和最大帧数
     */
    fun getFrameCountInfo(): Pair<Int, Int> = Pair(currentFrameCount, maxFrames)

    /**
     * 停止录制并获取所有帧
     */
    fun stopRecording(): List<Array<Array<IntArray>>> {
        isRecording = false
        // 用新数据拿出去，避免被clear
        val frames = recordedFrames.toList()
        clearFrames() // 释放内存
        return frames
    }

    /**
     * 获取当前录制状态
     */
    fun getRecordingState(): RecordingState {
        return when {
            !isRecording -> RecordingState.IDLE
            currentFrameCount >= maxFrames -> RecordingState.FULL
            else -> RecordingState.RECORDING
        }
    }


    /**
     * 清空所有帧数据
     */
    fun clearFrames() {
        recordedFrames.clear()
        currentFrameCount = 0
        isRecording = false
    }

    /**
     * 检查内存是否紧张
     */
    private fun isMemoryCritical(): Boolean {
        val runtime = Runtime.getRuntime()
        val usedMemory = runtime.totalMemory() - runtime.freeMemory()
        val maxMemory = runtime.maxMemory()
        val memoryUsage = usedMemory.toDouble() / maxMemory.toDouble()

        // 内存使用超过80%认为紧张
        return memoryUsage > 0.8
    }


    enum class RecordingState {
        IDLE,      // 未录制
        RECORDING, // 录制中
        FULL       // 已满（达到最大帧数）
    }

}