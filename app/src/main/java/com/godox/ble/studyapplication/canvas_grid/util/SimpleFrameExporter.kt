package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import java.io.File

class SimpleFrameExporter {
    
    /**
     * 导出为JSON文件
     */
    fun exportToJson(
        context: Context,
        frames: List<Array<Array<IntArray>>>,
        filename: String = "animation_${System.currentTimeMillis()}.json"
    ): File {
        val file = File(context.getExternalFilesDir(null), filename)
        
        file.bufferedWriter().use { writer ->
            writer.write("{\"frames\":[")
            
            frames.forEachIndexed { index, frame ->
                if (index > 0) writer.write(",")
                writer.write(frameToJson(frame))
            }
            
            writer.write("],\"frameCount\":${frames.size}}")
        }
        
        return file
    }
    
    /**
     * 导出为CSV文件
     */
    fun exportToCsv(
        context: Context,
        frames: List<Array<Array<IntArray>>>,
        filename: String = "animation_${System.currentTimeMillis()}.csv"
    ): File {
        val file = File(context.getExternalFilesDir(null), filename)
        
        file.bufferedWriter().use { writer ->
            writer.write("frame,x,y,r,g,b\n")
            
            frames.forEachIndexed { frameIndex, frame ->
                for (x in frame.indices) {
                    for (y in frame[x].indices) {
                        val pixel = frame[x][y]
                        writer.write("$frameIndex,$x,$y,${pixel[0]},${pixel[1]},${pixel[2]}\n")
                    }
                }
            }
        }
        
        return file
    }
    
    private fun frameToJson(frame: Array<Array<IntArray>>): String {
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