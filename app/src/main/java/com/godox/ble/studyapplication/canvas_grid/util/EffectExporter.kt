package com.godox.ble.studyapplication.canvas_grid.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class EffectExporter {

    /**
     * 导出帧序列为JSON格式（一维数组版本）
     * @param frames 帧列表，每帧是Array<IntArray>（一维数组）
     * @param rows 每帧的行数
     * @param cols 每帧的列数
     */
    fun exportToJson(frames: List<Array<IntArray>>, rows: Int, cols: Int): String {
        val jsonArray = JSONArray()
        val totalPixels = rows * cols

        frames.forEachIndexed { frameIndex, frame ->
            val frameObject = JSONObject()
            frameObject.put("frame", frameIndex)
            frameObject.put("rows", rows)
            frameObject.put("cols", cols)
            
            val pixelsArray = JSONArray()
            
            for (index in 0 until minOf(totalPixels, frame.size)) {
                val pixel = frame[index]
                val x = index / cols  // 行
                val y = index % cols  // 列
                
                val pixelObject = JSONObject()
                pixelObject.put("x", x)
                pixelObject.put("y", y)
                pixelObject.put("r", pixel[0])
                pixelObject.put("g", pixel[1])
                pixelObject.put("b", pixel[2])
                pixelsArray.put(pixelObject)
            }
            frameObject.put("pixels", pixelsArray)
            jsonArray.put(frameObject)
        }

        return jsonArray.toString()
    }

    /**
     * 导出为简化格式（节省空间）
     */
    fun exportToCompactJson(frames: List<Array<IntArray>>, rows: Int, cols: Int): String {
        val result = JSONObject()
        result.put("version", "1.1")  // 版本号表示一维数组格式
        result.put("frameCount", frames.size)
        result.put("rows", rows)
        result.put("cols", cols)
        result.put("format", "1d_array")  // 标识是一维数组格式

        val framesArray = JSONArray()
        frames.forEach { frame ->
            val frameArray = JSONArray()
            for (index in frame.indices) {
                val pixel = frame[index]
                val pixelArray = JSONArray()
                pixelArray.put(pixel[0])
                pixelArray.put(pixel[1])
                pixelArray.put(pixel[2])
                frameArray.put(pixelArray)
            }
            framesArray.put(frameArray)
        }
        result.put("frames", framesArray)

        return result.toString()
    }

    /**
     * 导出为二进制格式（最高效）
     */
    fun exportToBinary(frames: List<Array<IntArray>>, rows: Int, cols: Int): ByteArray {
        val totalPixels = rows * cols
        val frameSize = totalPixels * 3  // 每个像素3字节（RGB）
        val bufferSize = 16 + frames.size * frameSize  // 头部16字节
        
        val buffer = ByteBuffer.allocate(bufferSize)
            .order(ByteOrder.LITTLE_ENDIAN)  // 小端序
            
        // 头部信息
        buffer.put("PIX1".toByteArray())     // 魔数：PIXel format 1
        buffer.putShort(rows.toShort())      // 行数
        buffer.putShort(cols.toShort())      // 列数
        buffer.putInt(frames.size)           // 帧数
        
        // 帧数据
        for (frame in frames) {
            for (i in 0 until minOf(totalPixels, frame.size)) {
                val pixel = frame[i]
                buffer.put(pixel[0].toByte())  // R
                buffer.put(pixel[1].toByte())  // G
                buffer.put(pixel[2].toByte())  // B
            }
        }
        
        return buffer.array()
    }

    /**
     * 导出为CSV格式
     */
    fun exportToCsv(frames: List<Array<IntArray>>, rows: Int, cols: Int): String {
        val csv = StringBuilder()
        csv.append("frame,x,y,r,g,b\n")

        frames.forEachIndexed { frameIndex, frame ->
            for (index in 0 until minOf(rows * cols, frame.size)) {
                val x = index / cols  // 行
                val y = index % cols  // 列
                val pixel = frame[index]
                csv.append("$frameIndex,$x,$y,${pixel[0]},${pixel[1]},${pixel[2]}\n")
            }
        }

        return csv.toString()
    }

    /**
     * 保存到文件
     */
    fun saveToFile(
        context: Context,
        frames: List<Array<IntArray>>,
        rows: Int,
        cols: Int,
        filename: String,
        format: String = "json"
    ): File {
        val content: Any = when (format.lowercase()) {
            "json" -> exportToCompactJson(frames, rows, cols)
            "csv" -> exportToCsv(frames, rows, cols)
            "bin" -> exportToBinary(frames, rows, cols)  // 二进制格式
            else -> exportToCompactJson(frames, rows, cols)
        }

        val file = File(context.getExternalFilesDir(null), "$filename.$format")
        
        if (content is String) {
            file.writeText(content)
        } else if (content is ByteArray) {
            file.writeBytes(content)
        }

        return file
    }

    /**
     * 从JSON导入帧序列（一维数组版本）
     */
    fun importFromJson(jsonString: String): Pair<List<Array<IntArray>>, Pair<Int, Int>> {
        val jsonObject = JSONObject(jsonString)
        
        // 检查格式版本
        val version = jsonObject.optString("version", "1.0")
        val format = jsonObject.optString("format", "2d_array")  // 默认二维
        
        val rows = jsonObject.getInt("rows")
        val cols = jsonObject.getInt("cols")
        val totalPixels = rows * cols
        
        return when {
            format == "1d_array" || version == "1.1" -> {
                // 新的一维数组格式
                val frames = mutableListOf<Array<IntArray>>()
                val framesArray = jsonObject.getJSONArray("frames")
                
                for (i in 0 until framesArray.length()) {
                    val frameArray = framesArray.getJSONArray(i)
                    val frame = Array(totalPixels) { IntArray(3) }
                    
                    for (j in 0 until minOf(frameArray.length(), totalPixels)) {
                        val pixelArray = frameArray.getJSONArray(j)
                        frame[j][0] = pixelArray.getInt(0)
                        frame[j][1] = pixelArray.getInt(1)
                        frame[j][2] = pixelArray.getInt(2)
                    }
                    frames.add(frame)
                }
                Pair(frames, Pair(rows, cols))
            }
            
            else -> {
                // 旧的二维数组格式（向后兼容）
                importLegacyFromJson(jsonString)
            }
        }
    }

    /**
     * 导入旧的二维数组格式（向后兼容）
     */
    private fun importLegacyFromJson(jsonString: String): Pair<List<Array<IntArray>>, Pair<Int, Int>> {
        val frames = mutableListOf<Array<IntArray>>()
        val jsonArray = JSONArray(jsonString)
        
        for (i in 0 until jsonArray.length()) {
            val frameObject = jsonArray.getJSONObject(i)
            val rows = frameObject.getInt("height")  // 注意：旧格式用height/width
            val cols = frameObject.getInt("width")
            val totalPixels = rows * cols
            
            val frame = Array(totalPixels) { IntArray(3) }
            val pixelsArray = frameObject.getJSONArray("pixels")
            
            for (j in 0 until pixelsArray.length()) {
                val pixelObject = pixelsArray.getJSONObject(j)
                val x = pixelObject.getInt("x")
                val y = pixelObject.getInt("y")
                val index = x * cols + y  // 转换为索引
                
                if (index < totalPixels) {
                    frame[index] = intArrayOf(
                        pixelObject.getInt("r"),
                        pixelObject.getInt("g"),
                        pixelObject.getInt("b")
                    )
                }
            }
            frames.add(frame)
        }
        
        val firstFrame = frames.first()
        val rows = jsonArray.getJSONObject(0).getInt("height")
        val cols = jsonArray.getJSONObject(0).getInt("width")
        return Pair(frames, Pair(rows, cols))
    }

    /**
     * 从二进制文件导入
     */
    fun importFromBinary(data: ByteArray): Pair<List<Array<IntArray>>, Pair<Int, Int>> {
        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        
        // 读取头部
        val magic = ByteArray(4)
        buffer.get(magic)
        if (!String(magic).equals("PIX1")) {
            throw IllegalArgumentException("Invalid binary format")
        }
        
        val rows = buffer.short.toInt() and 0xFFFF
        val cols = buffer.short.toInt() and 0xFFFF
        val frameCount = buffer.int
        val totalPixels = rows * cols
        
        val frames = mutableListOf<Array<IntArray>>()
        
        for (f in 0 until frameCount) {
            val frame = Array(totalPixels) { IntArray(3) }
            
            for (i in 0 until totalPixels) {
                frame[i][0] = buffer.get().toInt() and 0xFF  // R
                frame[i][1] = buffer.get().toInt() and 0xFF  // G
                frame[i][2] = buffer.get().toInt() and 0xFF  // B
            }
            
            frames.add(frame)
        }
        
        return Pair(frames, Pair(rows, cols))
    }
}