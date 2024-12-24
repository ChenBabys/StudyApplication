package com.godox.ble.studyapplication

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
        paint = Paint()
        paint!!.color = Color.YELLOW // 闪电的颜色
        paint!!.style = Paint.Style.STROKE // 线条风格
        paint!!.strokeWidth = 20f // 闪电的粗细
        paint!!.isAntiAlias = true // 抗锯齿
        paint!!.setShadowLayer(10f, 0f, 0f, Color.YELLOW) // 发光效果
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 获取 View 的宽高
        val width = width
        val height = height

        // 宽度的十分之一。作为偏移使用
        val tenthWidth = width / 10f

        // 绘制的触边内边距，留点缝隙，所以2倍
        val drawPaddingGap = 6f

        val centerX = width / 2f
        // 起点坐标
        val startX = centerX + tenthWidth
        // 顶部开始,内边距线再溢出点，避免接触到边线
        val startY = 0f + drawPaddingGap

        // 定义转折点的坐标
        val firstTurnX = centerX - tenthWidth// 第一个转折点向左偏移，10分之一
        val firstTurnY = height / 2f // 第一个转折点在高度的1/2处

        val secondTurnX = centerX + tenthWidth // 第二个转折点向右偏移，10分之一
        val secondTurnY = height / 2f // 第er个转折点也在高度的1/2处

        val endX = centerX - tenthWidth // 终点回到，减六分之一偏移
        // 底部结束，内边距线再溢出点，避免接触到边线
        val endY = height - drawPaddingGap

        // 构建路径
        val path = Path()
        path.reset()
        path.moveTo(startX, startY) // 起点
        path.lineTo(firstTurnX, firstTurnY) // 到第一个转折点
        path.lineTo(secondTurnX, secondTurnY) // 到第二个转折点
        path.lineTo(endX, endY) // 到终点

        // 绘制路径
        canvas.drawPath(path, paint!!)
    }
}
