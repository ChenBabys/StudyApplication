package com.godox.ble.studyapplication.canvas_grid.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

/**
 * 弹幕生产，SVG的形式方式
 * 不好用，暂时不启用
 */
@Deprecated("")
class SVGCharGenerator {

    // 简化的SVG路径数据
    private val svgPaths = mapOf(
        // 数字 0-9
        '0' to "M3,1 Q1,1 1,3 L1,9 Q1,11 3,11 L9,11 Q11,11 11,9 L11,3 Q11,1 9,1 L3,1 M4,3 L8,3 L8,9 L4,9 L4,3",
        '1' to "M5,1 L7,1 L7,3 L6,3 L6,10 L4,10 L4,11 L8,11 L8,10 L7,10 L7,3 L8,3 L8,1 L10,1 L10,11 L9,11 L9,12 L3,12 L3,11 L2,11 L2,1 L5,1",
        '2' to "M2,2 L2,3 L3,3 L3,4 L4,4 L4,5 L5,5 L5,6 L6,6 L6,7 L7,7 L7,8 L8,8 L8,9 L9,9 L9,10 L10,10 L10,11 L2,11 L2,10 L3,10 L3,9 L4,9 L4,8 L5,8 L5,7 L6,7 L6,6 L7,6 L7,5 L8,5 L8,4 L9,4 L9,3 L10,3 L10,2 L2,2",
        '3' to "M2,2 L2,3 L3,3 L3,4 L4,4 L4,5 L5,5 L5,6 L6,6 L6,7 L5,7 L5,8 L4,8 L4,9 L3,9 L3,10 L2,10 L2,11 L10,11 L10,10 L9,10 L9,9 L8,9 L8,8 L7,8 L7,7 L8,7 L8,6 L9,6 L9,5 L10,5 L10,4 L9,4 L9,3 L8,3 L8,2 L2,2",
        '4' to "M9,1 L9,4 L10,4 L10,5 L9,5 L9,11 L8,11 L8,5 L3,5 L3,4 L8,4 L8,1 L9,1 M2,7 L3,7 L3,8 L4,8 L4,9 L5,9 L5,10 L6,10 L6,11 L7,11 L7,10 L8,10 L8,9 L9,9 L9,8 L10,8 L10,7 L2,7",
        '5' to "M2,1 L10,1 L10,2 L3,2 L3,5 L9,5 L9,6 L4,6 L4,10 L9,10 L9,11 L2,11 L2,10 L3,10 L3,7 L8,7 L8,6 L3,6 L3,5 L2,5 L2,1",
        '6' to "M8,1 L10,1 L10,2 L9,2 L9,4 L8,4 L8,5 L7,5 L7,6 L6,6 L6,7 L5,7 L5,8 L4,8 L4,9 L3,9 L3,10 L2,10 L2,11 L10,11 L10,10 L9,10 L9,9 L8,9 L8,8 L7,8 L7,7 L6,7 L6,6 L7,6 L7,5 L8,5 L8,4 L9,4 L9,3 L10,3 L10,2 L9,2 L9,1 L8,1",
        '7' to "M2,1 L10,1 L10,2 L8,2 L8,6 L7,6 L7,7 L6,7 L6,8 L5,8 L5,9 L4,9 L4,10 L3,10 L3,11 L2,11 L2,10 L3,10 L3,9 L4,9 L4,8 L5,8 L5,7 L6,7 L6,6 L7,6 L7,5 L8,5 L8,3 L2,3 L2,1",
        '8' to "M5,1 L7,1 L7,2 L8,2 L8,3 L9,3 L9,4 L10,4 L10,5 L9,5 L9,6 L8,6 L8,7 L9,7 L9,8 L10,8 L10,9 L9,9 L9,10 L8,10 L8,11 L7,11 L7,12 L5,12 L5,11 L4,11 L4,10 L3,10 L3,9 L2,9 L2,8 L3,8 L3,7 L4,7 L4,6 L3,6 L3,5 L2,5 L2,4 L3,4 L3,3 L4,3 L4,2 L5,2 L5,1",
        '9' to "M4,1 L10,1 L10,2 L9,2 L9,3 L8,3 L8,4 L7,4 L7,5 L6,5 L6,6 L5,6 L5,7 L4,7 L4,8 L3,8 L3,9 L2,9 L2,10 L4,10 L4,9 L5,9 L5,8 L6,8 L6,7 L7,7 L7,6 L8,6 L8,5 L9,5 L9,4 L10,4 L10,5 L9,5 L9,6 L8,6 L8,7 L7,7 L7,8 L6,8 L6,9 L5,9 L5,10 L4,10 L4,11 L2,11 L2,10 L3,10 L3,9 L4,9 L4,8 L5,8 L5,7 L6,7 L6,6 L7,6 L7,5 L8,5 L8,4 L9,4 L9,3 L10,3 L10,2 L9,2 L9,1 L4,1",

        // 大写字母 A-Z
        'A' to "M1,11 L6,1 L11,11 M3,8 L9,8",
        'B' to "M1,1 L1,11 L8,11 Q10,11 10,9 Q10,7 8,7 L1,7 M1,1 L8,1 Q10,1 10,3 Q10,5 8,5 L1,5",
        'C' to "M10,1 L8,1 Q6,1 5,2 Q4,3 4,5 L4,7 Q4,9 5,10 Q6,11 8,11 L10,11 M2,6 L3,6 L3,5 Q3,3 4,2 Q5,1 7,1 L9,1 M2,6 L3,6 L3,7 Q3,9 4,10 Q5,11 7,11 L9,11",
        'D' to "M1,1 L1,11 L7,11 Q9,11 10,10 Q11,9 11,7 L11,5 Q11,3 10,2 Q9,1 7,1 L1,1",
        'E' to "M1,1 L1,11 L11,11 M1,1 L11,1 M1,6 L8,6",
        'F' to "M1,1 L1,11 L11,11 M1,1 L11,1 M1,6 L8,6",
        'G' to "M10,1 L8,1 Q6,1 5,2 Q4,3 4,5 L4,7 Q4,9 5,10 Q6,11 8,11 L10,11 L10,7 L8,7 L8,8 Q8,9 7,9 Q6,9 6,7 L6,5 Q6,3 7,2 Q8,1 10,1",
        'H' to "M1,1 L1,11 M11,1 L11,11 M1,6 L11,6",
        'I' to "M5,1 L7,1 L7,11 L5,11 L5,1 M4,1 L8,1 M4,11 L8,11",
        'J' to "M7,1 L9,1 L9,9 Q9,10 8,10 Q7,10 7,9 L7,8 Q7,7 6,7 Q5,7 5,8 L5,9 Q5,11 7,11 L9,11",
        'K' to "M1,1 L1,11 M11,1 L5,6 M1,6 L11,11",
        'L' to "M1,1 L1,11 L11,11",
        'M' to "M1,11 L3,1 L6,6 L9,1 L11,11",
        'N' to "M1,11 L1,1 L11,11 L11,1",
        'O' to "M6,1 Q3,1 2,3 Q1,5 1,7 Q1,9 2,10 Q3,11 6,11 L8,11 Q10,11 11,10 Q12,9 12,7 Q12,5 11,3 Q10,1 8,1 L6,1 M4,3 Q3,4 3,7 Q3,10 4,10 Q5,11 7,11 L8,11 Q9,11 10,10 Q11,9 11,7 Q11,5 10,4 Q9,3 8,3 L7,3 Q5,3 4,3",
        'P' to "M1,1 L1,11 L7,11 Q9,11 10,10 Q11,9 11,7 Q11,5 10,4 Q9,3 7,3 L1,3",
        'Q' to "M6,1 Q3,1 2,3 Q1,5 1,7 Q1,9 2,10 Q3,11 6,11 L8,11 Q10,11 11,10 Q12,9 12,7 Q12,5 11,3 Q10,1 8,1 L6,1 M4,3 Q3,4 3,7 Q3,10 4,10 Q5,11 7,11 L8,11 Q9,11 10,10 Q11,9 11,7 Q11,5 10,4 Q9,3 8,3 L7,3 Q5,3 4,3 M8,8 L11,11",
        'R' to "M1,1 L1,11 L7,11 Q9,11 10,10 Q11,9 11,7 Q11,5 10,4 Q9,3 7,3 L1,3 M6,6 L11,11",
        'S' to "M10,1 L8,1 Q6,1 5,2 Q4,3 4,5 L4,6 Q4,7 5,8 Q6,9 8,9 L9,9 Q10,9 10,10 Q10,11 9,11 L7,11 Q5,11 4,10 Q3,9 3,7 L3,6 Q3,4 4,3 Q5,2 7,2 L8,2 Q9,2 9,1 Q9,1 8,1 L6,1 Q4,1 3,2 Q2,3 2,5 L2,6 Q2,8 3,9 Q4,10 6,10 L8,10 Q10,10 11,9 Q12,8 12,6 L12,5 Q12,3 11,2 Q10,1 8,1 L6,1",
        'T' to "M5,1 L7,1 L7,11 L5,11 L5,1 M1,1 L11,1",
        'U' to "M3,1 L3,8 Q3,10 4,10 Q5,11 7,11 L9,11 Q10,11 11,10 Q12,9 12,8 L12,1 L10,1 L10,8 Q10,9 9,9 Q8,9 8,8 L8,1 L6,1 L6,8 Q6,9 5,9 Q4,9 4,8 L4,1 L2,1",
        'V' to "M1,1 L6,11 L11,1 L9,1 L6,8 L3,1 L1,1",
        'W' to "M1,11 L3,1 L6,6 L9,1 L11,11 L9,11 L6,4 L3,11 L1,11",
        'X' to "M1,1 L11,11 M11,1 L1,11",
        'Y' to "M1,1 L6,6 L11,1 M6,6 L6,11",
        'Z' to "M1,1 L11,1 L1,11 L11,11 M2,10 L10,2",

        // 小写字母 a-z
        'a' to "M8,6 L10,6 L10,8 Q10,9 9,9 Q8,9 8,8 L8,7 Q8,6 7,6 Q6,6 6,7 L6,8 Q6,10 8,10 L10,10 M6,4 L8,4 L8,3 Q8,2 7,2 Q6,2 6,3 L6,4",
        'b' to "M3,1 L3,11 L5,11 L5,8 Q5,7 6,7 Q7,7 7,8 L7,9 Q7,10 6,10 Q5,10 5,9 L5,8 M5,4 L7,4 L7,3 Q7,2 6,2 Q5,2 5,3 L5,4",
        'c' to "M8,6 L10,6 L10,7 Q10,8 9,8 Q8,8 8,7 L8,6 Q8,5 7,5 Q6,5 6,6 L6,7 Q6,9 8,9 L10,9",
        'd' to "M9,1 L9,11 L7,11 L7,8 Q7,7 6,7 Q5,7 5,8 L5,9 Q5,10 6,10 Q7,10 7,9 L7,8 M7,4 L5,4 L5,3 Q5,2 6,2 Q7,2 7,3 L7,4",
        'e' to "M6,7 L8,7 L8,8 Q8,9 7,9 Q6,9 6,8 L6,7 Q6,6 5,6 Q4,6 4,7 L4,8 Q4,10 6,10 L8,10 L8,9 M4,5 L8,5",
        'f' to "M7,1 L7,4 L8,4 L8,5 L7,5 L7,9 L6,9 L6,10 L7,10 L7,11 L5,11 L5,10 L6,10 L6,5 L5,5 L5,4 L6,4 L6,1 L7,1 M4,3 L8,3",
        'g' to "M7,6 L9,6 L9,8 Q9,9 8,9 Q7,9 7,8 L7,7 Q7,6 6,6 Q5,6 5,7 L5,8 Q5,10 7,10 L9,10 L9,11 L7,11 Q5,11 4,10 Q3,9 3,7 L3,6 Q3,4 4,3 Q5,2 7,2 L9,2",
        'h' to "M3,1 L3,11 M5,11 L5,4 Q5,3 6,3 Q7,3 7,4 L7,8 Q7,9 6,9 Q5,9 5,8 L5,4",
        'i' to "M5,3 L6,3 L6,4 L5,4 L5,3 M5,5 L5,11 L6,11 L6,5 L5,5",
        'j' to "M6,3 L7,3 L7,4 L6,4 L6,3 M6,5 L6,10 Q6,11 5,11 Q4,11 4,10 L4,9 Q4,8 3,8 Q2,8 2,9 L2,10 Q2,12 4,12 L6,12",
        'k' to "M3,1 L3,11 M5,6 L9,1 M5,6 L9,11",
        'l' to "M5,1 L5,11 L6,11 L6,1 L5,1",
        'm' to "M2,6 L2,11 M4,11 L4,7 Q4,6 5,6 Q6,6 6,7 L6,8 Q6,9 5,9 Q4,9 4,8 L4,7 M6,6 L6,11 M8,11 L8,7 Q8,6 9,6 Q10,6 10,7 L10,8 Q10,9 9,9 Q8,9 8,8 L8,7",
        'n' to "M3,6 L3,11 M5,11 L5,7 Q5,6 6,6 Q7,6 7,7 L7,8 Q7,9 6,9 Q5,9 5,8 L5,7",
        'o' to "M6,6 Q4,6 3,7 Q2,8 2,10 Q2,11 3,11 Q4,12 6,12 L8,12 Q9,12 10,11 Q11,10 11,8 Q11,7 10,6 Q9,6 8,6 L6,6 M4,7 Q3,8 3,10 Q3,11 4,11 Q5,12 6,12 L8,12 Q9,12 10,11 Q11,10 11,8 Q11,7 10,7 Q9,6 8,6 L6,6 Q5,6 4,7",
        'p' to "M3,6 L3,12 M5,12 L5,8 Q5,7 6,7 Q7,7 7,8 L7,9 Q7,10 6,10 Q5,10 5,9 L5,8",
        'q' to "M9,6 L9,12 M7,12 L7,8 Q7,7 6,7 Q5,7 5,8 L5,9 Q5,10 6,10 Q7,10 7,9 L7,8",
        'r' to "M3,6 L3,11 M5,11 L5,7 Q5,6 6,6 Q7,6 7,7 L7,8",
        's' to "M8,6 L10,6 L10,7 Q10,8 9,8 Q8,8 8,7 L8,6 Q8,5 7,5 Q6,5 6,6 L6,7 Q6,9 8,9 L10,9 L10,10 Q10,11 9,11 Q8,11 8,10 L8,9 Q8,8 7,8 Q6,8 6,9 L6,10 Q6,12 8,12 L10,12",
        't' to "M5,4 L5,10 L6,10 L6,11 L4,11 L4,10 L5,10 L5,4 L4,4 L4,3 L6,3 L6,4 L5,4 M3,6 L7,6",
        'u' to "M3,6 L3,9 Q3,10 4,10 Q5,11 7,11 L9,11 Q10,11 11,10 Q12,9 12,8 L12,6 L10,6 L10,8 Q10,9 9,9 Q8,9 8,8 L8,6 L6,6 L6,8 Q6,9 5,9 Q4,9 4,8 L4,6 L2,6",
        'v' to "M3,6 L6,11 L9,6 L7,6 L6,8 L5,6 L3,6",
        'w' to "M2,6 L4,11 L6,8 L8,11 L10,6 L8,6 L6,9 L4,6 L2,6",
        'x' to "M3,6 L9,11 M9,6 L3,11",
        'y' to "M3,6 L6,9 L9,6 L7,6 L6,8 L5,6 L3,6 M6,9 L6,12",
        'z' to "M3,6 L9,6 L3,11 L9,11 M4,10 L8,7"
    )

    /**
     * 将文本转换为字符序列，每个字符填满12x12网格
     */
    fun textToFullScreenFrames(
        text: String,
        gridSize: Int = 12,
        textColor: Int = Color.WHITE,
        backgroundColor: Int = Color.BLACK
    ): List<Array<Array<IntArray>>> {
        return text.map { char ->
            createCharFrame(char, gridSize, textColor, backgroundColor)
        }
    }

    fun createCharFrame(
        char: Char,
        gridSize: Int = 12,
        textColor: Int = Color.WHITE,
        backgroundColor: Int = Color.BLACK
    ): Array<Array<IntArray>> {
        val frame = Array(gridSize) {
            Array(gridSize) {
                intArrayOf(Color.red(backgroundColor), Color.green(backgroundColor), Color.blue(backgroundColor), 255)
            }
        }

        val svgPath = svgPaths[char]
        if (svgPath != null) {
            renderSVGPath(svgPath, frame, textColor, gridSize)
        } else {
            // 对于不支持的字符，使用简单回退
            createSimpleChar(char, frame, textColor, gridSize)
        }

        return frame
    }

//    private fun renderSVGPath(
//        svgPath: String,
//        frame: Array<Array<IntArray>>,
//        textColor: Int,
//        gridSize: Int
//    ) {
//        val path = parseSVGPath(svgPath, gridSize)
//        val testBitmap = Bitmap.createBitmap(gridSize, gridSize, Bitmap.Config.ARGB_8888)
//        val canvas = Canvas(testBitmap)
//        canvas.drawColor(Color.TRANSPARENT)
//
//        val paint = Paint().apply {
//            color = textColor
//            style = Paint.Style.STROKE
//            strokeWidth = 1.8f
//            isAntiAlias = false
//        }
//
//        canvas.drawPath(path, paint)
//
//        // 填充路径内部
//        paint.style = Paint.Style.FILL
//        canvas.drawPath(path, paint)
//
//        // 转换到帧数组
//        for (y in 0 until gridSize) {
//            for (x in 0 until gridSize) {
//                if (testBitmap.getPixel(x, y) != Color.TRANSPARENT) {
//                    frame[y][x] = intArrayOf(
//                        Color.red(textColor),
//                        Color.green(textColor),
//                        Color.blue(textColor),
//                        255
//                    )
//                }
//            }
//        }
//    }
//
//    private fun parseSVGPath(svgPath: String, gridSize: Int): Path {
//        val path = Path()
//        // 简化的SVG路径解析（实际需要完整实现）
//        // 这里只是示例
//        return path
//    }

    private fun renderSVGPath(
        svgPath: String,
        frame: Array<Array<IntArray>>,
        textColor: Int,
        gridSize: Int
    ) {
        val path = parseSVGPath(svgPath, gridSize)
        val testBitmap = Bitmap.createBitmap(gridSize, gridSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(testBitmap)
        canvas.drawColor(Color.TRANSPARENT)

        val paint = Paint().apply {
            color = textColor
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = false
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }

        canvas.drawPath(path, paint)

        // 填充路径内部
        paint.style = Paint.Style.FILL
        canvas.drawPath(path, paint)

        // 转换到帧数组
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                if (testBitmap.getPixel(x, y) != Color.TRANSPARENT) {
                    frame[y][x] = intArrayOf(
                        Color.red(textColor),
                        Color.green(textColor),
                        Color.blue(textColor),
                        255
                    )
                }
            }
        }
        testBitmap.recycle()
    }

    private fun parseSVGPath(svgPath: String, gridSize: Int): Path {
        val path = Path()
        val commands = svgPath.split(" ")
        var currentX = 0f
        var currentY = 0f

        var i = 0
        while (i < commands.size) {
            when (commands[i]) {
                "M" -> {
                    val coords = commands[++i].split(",")
                    currentX = coords[0].toFloat()
                    currentY = coords[1].toFloat()
                    path.moveTo(currentX, currentY)
                }

                "L" -> {
                    val coords = commands[++i].split(",")
                    currentX = coords[0].toFloat()
                    currentY = coords[1].toFloat()
                    path.lineTo(currentX, currentY)
                }

                "Q" -> {
                    val controlCoords = commands[++i].split(",")
                    val endCoords = commands[++i].split(",")
                    val controlX = controlCoords[0].toFloat()
                    val controlY = controlCoords[1].toFloat()
                    currentX = endCoords[0].toFloat()
                    currentY = endCoords[1].toFloat()
                    path.quadTo(controlX, controlY, currentX, currentY)
                }
            }
            i++
        }
        return path
    }


    private fun createSimpleChar(char: Char, frame: Array<Array<IntArray>>, textColor: Int, gridSize: Int) {
        // 简单回退方案
        val (r, g, b) = getColorComponents(textColor)
        // 这里可以添加简单的字符绘制逻辑
    }

    private fun getColorComponents(color: Int): Triple<Int, Int, Int> {
        return Triple(Color.red(color), Color.green(color), Color.blue(color))
    }
}