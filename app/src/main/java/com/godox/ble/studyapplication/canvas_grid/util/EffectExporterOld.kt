package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description: 导出管理器,适合二维数组
 */
class EffectExporterOld {

    /**
     * 导出帧序列为JSON格式
     */
    fun exportToJson(frames: List<Array<Array<IntArray>>>): String {
        val jsonArray = JSONArray()

        frames.forEachIndexed { frameIndex, frame ->
            val frameObject = JSONObject()
            frameObject.put("frame", frameIndex)
            frameObject.put("width", frame.size)
            frameObject.put("height", frame[0].size)

            val pixelsArray = JSONArray()
            for (x in frame.indices) {
                for (y in frame[x].indices) {
                    val pixel = frame[x][y]
                    val pixelObject = JSONObject()
                    pixelObject.put("x", x)
                    pixelObject.put("y", y)
                    pixelObject.put("r", pixel[0])
                    pixelObject.put("g", pixel[1])
                    pixelObject.put("b", pixel[2])
                    pixelsArray.put(pixelObject)
                }
            }
            frameObject.put("pixels", pixelsArray)
            jsonArray.put(frameObject)
        }

        return jsonArray.toString()
    }

    /**
     * 导出为简化格式（节省空间）
     */
    fun exportToCompactJson(frames: List<Array<Array<IntArray>>>): String {
        val result = JSONObject()
        result.put("version", "1.0")
        result.put("frameCount", frames.size)
        result.put("width", frames.first().size)
        result.put("height", frames.first()[0].size)

        val framesArray = JSONArray()
        frames.forEach { frame ->
            val frameArray = JSONArray()
            for (x in frame.indices) {
                val rowArray = JSONArray()
                for (y in frame[x].indices) {
                    val pixel = frame[x][y]
                    val pixelArray = JSONArray()
                    pixelArray.put(pixel[0])
                    pixelArray.put(pixel[1])
                    pixelArray.put(pixel[2])
                    rowArray.put(pixelArray)
                }
                frameArray.put(rowArray)
            }
            framesArray.put(frameArray)
        }
        result.put("frames", framesArray)

        return result.toString()
    }

    /**
     * 导出为CSV格式
     */
    fun exportToCsv(frames: List<Array<Array<IntArray>>>): String {
        val csv = StringBuilder()
        csv.append("frame,x,y,r,g,b\n")

        frames.forEachIndexed { frameIndex, frame ->
            for (x in frame.indices) {
                for (y in frame[x].indices) {
                    val pixel = frame[x][y]
                    csv.append("$frameIndex,$x,$y,${pixel[0]},${pixel[1]},${pixel[2]}\n")
                }
            }
        }

        return csv.toString()
    }

    /**
     * 保存到文件
     */
    fun saveToFile(
        context: Context,
        frames: List<Array<Array<IntArray>>>,
        filename: String,
        format: String = "json"
    ): File {
        val content = when (format.lowercase()) {
            "json" -> exportToCompactJson(frames)
            "csv" -> exportToCsv(frames)
            else -> exportToCompactJson(frames)
        }

        val file = File(context.getExternalFilesDir(null), "$filename.$format")
        file.writeText(content)

        return file
    }

    /**
     * 从JSON导入帧序列
     */
    fun importFromJson(jsonString: String): List<Array<Array<IntArray>>> {
        val frames = mutableListOf<Array<Array<IntArray>>>()
        val jsonArray = JSONArray(jsonString)

        for (i in 0 until jsonArray.length()) {
            val frameObject = jsonArray.getJSONObject(i)
            val width = frameObject.getInt("width")
            val height = frameObject.getInt("height")

            val frame = Array(width) { Array(height) { IntArray(3) } }
            val pixelsArray = frameObject.getJSONArray("pixels")

            for (j in 0 until pixelsArray.length()) {
                val pixelObject = pixelsArray.getJSONObject(j)
                val x = pixelObject.getInt("x")
                val y = pixelObject.getInt("y")
                frame[x][y] = intArrayOf(
                    pixelObject.getInt("r"),
                    pixelObject.getInt("g"),
                    pixelObject.getInt("b")
                )
            }
            frames.add(frame)
        }

        return frames
    }
}