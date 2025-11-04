package com.godox.ble.studyapplication.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.godox.ble.studyapplication.R
import kotlin.math.min

/**
 * 向上的箭头
 */
class ArrowUpView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    /**
     * View默认最小宽度
     */
    private val DEFAULT_MIN_WIDTH = 100

    /**
     * 箭头开始的距离
     */
    private var mArrowStartDistance = 20f

    /**
     * 箭头粗细
     */
    private var mArrowStrokeWidth = 0f

    /**
     * 箭头颜色
     */
    private var mColor = 0

    /**
     * 风格模式
     */
    private var mArrowStyle = 0

    /**
     * 画笔
     */
    private var mPaint: Paint? = null

    init {
        attrs?.apply {
            val array =
                context.obtainStyledAttributes(attrs, R.styleable.ArrowView, defStyleAttr, 0)
            mColor = array.getColor(R.styleable.ArrowView_bav_color, Color.argb(255, 0, 0, 0))
            mArrowStrokeWidth = array.getDimension(
                R.styleable.ArrowView_bav_stroke_width,
                dip2px(context, 2f).toFloat()
            )
            mArrowStyle = array.getInt(R.styleable.ArrowView_bav_arrow_style, 2)//默认不扁平,1扁平，2高尖
            array.recycle()
        }
        mPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {//抗锯齿
            color = mColor
            //使用Path必须使用STROKE，使用FILL是画不了的
            style = Paint.Style.STROKE
            strokeWidth = mArrowStrokeWidth
            //设置拐角形状为圆形，3条线相接处则不会有缝隙了
            strokeJoin = Paint.Join.ROUND
        }
    }

    /**
     * 测量好这个图标的正确大小,因为可以知道这个背景图的固定大小了，所以直接测量即可，否则就会使用父布局的初始高度，可能会因为父布局满屏而满屏
     * 这样布局处就可以直接warp了
     */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        setMeasuredDimension(handleMeasure(widthMeasureSpec), handleMeasure(heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val path = Path()

        //倒三角，指向下
//        path.moveTo(width / 2f, height.toFloat() * 0.5f)//底部中心点
//        path.lineTo(0f, 0f)//左上点
//        path.moveTo(width / 2f, height.toFloat() * 0.5f)//回底部中心点
//        path.lineTo(width.toFloat(), 0f)//右上点
//        path.close()//闭合路径

        //正三角，指向上
        val topY = if (mArrowStyle == 2) {
                height.toFloat() * 0.2f//系数越大，越扁
            } else {
                height.toFloat() * 0.8f//系数越大，越扁
            }
        path.moveTo(width / 2f, topY)//顶部中心点
        path.lineTo(0f + mArrowStartDistance, height.toFloat())//左下点
        path.moveTo(width / 2f, topY)//回顶部中心点
        path.lineTo(width.toFloat() - mArrowStartDistance, height.toFloat())//右下点
        path.close()//闭合路径

        canvas.drawPath(path, mPaint!!)
    }

    /**
     * 处理MeasureSpec
     */
    private fun handleMeasure(measureSpec: Int): Int {
        var result: Int = DEFAULT_MIN_WIDTH
        val specMode = MeasureSpec.getMode(measureSpec)
        val specSize = MeasureSpec.getSize(measureSpec)
        if (specMode == MeasureSpec.EXACTLY) {
            result = specSize
        } else {
            //处理wrap_content的情况
            if (specMode == MeasureSpec.AT_MOST) {
                result = min(result.toDouble(), specSize.toDouble()).toInt()
            }
        }
        return result
    }

    private fun dip2px(context: Context, dipValue: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dipValue * scale + 0.5f).toInt()
    }

}