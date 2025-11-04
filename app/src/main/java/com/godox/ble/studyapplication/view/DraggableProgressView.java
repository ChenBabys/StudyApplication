package com.godox.ble.studyapplication.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.godox.ble.studyapplication.R;


/**
 * 自定义可拖动的无刻度的进度条
 *  无刻度可以让滑动更顺滑
 */
public class DraggableProgressView extends View {

    // 灰色背景线段的画笔
    private Paint bgPaint;
    // 实际进度绿色线段的画笔
    private Paint progressPaint;
    // 圆点指示器的画笔
    private Paint circlePaint;
    private Paint markCirclePaint;

    // 进度条的最大宽度
    private float maxProgressWidth;
    private float maxProgress = 100;

    private float maxCircleProgress;
    // 进度条当前的宽度
    private float currentProgress;

    private float currentCircleProgress;

    // 当前View的宽度
    private int width;
    private int oldWidth;
    // 当前View的高度
    private int height;
    // 距离左边的内边距
    private int paddingLeft;
    // 距离右边的内边距
    private int paddingRight;
    // 是否可拖动
    private boolean isDrag = true;
    // 是否显示圆点指示器
    private boolean showCircle = true;
    // 圆点指示器的半径 默认10dp
    private int circleRadius;
    // 进度条高度 默认10dp
    private int progressHeight;
    // 进度条背景颜色
    private int progressBackgroundColor;
    private int progressStartBackgroundColor;
    private int progressCenterBackgroundColor;
    private int progressEndBackgroundColor;
    //    private LinearGradient progressBackgroundShader;
    // 进度条颜色
    private int progressColor;
    // 圆形指示器颜色
    private int circleColor;
    // 圆形指示器阴影颜色
    private int circleShadowColor;
    // 圆形指示器阴影半径
    private int circleShadowRadius;
    // 进度条不可拖动时颜色
    private int progressColorN;
    // 圆形指示器不可拖动时颜色
    private int circleColorN;
    // 圆形指示器阴影不可拖动时颜色
    private int circleShadowColorN;

    private Context mContext;

    // 设置进度时,View可能未可见,需view可见时执行
    private Runnable setProgressRunnable;

    private String TAG = getClass().getSimpleName();

    public DraggableProgressView(Context context) {
        super(context);
    }

    public DraggableProgressView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DraggableProgressView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        getAttrs(context, attrs);
        setClickable(true);
        // 要支持阴影下过必须关闭硬件加速
        setLayerType(LAYER_TYPE_SOFTWARE, null);// 发光效果不支持硬件加速
        initPaint();
    }

    /**
     * 初始化画笔
     */
    private void initPaint() {
        // 进度条背景画笔
        bgPaint = new Paint();
        bgPaint.setColor(progressBackgroundColor);  // 进度条背景颜色
        bgPaint.setStyle(Paint.Style.FILL_AND_STROKE);      // 填充且描边
        bgPaint.setAntiAlias(true);                 // 抗锯齿
        bgPaint.setStrokeCap(Paint.Cap.ROUND);      // 线冒的头是圆的
        bgPaint.setStrokeWidth(progressHeight);     // 进度条背景高度  dp转px

        // 设置进度画笔
        progressPaint = new Paint();
        progressPaint.setColor(progressColor);          // 进度条进度颜色
        progressPaint.setStyle(Paint.Style.FILL_AND_STROKE);    // 填充且描边
        progressPaint.setAntiAlias(true);               // 抗锯齿
        progressPaint.setStrokeCap(Paint.Cap.ROUND);    // 线冒的头圆的
        progressPaint.setStrokeWidth(progressHeight);   // 进度条进度高度 3dp转px

        // 圆点指示器
        circlePaint = new Paint();
        circlePaint.setAntiAlias(true);         // 设置抗锯齿
        circlePaint.setColor(circleColor);      // 圆点指示器颜色
        circlePaint.setShadowLayer(circleShadowRadius, 0, 0, circleShadowColor); // 圆点指示器阴影颜色
        circlePaint.setStyle(Paint.Style.FILL); // 填充

        markCirclePaint = new Paint();
        markCirclePaint.setAntiAlias(true);
        markCirclePaint.setColor(circleColor);
        markCirclePaint.setStyle(Paint.Style.FILL);
    }

    /**
     * 初始化高度、颜色等可自定义参数
     */
    private void getAttrs(Context context, AttributeSet attrs) {
        mContext = context;
        progressBackgroundColor = Color.BLACK;
        progressColor = Color.WHITE;
        circleColor = Color.WHITE;
        circleShadowColor = Color.WHITE;
        if (attrs != null) {
            TypedArray mTypedArray = context.obtainStyledAttributes(attrs, R.styleable.dragProgressView);
            isDrag = mTypedArray.getBoolean(R.styleable.dragProgressView_isDrag, true); // 默认可拖动
            circleRadius = mTypedArray.getLayoutDimension(R.styleable.dragProgressView_circleRadius, dip2px(context, 10));
            progressHeight = mTypedArray.getLayoutDimension(R.styleable.dragProgressView_progressHeight, dip2px(context, 10));
            circleShadowRadius = mTypedArray.getLayoutDimension(R.styleable.dragProgressView_circleShadowRadius, dip2px(context, 2));
            progressBackgroundColor = mTypedArray.getColor(R.styleable.dragProgressView_progressBackgroundColor, progressBackgroundColor);
            progressStartBackgroundColor = mTypedArray.getColor(R.styleable.dragProgressView_progressStartBackgroundColor, progressStartBackgroundColor);
            progressCenterBackgroundColor = mTypedArray.getColor(R.styleable.dragProgressView_progressCenterBackgroundColor, progressCenterBackgroundColor);
            progressEndBackgroundColor = mTypedArray.getColor(R.styleable.dragProgressView_progressEndBackgroundColor, progressEndBackgroundColor);
            progressColor = mTypedArray.getColor(R.styleable.dragProgressView_progressColor, progressColor);
            circleColor = mTypedArray.getColor(R.styleable.dragProgressView_circleColor, circleColor);
            circleShadowColor = mTypedArray.getColor(R.styleable.dragProgressView_circleShadowColor, circleShadowColor);
            progressColorN = mTypedArray.getColor(R.styleable.dragProgressView_progressColorN, progressColor);
            circleColorN = mTypedArray.getColor(R.styleable.dragProgressView_circleColorN, circleColor);
            circleShadowColorN = mTypedArray.getColor(R.styleable.dragProgressView_circleShadowColorN, circleShadowColor);
            showCircle = mTypedArray.getBoolean(R.styleable.dragProgressView_showCircle, showCircle);
            mTypedArray.recycle();
        } else {
            isDrag = true;
            circleRadius = dip2px(context, 10);
            progressHeight = dip2px(context, 10);
            progressColorN = progressColor;
            circleColorN = circleColor;
            circleShadowColorN = circleShadowColor;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int minHeight = circleRadius * 2 + circleShadowRadius * 2;
        int height = resolveSize(minHeight, heightMeasureSpec);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        // 初始化几个距离参数
        width = getWidth();     // view的宽度
        height = getHeight();   // view的高度

        // 让左边距至少为半个圆点指示器的距离
        paddingLeft = getPaddingLeft() + circleShadowRadius; // 距离左边的距离
//        if (getPaddingLeft() < mCircleRadius) {
//            paddingLeft = mCircleRadius;
//        }
        // 让右边距至少为半个圆点指示器的距离
        paddingRight = getPaddingRight() + circleShadowRadius;   // 距离右边的距离
//        if (getPaddingRight() < mCircleRadius) {
//            paddingRight = mCircleRadius;
//        }

        // 最大进度长度等于View的宽度-(左边的内边距+右边的内边距)
        maxProgressWidth = width - paddingLeft - paddingRight;
        maxCircleProgress = width - paddingLeft - paddingRight - circleRadius * 2;//- dip2px(mContext, 2) * 2;
        // 如果当前进度小于左边距
        setCurrentProgress();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (isDrag) {
            progressPaint.setColor(progressColor);  // 进度条颜色
            circlePaint.setColor(circleColor);      // 指示器颜色
        } else {
            progressPaint.setColor(progressColorN); // 进度条颜色
            circlePaint.setColor(circleColorN);     // 指示器颜色
        }
        // 绘制进度条背景
        // 从（左边距，View高度的一半）开始，到（View宽度-右边距，View高度的一半）还将绘制灰色背景线段

        // 保证只有宽度发生变化才执行，避免多次创建对象
        if (progressStartBackgroundColor != 0 && width != oldWidth) {
            oldWidth = width;
            bgPaint.setShader(new LinearGradient(0, 0, width - paddingRight, 0,
                    new int[]{progressStartBackgroundColor, progressCenterBackgroundColor, progressEndBackgroundColor},
                    new float[]{0f, 0.5f, 1.0f},
                    Shader.TileMode.CLAMP));
        }

        // 要减去线帽的宽度
        canvas.drawLine(paddingLeft + progressHeight / 2f, height / 2f, width - paddingRight - progressHeight / 2f, height / 2f, bgPaint);
        // 绘制进度条进度
        // 从（左边距，View高度的一半）开始，到（现在的触摸到的进度宽度，View高度的一半）还将绘制灰色背景线段
        if ((currentProgress - progressHeight / 2f) >= paddingLeft + progressHeight / 2f) {
            canvas.drawLine(paddingLeft + progressHeight / 2f, height / 2f, currentProgress - progressHeight / 2f, height / 2f, progressPaint);
        } else { // 最小显示的进度，一个小圆点
            canvas.drawLine(paddingLeft + progressHeight / 2f, height / 2f, paddingLeft + progressHeight / 2f, height / 2f, progressPaint);
        }


        // 测试：
        // 绘制出刻度线，看指示器移动的刻度块是否准确
//        int progressTmp = 0;
//        while (progressTmp < maxProgress) {
//            canvas.drawLine(paddingLeft + progressTmp * mMarkBlockWidth, 0, paddingLeft + progressTmp * mMarkBlockWidth, progressHeight, tmpPaint);
//            progressTmp++;
//        }

        if (showCircle) {
            // 绘制圆点指示器
            canvas.drawCircle(currentCircleProgress, height / 2f, height / 2f - circleShadowRadius, circlePaint);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                setMotionProgress(event);
                break;
            case MotionEvent.ACTION_MOVE:
                setMotionProgress(event);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                setMotionProgress(event);
                getParent().requestDisallowInterceptTouchEvent(false);
                break;
        }
        return super.onTouchEvent(event);
    }

    private Boolean isCanTouch = true;

    public void setCanTouch(Boolean isOk) {
        isCanTouch = isOk;
    }

    /**
     * 根据用户手势计算进度值
     *
     * @param event 用户手势操作事件
     */
    private void setMotionProgress(MotionEvent event) {
        if (!isDrag || !isCanTouch) {
            return;
        }
        // 获取当前触摸点，赋值给当前进度
        currentProgress = calculateTouchX(event.getX());
        // 对范围进行限制（当手指移动范围超出该view，需要限制便捷）
        setCurrentProgress();
        // 实际百分比进度数值
        float result = ((currentProgress - paddingLeft) * maxProgress) / maxProgressWidth;

//        LogUtils.e("paddingLeft: " + paddingLeft + ", currentProgress: " + currentProgress + ", maxProgressWidth: " + maxProgressWidth + ", progress: " + result);
        if (onProgressListener != null) {
//            LogUtils.e("result:" + result);
            onProgressListener.onProgressChanged(result, true, event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL);
        }
        invalidate();
    }

    /**
     * 根据触摸点计算出应该落在的哪个刻度块，返回该刻度块的x坐标
     *
     * @param touchX
     * @return
     */
    private float calculateTouchX(float touchX) {
//        float touchXTemp;
//        float touchBlockSize = (touchX - paddingLeft) / mMarkBlockWidth;
//        touchXTemp = mMarkBlockWidth * touchBlockSize + paddingLeft;
//        LogUtils.e("touchBlockSize:" + touchBlockSize + ",touchXTemp:" + touchXTemp + " ,maxProgressWith:" + maxProgressWidth + ",touchX:" + touchX + ",mMarkBlockLength:" + mMarkBlockWidth + ",paddingLeft:" + paddingLeft);
//        return touchXTemp;
        return Math.round(touchX - paddingLeft);
    }

    public void setProgress(float progress, boolean notify, boolean isFromUser) {
        if (progress > maxProgress || progress < 0) {
            return;
        }
        setProgressRunnable = new Runnable() {
            @Override
            public void run() {
                setProgressRunnable = null;
                setCurrentProgress();
                //设置当前进度的宽度
                currentProgress = ((progress * maxProgressWidth) / maxProgress) + paddingLeft;
                currentCircleProgress = ((progress * maxCircleProgress) / maxProgress) + paddingLeft + circleRadius;

                if (onProgressListener != null && notify) {
                    onProgressListener.onProgressChanged(progress, isFromUser, true);
                }
                invalidate();

            }
        };
        post(setProgressRunnable);
    }

    public void setProgress(float progress, boolean notify) {
        setProgress(progress, notify, false);
    }

    // 设置当前进度条进度,从1到maxProgress
    public void setProgress(float progress) {
        setProgress(progress, true);
    }

    // 如果当前进度超出边界，将当前进度赋值为边界极值
    private void setCurrentProgress() {
        if (currentProgress < paddingLeft) {    // 如果当前进度小于左边距
            currentProgress = paddingLeft;
        } else if (currentProgress > width - paddingRight) {  // 如果当前进度大于 宽度 - 右边距
            currentProgress = width - paddingRight;
        }
        currentCircleProgress = (currentProgress - paddingLeft) * maxCircleProgress / maxProgressWidth + paddingLeft + circleRadius;
    }

    public float getProgress() {
        return ((currentProgress - paddingLeft) * maxProgress) / maxProgressWidth;
    }

    /**
     * 获取当前是否可拖动状态
     *
     * @return isDrag true 可拖动； false 不可拖动。
     */
    public boolean isDrag() {
        return isDrag;
    }

    /**
     * 设置当前是否可拖动，立即重绘
     *
     * @param drag true 可拖动； false 不可拖动。
     */
    public void setDrag(boolean drag) {
        isDrag = drag;
        invalidate();
    }

    /**
     * 需要在layout()之前调用
     *
     * @param maxProgress
     */
    public void setMaxProgress(float maxProgress) {
        this.maxProgress = maxProgress;
    }

    public void setProgressBackgroundColor(int start, int center, int end) {
        this.progressStartBackgroundColor = start;
        this.progressCenterBackgroundColor = center;
        this.progressEndBackgroundColor = end;
        oldWidth = 0;
        invalidate();
    }

    public void setProgressColor(int color){
        this.progressColor = color;
        invalidate();
    }

    public void setProgressColorAndBGColor(int color,int bgColor){
        this.progressColor = color;
        this.progressStartBackgroundColor = bgColor;
        this.progressCenterBackgroundColor = bgColor;
        this.progressEndBackgroundColor = bgColor;
        oldWidth = 0;
        invalidate();
    }

    public void setProgressColorAndBGColor(int color,int start, int center, int end){
        this.progressColor = color;
        this.progressStartBackgroundColor = start;
        this.progressCenterBackgroundColor = center;
        this.progressEndBackgroundColor = end;
        oldWidth = 0;
        invalidate();
    }

    private OnProgressListener onProgressListener;

    public interface OnProgressListener {
        /**
         * @param progress   当前进度
         * @param isFromUser 是否由用户触发
         * @param isTouchEnd 手指是否离开该View
         */
        void onProgressChanged(float progress, boolean isFromUser, boolean isTouchEnd);
    }

    // 设置拖动进度监听
    public void setOnProgressListener(OnProgressListener onProgressListener) {
        this.onProgressListener = onProgressListener;
    }

    /**
     * 根据手机的分辨率从 dp 的单位 转成为 px(像素)
     */
    private int dip2px(Context context, float dpValue) {
        float scale = 1;
        scale = context.getResources().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    /**
     * 根据手机的分辨率从 px(像素) 的单位 转成为 dp
     */
    private int px2dip(Context context, float pxValue) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (pxValue / scale + 0.5f);
    }

    /**
     * 根据手机的分辨率从 px(像素) 的单位 转成为 sp
     */
    private int px2sp(Context context, float pxValue) {
        final float fontScale = context.getResources().getDisplayMetrics().scaledDensity;
        return (int) (pxValue / fontScale + 0.5f);
    }
}