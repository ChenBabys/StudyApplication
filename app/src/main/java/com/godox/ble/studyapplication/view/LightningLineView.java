package com.godox.ble.studyapplication.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class LightningLineView extends View {

    private Paint paint;

    public LightningLineView(Context context) {
        super(context);
        init();
    }

    public LightningLineView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.RED);
        paint.setStrokeWidth(5f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 取消绘制区域的透明度，确保闪电符号可见
        paint.setAlpha(255);

        // 定义闪电的起点和终点
        float startX = 100f;
        float startY = (float) getHeight() / 2;
        float centerY = (float) getHeight() / 2;
        float endX = 150;
        float endY = 300f;

        // 绘制主要闪电线条
        canvas.drawLine(startX, centerY, endX, centerY, paint);

        // 绘制分叉
        canvas.drawLine(endX, centerY - 30, startX, centerY, paint);
        canvas.drawLine(startX, centerY + 30, endX, centerY, paint);
    }
}