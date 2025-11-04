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


class ArrowView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    /**
     * View默认最小宽度
     */
    private val DEFAULT_MIN_WIDTH = 100

    /**
     * Material Design风格
     */
    private val ARROW_STYLE_MATERIAL_DESIGN = 1

    /**
     * 微信风格
     */
    private val ARROW_STYLE_WECHAT_DESIGN = 2

    /**
     * 控件宽
     */
    private var mViewWidth = 0

    /**
     * 控件高
     */
    private var mViewHeight = 0

    /**
     * 箭头开始的距离
     */
    private var mArrowStartDistance = 0f

    /**
     * 箭头的2个边的长度
     */
    private var mArrowLineLength = 0f

    /**
     * 箭头颜色
     */
    private var mColor = 0

    /**
     * 箭头粗细
     */
    private var mArrowStrokeWidth = 0f

    /**
     * 风格模式
     */
    private var mArrowStyle = 0

    /**
     * 箭头Path
     */
    private var mArrowPath: Path? = null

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
            mArrowStyle =
                array.getInt(R.styleable.ArrowView_bav_arrow_style, ARROW_STYLE_MATERIAL_DESIGN)
            array.recycle()
        }
        mPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {//抗锯齿
            color = mColor

            //使用Path必须使用STROKE，使用FILL是画不了的
            style = Paint.Style.STROKE
            isAntiAlias = true
            strokeWidth = mArrowStrokeWidth
            //设置拐角形状为圆形，3条线相接处则不会有缝隙了
            strokeJoin = Paint.Join.ROUND
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        mViewWidth = w
        mViewHeight = h
        //计算半径
        val radius = (min(mViewWidth.toDouble(), mViewHeight.toDouble()) / 2f).toFloat()
        //计算箭头起始位置
        when (mArrowStyle) {
            ARROW_STYLE_MATERIAL_DESIGN -> {
                mArrowStartDistance = radius / 3f
            }

            ARROW_STYLE_WECHAT_DESIGN -> {
                mArrowStartDistance = radius / 4f
            }
        }
        //计算箭头长度
        mArrowLineLength = radius * 0.63f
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

        //将画布中心移动到中心点偏左位置
        canvas.translate((mViewWidth / 2f) - mArrowStartDistance, (mViewHeight / 2).toFloat())

        //将画布旋转45度，让后面画的直角旋转
        canvas.rotate(45f)
        if (mArrowPath == null) {
            mArrowPath = Path()
        }
        mArrowPath!!.reset()

        //画第一条线
        mArrowPath!!.lineTo(0f, -mArrowLineLength)

        //画第二条线
        mArrowPath!!.moveTo(0f, 0f)
        mArrowPath!!.lineTo(mArrowLineLength, 0f)

        //Google Material Design风格才有中间的线
        if (mArrowStyle == ARROW_STYLE_MATERIAL_DESIGN) {
            //画中间的线
            mArrowPath!!.moveTo(0f, 0f)
            mArrowPath!!.lineTo(mArrowLineLength, -mArrowLineLength)
        }

        //闭合路径
        mArrowPath!!.close()

        //画路径
        canvas.drawPath(mArrowPath!!, mPaint!!)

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