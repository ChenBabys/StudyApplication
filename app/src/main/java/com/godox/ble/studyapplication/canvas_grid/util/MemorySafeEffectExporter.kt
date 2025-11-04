package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import java.io.BufferedWriter
import java.io.File

class MemorySafeEffectExporter {
    
    /**
     * 流式导出 - 不保存完整帧列表
     */
    fun exportFramesStream(
        context: Context,
        frameProducer: () -> Sequence<Array<Array<IntArray>>>,
        filename: String,
        format: String = "json",
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> }
    ): File {
        val file = File(context.getExternalFilesDir(null), "$filename.$format")
        val writer = file.bufferedWriter()
        
        try {
            when (format) {
                "json" -> exportJsonStream(writer, frameProducer(), onProgress)
                "csv" -> exportCsvStream(writer, frameProducer(), onProgress)
                else -> exportJsonStream(writer, frameProducer(), onProgress)
            }
        } finally {
            writer.close()
        }
        
        return file
    }
    
    private fun exportJsonStream(
        writer: BufferedWriter,
        frames: Sequence<Array<Array<IntArray>>>,
        onProgress: (Int, Int) -> Unit
    ) {
        var frameCount = 0
        
        writer.write("""{"version":"2.0","frames":[""")
        
        frames.forEach { frame ->
            if (frameCount > 0) {
                writer.write(",")
            }
            
            writer.write(frameToJson(frame))
            frameCount++
            
            // 每10帧刷新一次进度
            if (frameCount % 10 == 0) {
                onProgress(frameCount, -1) // -1表示未知总数
            }
        }
        
        writer.write("]}")
        writer.flush()
        onProgress(frameCount, frameCount)
    }
    
    private fun exportCsvStream(
        writer: BufferedWriter,
        frames: Sequence<Array<Array<IntArray>>>,
        onProgress: (Int, Int) -> Unit
    ) {
        writer.write("frame,x,y,r,g,b\n")
        var frameCount = 0
        
        frames.forEachIndexed { frameIndex, frame ->
            for (x in frame.indices) {
                for (y in frame[x].indices) {
                    val pixel = frame[x][y]
                    writer.write("$frameIndex,$x,$y,${pixel[0]},${pixel[1]},${pixel[2]}\n")
                }
            }
            frameCount++
            
            if (frameCount % 5 == 0) {
                onProgress(frameCount, -1)
            }
        }
        
        writer.flush()
        onProgress(frameCount, frameCount)
    }
    
    private fun frameToJson(frame: Array<Array<IntArray>>): String {
        // 简化的JSON生成，避免创建大对象
        val json = StringBuilder()
        json.append("[")
        
        for (x in frame.indices) {
            if (x > 0) json.append(",")
            json.append("[")
            
            for (y in frame[x].indices) {
                if (y > 0) json.append(",")
                val pixel = frame[x][y]
                json.append("[${pixel[0]},${pixel[1]},${pixel[2]}]")
            }
            json.append("]")
        }
        json.append("]")
        
        return json.toString()
    }
}