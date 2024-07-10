package com.godox.ble.testapplication

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View


/**
 * 电池剩余电量view，框框背景图由png绘制
 */
class BatteryView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet?, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val TAG = "BatteryView"
    private val maxBatteryCount = 100//电池最大值

    // 绘制电池总的宽度和总高度，以背景图作为标准去衡量
    private var batteryFullWidth = 0f
    private var batteryFullHeight = 0f

    //整体内部边距8px
    private val batteryDrawPadding = 8f

    // 绘制电池格数的宽度
    private var batteryFrameWidth = 0f

    // 每个电池格的高度
    private var batteryFrameHeight = 0f

    // 电池格之间的间距,给3.6f在xhdpi的背景png刚好
    private var batteryFrameSpacing = 3.6f

    //最大拆分个数
    private var maxNumOfBars: Int = 5//默认是五格

    //当前拆分的个数，根据电量拆分，默认给0，
    //可能是0--最大值中的任意一个，它会根据反馈回来的电量数据做判断累计
    private var numOfBars: Int = 5//TODO 测试完毕改回0


    //画笔
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // 设置画笔颜色
        color = Color.GREEN // 电池格颜色
        style = Paint.Style.FILL // 填充模式
    }

    //电池的默认背景框
    private var batteryBackGroupBitMap: Bitmap? = null

    init {
        //这种方式绘制不了svg,得用另外的方式，所以改回了png
        batteryBackGroupBitMap =
            BitmapFactory.decodeResource(resources, R.mipmap.ic_battery)//放在xhdpi刚好（二倍图）
        // 计算需要绘制的电池格数，5格即可,以最大格数来计算
        maxNumOfBars = maxBatteryCount / 20
        batteryFullWidth = batteryBackGroupBitMap!!.width.toFloat()
        batteryFullHeight = batteryBackGroupBitMap!!.height.toFloat()
        batteryFrameHeight = batteryFullHeight - (batteryDrawPadding * 2)
        val bothLeftRightPadding = batteryDrawPadding * 2//固定的内移pad.无论上下还是左右都有
        val bothLeftRightSpacing = batteryFrameSpacing * 2//左右两边内部的间隙
        val eachShouldWidth =//每项的应有理论宽度，但还不够，因为有间隙，所以还得去除中间这些项出现的单个间隙宽度
            ((batteryFullWidth - (bothLeftRightPadding + bothLeftRightSpacing)) / maxNumOfBars)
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
        invalidate() //重绘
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
        //起始坐标给0，0,绘制背景图标
        val ret = RectF(0f, 0f, batteryFullWidth, batteryFullHeight)
        canvas.drawBitmap(batteryBackGroupBitMap!!, null, ret, paint)

        // 绘制电池格
        for (i in 0 until numOfBars) {
            val left = i * (batteryFrameWidth + batteryFrameSpacing)
            val top = batteryFullHeight / 2 - (batteryFrameHeight / 2)  //以圆心为标准开始
            val bottom = batteryFullHeight / 2 + (batteryFrameHeight / 2)  //以圆心为标准结束
            val rect = RectF(
                batteryDrawPadding + left,//开始绘制的时候，左边的坐标要在加pad之内
                top,
                batteryDrawPadding + left + batteryFrameWidth,
                bottom
            )
            val roundRadius = 6f//左右两边的圆角,6f刚刚好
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