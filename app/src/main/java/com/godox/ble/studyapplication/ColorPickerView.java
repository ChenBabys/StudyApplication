package com.godox.ble.studyapplication;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;


import java.util.ArrayList;
import java.util.List;


public class ColorPickerView extends View {
    private static final float RADIUS_WIDTH_RATIO = (float) (0.2583f * 1.5);
    private static final float RADIUS_WIDTH_WHITE_RATIO = (float) (0.272f * 1.5);
    private static final float RADIUS_WIDTH_COLOR_RING_RATIO = (float) (0.3666f * 1.5);
    private Context mContext;
    private Paint mPaint;
    private Paint colorWheelPaint;    // 绘制色盘
    private Paint markerPaint;//绘制点标记颜色
    private Paint markerStrokePaint;//绘制点圆圈描边
    private Paint whiteWheelPaint;//白色圆圈画笔
    private Paint colorRingPaint;//彩色圆环画笔


    private Bitmap colorWheelBitmap;// 彩灯色盘位图
    private Bitmap colorRingBitmap;// 彩灯彩色圆环位图
    private Bitmap markerBitmap;//颜色点标记图片
    private Bitmap colorRingBtnBitmap;//彩色外圈按钮图片
    private PointF currentPoint = new PointF();//当前点的位置
    private PointF markerPoint = new PointF();//点标记指向的位置
    private PointF colorRingBtnPoint = new PointF();//彩色外圈按钮所在位置

    private int centerX, centerY;
    private int colorWheelRadius;//色盘半径
    private int whiteWheelRadius;//白色圆圈半径
    private int colorRingRadius;//彩色圆环半径

    private int ringWidth = 10;
    private Rect mColorWheelRect;//色盘绘制区域
    private Rect mColorRingRect;//色环绘制区域

    private int currentColor;//当前选取的颜色
    private int centerWheelX, centerWheelY;//主体圆圈中心点
    private Matrix colorRingMatrix;//彩色圆环按钮Matrix
    float markerRadius;

    private Paint spreadPaint; //扩散圆paint
    int spreadColor;
    private List<Integer> spreadRadius = new ArrayList<>();//扩散圆层级数，元素为扩散的距离
    private List<Integer> alphas = new ArrayList<>();//对应每层圆的透明度
    private int distance = 5; //每次圆递增间距,这个也可以影响扩散快慢
    private int maxRadius = 80; //最大圆半径
    private int delayMilliseconds = 50;//扩散延迟间隔，越大扩散越慢
    private boolean isDrawSpreadCircle;

    public ColorPickerView(Context context) {
        this(context, null);
    }

    public ColorPickerView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);

    }

    public ColorPickerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mContext = context;
        mPaint = new Paint();
        mPaint.setAlpha(100);
        colorWheelPaint = new Paint();
        markerPaint = new Paint();
        markerPaint.setAntiAlias(true);//消除锯齿
        markerPaint.setDither(true);//防抖动
        markerStrokePaint = new Paint();
        markerStrokePaint.setAntiAlias(true);
        markerStrokePaint.setDither(true);//防抖动
        markerStrokePaint.setStyle(Paint.Style.STROKE);
        markerStrokePaint.setColor(Color.WHITE);
        markerStrokePaint.setStrokeWidth(10);

        whiteWheelPaint = new Paint();
        colorRingPaint = new Paint();
        colorWheelPaint.setAntiAlias(true);//消除锯齿
        colorWheelPaint.setDither(true);//防抖动
        whiteWheelPaint.setAntiAlias(true);
        whiteWheelPaint.setDither(true);
        colorRingPaint.setAntiAlias(true);
        colorRingPaint.setDither(true);
        colorRingPaint.setStyle(Paint.Style.STROKE);//设置画笔为描边
        colorRingMatrix = new Matrix();
        markerBitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.combined_shape);
        colorRingBtnBitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_slider);

        //最开始不透明且扩散距离为0
        alphas.add(255);
        spreadRadius.add(0);
        spreadPaint = new Paint();
        spreadPaint.setAntiAlias(true);
        spreadPaint.setAlpha(255);
        spreadColor = 0x4A2A10;
        spreadPaint.setColor(spreadColor);
    }

    public void restartDraw() {
        spreadRadius.clear();
        alphas.clear();
        alphas.add(255);
        spreadRadius.add(0);
//        invalidate();
        //延迟更新，达到扩散视觉差效果
        postInvalidateDelayed(delayMilliseconds);
    }


    @Override
    protected void onDraw(Canvas canvas) {
        if (isDrawSpreadCircle) {
            for (int i = 0; i < spreadRadius.size(); i++) {
                int alpha = alphas.get(i);
                spreadPaint.setAlpha(alpha);
                int width = spreadRadius.get(i);
                //绘制扩散的圆
                canvas.drawCircle(centerX, centerY, colorWheelRadius + width, spreadPaint);
                //每次扩散圆半径递增，圆透明度递减
                if (alpha > 0 && width < 500) {
                    alpha = alpha - distance > 10 ? alpha - (int) (distance * 1.4) : 0;
                    alphas.set(i, alpha);
                    spreadRadius.set(i, width + distance);
                }
            }
            //当最外层扩散圆半径达到最大半径时添加新扩散圆
            if (spreadRadius.get(spreadRadius.size() - 1) > maxRadius) {
                spreadRadius.add(0);
                alphas.add(255);
            }
            //超过8个扩散圆，删除最先绘制的圆，即最外层的圆
            if (spreadRadius.size() >= 8) {
                alphas.remove(0);
                spreadRadius.remove(0);
            }
        }

        //绘制白色圆圈
//        drawWhiteWheel(canvas);
        //绘制色盘
        canvas.drawBitmap(colorWheelBitmap, mColorWheelRect.left, mColorWheelRect.top, null);
        //绘制外圈彩色圆环
//        canvas.drawBitmap(colorRingBitmap, mColorRingRect.left, mColorRingRect.top, null);
//        //绘制外圈彩色圆环上的按钮
//        drawColorRingBtn(canvas);
        //绘制点标记
        drawMarker(canvas);

    }

    private void drawColorRingBtn(Canvas canvas) {
        int colorRingBtnWidth = colorRingBtnBitmap.getWidth();
        int colorRingBtnHeight = colorRingBtnBitmap.getHeight();
        int left = centerWheelX - colorRingBtnWidth;
        int top = centerWheelY - colorRingRadius - colorRingBtnHeight;
        // colorRingBtnRect = new RectF(left, top, left + colorRingBtnWidth, top + colorRingBtnHeight);
        colorRingBtnPoint.x = left + colorRingBtnWidth / 2;
        colorRingBtnPoint.y = top + colorRingBtnHeight / 2;
        colorRingMatrix.preTranslate(colorRingBtnPoint.x, colorRingBtnPoint.y);
        // canvas.drawBitmap(colorRingBtnBitmap, null, colorRingBtnRect, null);
        canvas.drawBitmap(colorRingBtnBitmap, colorRingMatrix, null);
        colorRingMatrix.reset();
    }


    private void drawWhiteWheel(Canvas canvas) {
        //绘制白色圆圈
        whiteWheelPaint.setColor(Color.WHITE);
        canvas.drawCircle(centerWheelX, centerWheelY, whiteWheelRadius, whiteWheelPaint);
    }

    private void drawMarker(Canvas canvas) {
        float markerWidth = markerBitmap.getWidth();
        float markerHeight = markerBitmap.getHeight();
        Log.d("colorpicker", "drawMarker:" + " markerWidth:" + markerWidth + " markerHeight:" + markerHeight);
        // 指定图片在屏幕上显示的区域(原图大小)
        float left = (markerPoint.x - (markerWidth / 2));
        float top = (markerPoint.y - markerHeight) + markerHeight * 1 / 10;
        RectF dst = new RectF(left, top, left + markerWidth, top + markerHeight);
        //点标记上的颜色显示
        markerRadius = markerWidth / 4;
        markerRadius += 5;
        markerPaint.setColor(currentColor);//设置颜色
//        canvas.drawBitmap(markerBitmap, null, dst, null);
//        canvas.drawCircle(left + markerWidth / 2, top + markerWidth / 2 - 4, markerRadius, markerPaint);
        canvas.drawCircle(markerPoint.x, markerPoint.y, markerRadius, markerPaint);
        canvas.drawCircle(markerPoint.x, markerPoint.y, markerRadius, markerStrokePaint);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldw, int oldh) {
        Log.d("colorpicker", "onSizeChanged:" + " width:" + width + " height:" + height);
        centerX = width / 2;
        centerY = height / 2;
        if (height < width) {//如果最终的高度小于宽度
            width = height;
        }
        colorWheelRadius = (int) (width * RADIUS_WIDTH_RATIO);
        whiteWheelRadius = (int) (width * RADIUS_WIDTH_WHITE_RATIO);
        colorRingRadius = (int) (width * RADIUS_WIDTH_COLOR_RING_RATIO);
        //对色盘将要绘制的位置进行调整
        centerY -= ((height / 2) - colorRingRadius) / 2;

        ringWidth = whiteWheelRadius - colorWheelRadius;
        ringWidth = 40;
        colorRingPaint.setStrokeWidth(ringWidth);
        mColorWheelRect = new Rect(centerX - colorWheelRadius, centerY - colorWheelRadius, centerX + colorWheelRadius, centerY + colorWheelRadius);
        mColorRingRect = new Rect(centerX - colorRingRadius - ringWidth / 2, centerY - colorRingRadius - ringWidth / 2, centerX + colorRingRadius + ringWidth / 2, centerWheelY + colorRingRadius + ringWidth / 2);
        colorWheelBitmap = createColorWheelBitmap(colorWheelRadius * 2, colorWheelRadius * 2);
//        colorRingBitmap = createColorRingBitmap(colorRingRadius * 2 + ringWidth, colorRingRadius * 2 + ringWidth);
        //色盘中心位置
        centerWheelX = mColorWheelRect.left + colorWheelRadius;
        centerWheelY = mColorWheelRect.top + colorWheelRadius;
        //默认设置点标记坐标在圆心
        markerPoint.x = centerWheelX;
        markerPoint.y = centerWheelY;
    }

    //创建彩色圆环bitmap
    private Bitmap createColorRingBitmap(int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int colorCount = 12;
        int colorAngleStep = 360 / colorCount;
        int colors[] = new int[colorCount + 1];
        float hsv[] = new float[]{0f, 1f, 1f};
        for (int i = 0; i < colors.length; i++) {
            hsv[0] = 360 - (i * colorAngleStep) % 360;
            colors[i] = Color.HSVToColor(hsv);
        }
        colors[colorCount] = colors[0];
        SweepGradient sweepGradient = new SweepGradient(width / 2, height / 2, colors, null);
        RadialGradient radialGradient = new RadialGradient(width / 2, height / 2, colorRingRadius, 0xFFFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
        ComposeShader composeShader = new ComposeShader(sweepGradient, radialGradient, PorterDuff.Mode.SRC_OVER);
        colorRingPaint.setShader(composeShader);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawCircle(width / 2f, height / 2f, colorRingRadius, colorRingPaint);
        return bitmap;
    }

    //创建色盘Bitmap
    private Bitmap createColorWheelBitmap(int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int colorCount = 12;// 多少种颜色
        int colorAngleStep = 360 / colorCount;
        int[] colors = new int[colorCount + 1];
        float[] hsv = new float[]{0f, 1f, 1f};
        for (int i = 0; i < colors.length; i++) {
            // hsv[0] = 360 - (i * colorAngleStep) % 360;// 传统的样式
            // 每一步偏移90°取色， 我们需要和硬件同步的样式，确保初始颜色是红色，在顶部开始
            hsv[0] = (i * colorAngleStep + 90) % 360;
            colors[i] = Color.HSVToColor(hsv);
        }
        colors[colorCount] = colors[0];
        SweepGradient sweepGradient = new SweepGradient(width / 2f, height / 2f, colors, null);
        RadialGradient radialGradient = new RadialGradient(width / 2f, height / 2f, colorWheelRadius, 0xFFFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
        ComposeShader composeShader = new ComposeShader(sweepGradient, radialGradient, PorterDuff.Mode.SRC_OVER);
        colorWheelPaint.setShader(composeShader);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawCircle(width / 2f, height / 2f, colorWheelRadius, colorWheelPaint);

        //默认取圆心颜色
        currentColor = getColorAtPoint(markerPoint.x, markerPoint.y);
        return bitmap;
    }

    private static int colorTmp;
    /// 用于判断颜色是否发生改变
    private PointF downPointF = new PointF();//按下的位置

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        ViewGroup viewGroup = (ViewGroup) this.getParent();
        viewGroup.requestDisallowInterceptTouchEvent(true);
        int action = event.getActionMasked();
//        isDrawSpreadCircle = true;
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                colorTmp = currentColor;
                downPointF.x = event.getX();
                downPointF.y = event.getY();
            case MotionEvent.ACTION_MOVE:
                update(event);

                if (colorTmp != currentColor) {
                    onColorPickerChanger();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (colorTmp != currentColor) {
                    onStopColorPickerChanger();
                }
                restartDraw();
                break;
        }
        return super.onTouchEvent(event);
    }

    private void update(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        updateSelector(x, y);
//        updateRingSelector(x, y);
    }


    /**
     * 根据坐标获取颜色
     *
     * @param eventX
     * @param eventY
     * @return
     */
    private int getColorAtPoint(float eventX, float eventY) {
        return Color.HSVToColor(getHSVColorAtPoint(eventX, eventY));
    }

    /**
     * 根据坐标获取HSV颜色值
     *
     * @param eventX
     * @param eventY
     * @return 需要保证hsv[0]的滑动一圈的结果是从顶部开始0-360
     * hsv[1] 饱和度  内到外0-1
     * hsv[2]固定给1就行，范围也是0-1
     * <p>
     * 标准的 Math.atan2(y, x) 返回的角度范围是 -180° 到 180°
     * +180是让其取色遵循0-360的范围，不加就是从-180开始（ 加必须是180，否则品红丢失）
     * 原Math.atan2(y, -x)逆时针，改为：Math.atan2(y, x)顺时针，
     */
    private float[] getHSVColorAtPoint(float eventX, float eventY) {
        float x = eventX - centerWheelX;
        float y = eventY - centerWheelY;
        double r = Math.sqrt(x * x + y * y);// 触点与中心距离
        float[] hsv = {0, 0, 1};// HSV数组

        // 原本的标准样式的计算
        //hsv[0] = (float) ((Math.atan2(y, -x)) / Math.PI * 180f) + 180;

        //修改后， *180确保不是小数并且范围是均分的，而是范围内数值，模除确保在360之内，
        // +450是将结果从左侧-90--270的结果，调整为顶部开始0-360

        /**
         * 方式一，可行
         */
        //hsv[0] = (float) ((Math.atan2(y, x) * 180 / Math.PI) + 450) % 360;
        /**
         * 方式二，可行，二选一
         */
        hsv[0] = (float) ((Math.atan2(x, -y) * 180 / Math.PI + 360) % 360);
        //Log.i("取色", "当前角度是：" + hsv[0]+",要确保在0-360之间，初始点在顶部");

        hsv[1] = Math.max(0f, Math.min(1f, (float) (r / colorWheelRadius)));
        return hsv;
    }


    /**
     * 刷新s色盘所选择的颜色
     *
     * @param eventX
     * @param eventY
     */
    private void updateSelector(float eventX, float eventY) {
        float x = eventX - centerWheelX;
        float y = eventY - centerWheelY;
        double r = Math.sqrt(x * x + y * y);
        //判断是否在圆内


        float x1 = markerPoint.x - centerWheelX;
        float y1 = markerPoint.y - centerWheelY;

        double r1 = Math.sqrt(x1 * x1 + y1 * y1);

        Log.d("carl", "r:" + r + " colorWheelRadius:" + colorWheelRadius + " r1:" + r1);
//        if (r > (colorWheelRadius) || r1 > (colorWheelRadius+markerRadius)) {
//            //不在圆形范围内
//            return;
//        }


        if (r > (colorWheelRadius)) {
            //不在圆形范围内
            return;
        }

//        if(Math.abs( eventX - centerWheelX) > colorWheelRadius || Math.abs( eventY - centerWheelY) > colorWheelRadius){
//            //不在圆形范围内
//            return;
//        }
        //旋转外圈滑动按钮
//        colorRingMatrix.preRotate(getRotationBetweenLines(centerWheelX, centerWheelY, eventX, eventY), centerWheelX, centerWheelY);
        currentPoint.x = x + centerWheelX;
        currentPoint.y = y + centerWheelY;
        markerPoint.x = currentPoint.x;//改变点标记位置
        markerPoint.y = currentPoint.y;
        currentColor = getColorAtPoint(eventX, eventY);//获取到的颜色
        invalidate();
    }

    /**
     * 刷新色环选择
     *
     * @param eventX
     * @param eventY
     */
    private void updateRingSelector(float eventX, float eventY) {
        float x = downPointF.x - centerWheelX;
        float y = downPointF.y - centerWheelY;
        double r = Math.sqrt(x * x + y * y);//按下位置的半径
        Log.d("carl", "colorWheelRadius:" + colorWheelRadius + " markerRadius:" + markerRadius + " r:" + r);
        //判断是否在圆内,或者色环上
//        if ((r < colorRingRadius + ringWidth && r > colorRingRadius - ringWidth)) {
        if (r < colorWheelRadius + markerRadius && r > colorWheelRadius - markerRadius) {
//            colorRingMatrix.preRotate(getRotationBetweenLines(centerWheelX, centerWheelY, eventX, eventY), centerWheelX, centerWheelY);
            currentColor = getColorAtPoint(eventX, eventY);//int值颜色
            float[] hsv = getHSVColorAtPoint(eventX, eventY);//hsv值颜色
            float h = hsv[0];//hsv色盘色点角度
            float s = hsv[1];//hsv色盘色点相对于半径的比值
            float colorDotRadius = colorWheelRadius * s;//色点半径
            //根据角度和半径获取坐标
            float radian = (float) Math.toRadians(-h);
            float colorDotX = (float) (centerWheelX + Math.cos(radian) * colorDotRadius);
            float colorDotY = (float) (centerWheelY + Math.sin(radian) * colorDotRadius);
            markerPoint.x = colorDotX;
            markerPoint.y = colorDotY;
            invalidate();
        }
    }


    /**
     * 获取两条线的夹角
     *
     * @param centerX
     * @param centerY
     * @param xInView
     * @param yInView
     * @return
     */
    public static int getRotationBetweenLines(float centerX, float centerY, float xInView, float yInView) {
        double rotation = 0;
        double k1 = (double) (centerY - centerY) / (centerX * 2 - centerX);
        double k2 = (double) (yInView - centerY) / (xInView - centerX);
        double tmpDegree = Math.atan((Math.abs(k1 - k2)) / (1 + k1 * k2)) / Math.PI * 180;

        if (xInView > centerX && yInView < centerY) {  //第一象限
            rotation = 90 - tmpDegree;
        } else if (xInView > centerX && yInView > centerY) //第二象限
        {
            rotation = 90 + tmpDegree;
        } else if (xInView < centerX && yInView > centerY) { //第三象限
            rotation = 270 - tmpDegree;
        } else if (xInView < centerX && yInView < centerY) { //第四象限
            rotation = 270 + tmpDegree;
        } else if (xInView == centerX && yInView < centerY) {
            rotation = 0;
        } else if (xInView == centerX && yInView > centerY) {
            rotation = 180;
        }

        return (int) rotation;
    }

    private void onColorPickerChanger() {
        if (onColorPickerChangerListener != null) {
            int red = (currentColor & 0xff0000) >> 16;
            int green = (currentColor & 0x00ff00) >> 8;
            int blue = (currentColor & 0x0000ff);
            onColorPickerChangerListener.onColorPickerChanger(currentColor, red, green, blue);
        }

    }

    private void onStopColorPickerChanger() {
        if (onColorPickerChangerListener != null) {
            int red = (currentColor & 0xff0000) >> 16;
            int green = (currentColor & 0x00ff00) >> 8;
            int blue = (currentColor & 0x0000ff);
            onColorPickerChangerListener.onStopColorPickerChanger(currentColor, red, green, blue);
        }
    }

    public void setColor(int color) {
        float[] hsv = {0, 0, 1};
        Color.colorToHSV(color, hsv);
        isDrawSpreadCircle = false;
        //根据hsv角度及半径获取坐标
        //根据角度和半径获取坐标
        float radian = (float) Math.toRadians(-hsv[0]);
        float colorDotRadius = hsv[1] * colorWheelRadius;
        float colorDotX = (float) (centerWheelX + Math.cos(radian) * colorDotRadius);
        float colorDotY = (float) (centerWheelY + Math.sin(radian) * colorDotRadius);
        //设置marker位置
        markerPoint.x = colorDotX;
        markerPoint.y = colorDotY;
        currentColor = getColorAtPoint(markerPoint.x, markerPoint.y);//设置当前颜色
        //设置色环按钮位置
        colorRingMatrix.preRotate(getRotationBetweenLines(centerWheelX, centerWheelY, markerPoint.x, markerPoint.y), centerWheelX, centerWheelY);
        invalidate();
        onColorPickerChanger();
        // paint.setColor(Color.rgb(red, green, blue));
    }

    public void setColor(float[] hsv) {
        //根据hsv角度及半径获取坐标
        //根据角度和半径获取坐标
        float radian = (float) Math.toRadians(-hsv[0]);
        float colorDotRadius = hsv[1] * colorWheelRadius;
        float colorDotX = (float) (centerWheelX + Math.cos(radian) * colorDotRadius);
        float colorDotY = (float) (centerWheelY + Math.sin(radian) * colorDotRadius);
        isDrawSpreadCircle = false;
        //设置marker位置
        markerPoint.x = colorDotX;
        markerPoint.y = colorDotY;
        currentColor = getColorAtPoint(markerPoint.x, markerPoint.y);//设置当前颜色
        //设置色环按钮位置
        colorRingMatrix.preRotate(getRotationBetweenLines(centerWheelX, centerWheelY, markerPoint.x, markerPoint.y), centerWheelX, centerWheelY);
        invalidate();
        // paint.setColor(Color.rgb(red, green, blue));
    }

    public int getColor() {
        return currentColor;
    }

    public int[] getColorRGB() {
        return new int[]{
                (currentColor & 0xff0000) >> 16,
                (currentColor & 0x00ff00) >> 8,
                (currentColor & 0x0000ff)
        };
    }


    private OnColorPickerChangerListener onColorPickerChangerListener;//颜色选择变化监听

    public void setOnColorPickerChangerListener(OnColorPickerChangerListener onColorPickerChangerListener) {
        this.onColorPickerChangerListener = onColorPickerChangerListener;
    }

    public interface OnColorPickerChangerListener {
        void onColorPickerChanger(int currentColor, int red, int green, int blue);

        void onStopColorPickerChanger(int currentColor, int red, int green, int blue);
    }

}
