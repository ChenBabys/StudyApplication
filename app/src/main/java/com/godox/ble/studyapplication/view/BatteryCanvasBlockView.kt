package com.godox.ble.studyapplication.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.View


/**
 * 电池剩余电量view,全部依靠绘制完成，不用图，一节一节的电池内部
 */
class BatteryCanvasBlockView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet?, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val TAG = "BatteryCanvasView"
    private val maxBatteryCount = 100//电池最大值

    //默认大小给150*60，但基本都通过测量时拿真实宽高,只有当布局那边设置宽高都是warp是用它
    private var warpFullWidth = 150f
    private var warpFullHeight = 60f

    // 绘制电池总的宽度和总高度
    private var batteryFullWidth = 0f
    private var batteryFullHeight = 0f

    // 电池身设置为最大宽度-12%，留点空间给电池帽
    private var batteryBody = 0f

    //内部边距一边3px，根据设计图自己调整
    private val batteryDrawPadding = 3f

    // 绘制电池格数的宽度
    private var batteryFrameWidth = 0f

    // 每个电池格的高度
    private var batteryFrameHeight = 0f

    //最大拆分个数
    private var maxNumOfBars: Int = 5//默认是五格

    //当前拆分的个数，根据电量拆分，默认给0，
    //可能是0--最大值中的任意一个，它会根据反馈回来的电量数据做判断累计
    private var numOfBars: Int = 5

    // 定义圆角半径,给10px(设计稿)
    private val bgStrokeCornerRadius = 6f

    //边线的宽度，主要用于让边角绘制更加圆滑
    private val bgStrokeWidth = 3f

    //背景方框的画笔（默认抗锯齿ANTI_ALIAS_FLAG）
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // 设置画笔颜色
        color = Color.GRAY // 线条颜色
        style = Paint.Style.STROKE // 边框线条
        strokeWidth = this@BatteryCanvasBlockView.bgStrokeWidth
    }

    //背景方框前面的电池盖盖的画笔（默认抗锯齿ANTI_ALIAS_FLAG）
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // 设置画笔颜色
        color = Color.GRAY // 和线条颜色一致
        style = Paint.Style.FILL // 实心
    }

    //填充方块的画笔（默认抗锯齿ANTI_ALIAS_FLAG）
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // 设置画笔颜色
        color = Color.GREEN // 电池格颜色
        style = Paint.Style.FILL // 填充模式
    }



    //onSizeChanged中处理宽高的获取,是最佳，每次变化调用，在onLayout和都onMeasure不太合适，可能会不准确
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        //当布局那边都设置warp的时候，这里的宽高就会变成父布局的宽高了，要是放在根布局，就满屏大小了
        //（但也不适合onMeasure处使用setMeasuredDimension设置固定大小，因为值不确定），所以给它设置一个固定的大小作为warp是的固定项
        batteryFullWidth = w.toFloat()
        batteryFullHeight = h.toFloat()
        //限制它的warp宽高，以及最大宽高
        if (w > warpFullWidth) {
            batteryFullWidth = warpFullWidth
        }
        if (h > warpFullHeight) {
            batteryFullHeight = warpFullHeight
        }
        initFrameWidthHeight()//首次时给的默认样式
        Log.d(TAG, "宽高发生了改变-->w:${w},h:${h},oldw:${oldw},oldh:${oldh}")
    }

    private fun initFrameWidthHeight() {
        // 电池身设置为最大宽度-12%，留点空间给电池帽
        batteryBody = batteryFullWidth - (batteryFullWidth * 0.12f)
        // 计算需要绘制的电池格数，5格即可,以最大格数来计算
        maxNumOfBars = maxBatteryCount / 20
        //单个方向两侧的线条宽度
        val bothDireStrokeWidth = bgStrokeWidth * 2
        //单个方向设计图上的内边距两边+起来，根据设计图调整
        val bothDireDrawPadding = batteryDrawPadding * 2
        //减去一个pad即可，如果上下都减去一个pad,那么内边距太大了，不好看，紧贴一些好看些
        batteryFrameHeight = batteryFullHeight - bothDireStrokeWidth - bothDireDrawPadding
        val eachShouldWidth =//每项的应有理论宽度，但还不够，因为有边框线
            ((batteryBody - bothDireStrokeWidth - bothDireDrawPadding) / maxNumOfBars)
        batteryFrameWidth = eachShouldWidth //真正的一项的宽度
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
        //起始坐标给0，0,绘制背景图标，绘制,但因为 要顾及变线，所以坐标稍微调整
        // 定义矩形的位置和大小
        // 注意：由于设置了描边宽度，我们需要从总宽度和高度中减去这个宽度的一半
        // 以确保线条不会超出View的边界,从而让边界更加清晰和圆滑
        val rectWidth = batteryBody - bgStrokeWidth
        val rectHeight = batteryFullHeight - bgStrokeWidth
        val strokeWidthCenter = bgStrokeWidth / 2//边线的宽度中心
        val ret = RectF(
            strokeWidthCenter,
            strokeWidthCenter,
            rectWidth + strokeWidthCenter,
            rectHeight + strokeWidthCenter
        )
        canvas.drawRoundRect(ret, bgStrokeCornerRadius, bgStrokeCornerRadius, bgPaint)
    }

    /**
     * 绘制电池头盖
     */
    private fun onDrawCell(canvas: Canvas) {
        //在电池方块的右边10像素处中心点绘制
        val cellPointCenterX = batteryBody + 6//在宽度的右侧6像素处开始做，不能超过最大宽度，即+12%以内
        val cellPointCenterY = batteryFullHeight / 2//Y轴圆心
        //宽度是2px,高度是4px
        val cellRet = RectF(
            cellPointCenterX - 2,
            cellPointCenterY - 6,
            cellPointCenterX + 2,
            cellPointCenterY + 6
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
            //从边线的内中心点出发，除去固定pad,开始绘制
            val left = (i * batteryFrameWidth) + batteryDrawPadding + (bgStrokeWidth / 2)
            val top = batteryFullHeight / 2 - (batteryFrameHeight / 2)  //以圆心为标准开始
            val bottom = batteryFullHeight / 2 + (batteryFrameHeight / 2)  //以圆心为标准结束
            val spacingWidth = bgStrokeWidth//以线条宽度作为间隙去绘制,刚好也满足了首帧需要填充bgStrokeWidth的需求
            val rect = RectF(
                left + spacingWidth,//从左边开始，以线条宽度作为间隙去绘制
                top,
                left + batteryFrameWidth,//每一帧都减去了间距，所以直接写就可以了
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