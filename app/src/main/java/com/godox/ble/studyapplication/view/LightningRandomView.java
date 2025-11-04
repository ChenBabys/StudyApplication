package com.godox.ble.studyapplication.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * 随机的闪电样式
 */
public class LightningRandomView extends View {
    private Paint paint;
    private Path path;

    public LightningRandomView(Context context) {
        super(context);
        init();
    }

    public LightningRandomView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // 初始化 Paint
        paint = new Paint();
        paint.setColor(Color.YELLOW); // 闪电的颜色
        paint.setStyle(Paint.Style.STROKE); // 线条风格
        paint.setStrokeWidth(8); // 闪电的粗细
        paint.setAntiAlias(true); // 抗锯齿
        paint.setShadowLayer(15, 0, 0, Color.argb(100, 255, 255, 0)); // 发光效果

        // 初始化 Path
        path = new Path();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 获取 View 的宽高
        int width = getWidth();
        int height = getHeight();

        // 闪电路径参数
        float startX = width / 2f; // 闪电起始的 X 位置（居中）
        float currentY = 0; // 闪电起始的 Y 位置
        float segmentWidth = width / 5f; // 每段的水平偏移
        float segmentHeight = height / 8f; // 每段的垂直长度

        // 绘制闪电路径
        path.reset();
        path.moveTo(startX, currentY); // 起始点

        // 模拟闪电的多段锯齿状路径
        while (currentY < height) {
            // 闪电随机偏左或偏右
            float nextX = startX + (Math.random() > 0.5 ? segmentWidth : -segmentWidth);
            float nextY = currentY + segmentHeight;

            // 添加一段折线
            path.lineTo(nextX, nextY);

            // 更新起点为当前段的终点
            startX = nextX;
            currentY = nextY;
        }

        // 绘制路径
        canvas.drawPath(path, paint);
    }
}
