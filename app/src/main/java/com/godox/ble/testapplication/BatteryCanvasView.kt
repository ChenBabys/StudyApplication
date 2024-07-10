package com.godox.ble.testapplication

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View


/**
 * 电池剩余电量view,全部依靠绘制完成，不用图
 */
class BatteryCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet?, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val TAG = "BatteryCanvasView"
    private val maxBatteryCount = 100//电池最大值

    // 绘制电池总的宽度和总高度，以背景图作为标准去衡量（px）
    private var batteryFullWidth = 120f
    private var batteryFullHeight = 45f

    // 电池身设置为最大宽度-20，留点空间给电池帽
    private var batteryBody = batteryFullWidth - 20f

    //整体内部边距8px
    private val batteryDrawPadding = 8f

    // 绘制电池格数的宽度
    private var batteryFrameWidth = 0f

    // 每个电池格的高度
    private var batteryFrameHeight = 0f

    // 电池格之间的间距
    private var batteryFrameSpacing = 3f

    //最大拆分个数
    private var maxNumOfBars: Int = 5//默认是五格

    //当前拆分的个数，根据电量拆分，默认给0，
    //可能是0--最大值中的任意一个，它会根据反馈回来的电量数据做判断累计
    private var numOfBars: Int = 5

    //背景方框的画笔（默认抗锯齿ANTI_ALIAS_FLAG）
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // 设置画笔颜色
        color = Color.LTGRAY // 线条颜色
        style = Paint.Style.STROKE // 边框线条
        strokeWidth = 6f
    }

    //背景方框前面的电池盖盖的画笔（默认抗锯齿ANTI_ALIAS_FLAG）
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // 设置画笔颜色
        color = Color.LTGRAY // 和线条颜色一致
        style = Paint.Style.FILL // 实心
    }

    //填充方块的画笔（默认抗锯齿ANTI_ALIAS_FLAG）
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // 设置画笔颜色
        color = Color.GREEN // 电池格颜色
        style = Paint.Style.FILL // 填充模式
    }


    init {
        // 计算需要绘制的电池格数，5格即可,以最大格数来计算
        maxNumOfBars = maxBatteryCount / 20
        batteryFrameHeight = batteryFullHeight - (batteryDrawPadding * 2)
        val bothLeftRightPadding = batteryDrawPadding * 2//固定的内移pad.无论上下还是左右都有
        val bothLeftRightSpacing = batteryFrameSpacing * 2//左右两边内部的间隙
        val eachShouldWidth =//每项的应有理论宽度，但还不够，因为有间隙，所以还得去除中间这些项出现的单个间隙宽度
            ((batteryBody - (bothLeftRightPadding + bothLeftRightSpacing)) / maxNumOfBars)
        batteryFrameWidth = eachShouldWidth - batteryFrameSpacing//真正的一项的宽度
    }

    /**
     * 设置电池电量,0--100
     */
    fun setBatteryLevel(level: Int) {
        when (level) {
            in 1..20 -> {
                numOfBars = 1
            }

            in 21..40 -> {
                numOfBars = 2
            }

            in 41..60 -> {
                numOfBars = 3
            }

            in 61..80 -> {
                numOfBars = 4
            }

            in 81..100 -> {
                numOfBars = 5
            }

            else -> {
                numOfBars = 0
            }
        }
        invalidate()//重绘
    }

    /**
     * 测量好这个图标的正确大小
     */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        //设置他俩的绘制大小为固定的外框大小即可，避免过多的占位(过多占位也会让它自己本身的xml的warp失效)，隐藏其他父布局
        setMeasuredDimension(batteryFullWidth.toInt(), batteryFullHeight.toInt())
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        onDrawBatteryRoundRet(canvas)
        onDrawCell(canvas)
        onDrawBattery(canvas)
    }

    /**
     * 绘制电池背景框，圆角的
     */
    private fun onDrawBatteryRoundRet(canvas: Canvas) {
        //起始坐标给0，0,绘制背景图标，绘制
        val ret = RectF(0f, 0f, batteryBody, batteryFullHeight)
        canvas.drawRoundRect(ret, 16f, 16f, bgPaint)//圆心的圆角给16px(设计稿)
    }

    /**
     * 绘制电池头盖
     */
    private fun onDrawCell(canvas: Canvas) {
        //在电池方块的右边10像素处中心点绘制
        val cellPointCenterX = batteryBody + 10//在宽度的右侧10像素处开始做，不能超过最大宽度，即+20以内
        val cellPointCenterY = batteryFullHeight / 2//Y轴圆心
        //宽度是2px,高度是4px
        val cellRet = RectF(
            cellPointCenterX - 3,
            cellPointCenterY - 8,
            cellPointCenterX + 3,
            cellPointCenterY + 8
        )
        val roundRadius = 20f//10以上即可
        // 创建Path并构建形状
        val path = Path()
        //根据path来绘制只有右边有圆角的图标
        val floatArray = floatArrayOf(
            0f, 0f,
            roundRadius,
            roundRadius,
            roundRadius,
            roundRadius,
            0f, 0f
        )
        //绘制圆角矩形的其中两个圆角
        path.addRoundRect(
            cellRet, floatArray,
            Path.Direction.CW//顺时针就可以了
        )
        // 闭合路径（可选，但推荐）
        path.close()
        // 使用画笔和路径绘制形状
        canvas.drawPath(path, cellPaint)
    }

    /**
     * 绘制电池的所有格子
     */
    private fun onDrawBattery(canvas: Canvas) {
        for (i in 0 until numOfBars) {//绘制电池格
            val left = i * (batteryFrameWidth + batteryFrameSpacing)
            val top = batteryFullHeight / 2 - (batteryFrameHeight / 2)  //以圆心为标准开始
            val bottom = batteryFullHeight / 2 + (batteryFrameHeight / 2)  //以圆心为标准结束
            val rect = RectF(
                batteryDrawPadding + left,//开始绘制的时候，左边的坐标要在加pad之内
                top,
                batteryDrawPadding + left + batteryFrameWidth,
                bottom
            )
            val roundRadius = 6f//左右两边的圆角
            if (i == 0 || ((i == numOfBars - 1) && numOfBars == maxNumOfBars)) {
                // 创建Path并构建形状
                val path = Path()
                val floatArray = if (i == 0) floatArrayOf(
                    roundRadius,
                    roundRadius,
                    0f,
                    0f,
                    0f,
                    0f,
                    roundRadius,
                    roundRadius
                ) else floatArrayOf(
                    0f,
                    0f,
                    roundRadius,
                    roundRadius,
                    roundRadius,
                    roundRadius,
                    0f,
                    0f
                )
                //绘制圆角矩形的其中两个圆角
                path.addRoundRect(
                    rect, floatArray,
                    Path.Direction.CW//顺时针就可以了
                )
                // 闭合路径（可选，但推荐）
                path.close()
                // 使用画笔和路径绘制形状
                canvas.drawPath(path, paint)
            } else {
                canvas.drawRect(rect, paint)
            }
        }
    }


}