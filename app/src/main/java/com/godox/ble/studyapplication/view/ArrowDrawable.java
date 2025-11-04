package com.godox.ble.studyapplication.view;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PointF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;

public class ArrowDrawable extends Drawable {
    private Paint paint;
    private Path path;
    private PointF startPoint;
    private PointF endPoint;
 
    public ArrowDrawable(PointF startPoint, PointF endPoint) {
        this.startPoint = startPoint;
        this.endPoint = endPoint;
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.FILL);
        path = new Path();
    }
 
    @Override
    public void draw(@NonNull Canvas canvas) {
        path.reset();
        path.moveTo(endPoint.x, endPoint.y); // 箭头的起点
 
        // 计算方向向量
        float dx = startPoint.x - endPoint.x;
        float dy = startPoint.y - endPoint.y;
 
        // 计算与方向向量垂直的单位向量
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        float perpendicularX = dy / length;
        float perpendicularY = -dx / length;
 
        // 缩放单位向量到合适大小
        float arrowSize = 10; // 或者其他适当的大小
        float arrowX = endPoint.x + perpendicularX * arrowSize;
        float arrowY = endPoint.y + perpendicularY * arrowSize;
 
        // 绘制三角形
        path.lineTo(arrowX - perpendicularY * arrowSize / 2, arrowY + perpendicularX * arrowSize / 2);
        path.lineTo(arrowX + perpendicularY * arrowSize / 2, arrowY - perpendicularX * arrowSize / 2);
        path.close(); // 闭合路径
 
        canvas.drawPath(path, paint);
    }
 
    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }
 
    @Override
    public void setColorFilter(ColorFilter cf) {
        paint.setColorFilter(cf);
    }
 
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}