package com.godox.ble.studyapplication.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class VerticalLightningIconView extends View {
    private Paint paint;
    private Path path;

    public VerticalLightningIconView(Context context) {
        super(context);
        init();
    }

    public VerticalLightningIconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public VerticalLightningIconView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.YELLOW); // 设置闪电颜色为黄色
        paint.setStrokeWidth(10f);    // 设置闪电线条宽度
        paint.setStyle(Paint.Style.STROKE); // 设置为描边模式
        paint.setAntiAlias(true);    // 设置抗锯齿

        path = new Path();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 重置路径
        path.reset();

        // 定义闪电的路径（垂直方向）
        float centerX = getWidth() / 2f;
        float topY = 50f; // 闪电顶部的Y坐标
        float bottomY = getHeight() - 50f; // 闪电底部的Y坐标
        float branchLength = 50f; // 分支长度的一半（因为分支会在两侧对称绘制）
        float branchOffset = 20f; // 分支与中心的偏移量

        // 绘制闪电的主干（垂直线）
        path.moveTo(centerX, topY);
        path.lineTo(centerX, bottomY);

        // 绘制左侧的分支（曲线）
        float leftBranchStartY = topY + branchLength; // 左侧分支的起始Y坐标
        path.moveTo(centerX - branchOffset, leftBranchStartY); // 分支起点
        path.quadTo(centerX - branchOffset / 2, topY, centerX, topY + branchLength / 2); // 使用quadTo绘制左侧分支的曲线

        // 绘制右侧的分支（曲线，与左侧对称）
        float rightBranchStartY = leftBranchStartY; // 右侧分支的起始Y坐标与左侧相同
        path.moveTo(centerX + branchOffset, rightBranchStartY); // 分支起点
        path.quadTo(centerX + branchOffset / 2, topY, centerX, topY + branchLength / 2); // 使用quadTo绘制右侧分支的曲线

        // 注意：这里的quadTo控制点可能需要进一步调整以获得更满意的闪电形状。

        // 绘制路径
        canvas.drawPath(path, paint);
    }
}