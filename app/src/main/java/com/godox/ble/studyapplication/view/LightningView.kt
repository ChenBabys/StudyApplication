package com.godox.ble.studyapplication.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

/**
 * 比较满意的闪电形状，就两个转折
 */
class LightningView : View {
    private var paint: Paint? = null

    constructor(context: Context?) : super(context) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    private fun init() {
        // 初始化 Paint
        paint = Paint().apply {
            color = Color.RED // 闪电的颜色
            style = Paint.Style.FILL_AND_STROKE // 要用这个，FILL不足够
            strokeWidth = 1f // 闪电的粗细
            isAntiAlias = true // 抗锯齿
            setShadowLayer(10f, 0f, 0f, Color.YELLOW) // 发光效果
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 获取 View 的宽高
        val width = width
        val height = height

        // 宽度的十分之一。作为偏移使用
        val tenthWidth = width / 10f

        // 顶部和底部的头尾的偏移，取1/3
        val headEndOffset = tenthWidth / 3f

        // 绘制的触边内边距，留点缝隙，所以2倍
        val drawPaddingGap = 6f

        val centerX = width / 2f
        val centerY = height / 2f

        // 偏移量，让闪电饱满
        val offsetY = height / 10f

        // 中间也要保留一些偏移量，不然就没有斜边效果了,取1/4
        val centerXOffset = offsetY / 4f

        // 起点坐标
        val startX = centerX + headEndOffset
        // 顶部开始,内边距线再溢出点，避免接触到边线
        val startY = 0f + drawPaddingGap

        // 定义转折点的坐标
        val firstTurnX = centerX - tenthWidth// 第一个转折点向左偏移
        val firstTurnY = centerY + offsetY // 第一个转折点在高度

        val secondTurnX = centerX - centerXOffset// 第二个转折点向右偏移
        val secondTurnY = centerY + offsetY // 第er个转折点也在高度

        val threeTurnX = centerX + centerXOffset // 第二个转折点向右偏移
        val threeTurnY = centerY - offsetY // 第er个转折点也在高度

        val fourTurnX = centerX + tenthWidth // 第二个转折点向右偏移
        val fourTurnY = centerY - offsetY // 第er个转折点也在高度

        val endX = centerX - headEndOffset // 终点回到

        // 底部结束，内边距线再溢出点，避免接触到边线
        val endY = height - drawPaddingGap

        // 构建路径
        val path = Path().apply {
            // reset()
            moveTo(startX, startY) // 起点
            lineTo(firstTurnX, firstTurnY) // 到第1个转折点

            lineTo(secondTurnX, secondTurnY) // 到第2个转折点

            // 确保第二个点和第三个点完全重合
            lineTo(threeTurnX, threeTurnY) // 第3个位置

            lineTo(fourTurnX, fourTurnY) // 到第4个转折点

            lineTo(endX, endY) // 到终点

            close()
        }

        // 绘制路径
        canvas.drawPath(path, paint!!)
    }
}
