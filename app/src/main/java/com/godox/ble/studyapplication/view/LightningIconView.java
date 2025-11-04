package com.godox.ble.studyapplication.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class LightningIconView extends View {
    private Paint paint;
    private Path path;

    public LightningIconView(Context context) {
        super(context);
        init();
    }

    public LightningIconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LightningIconView(Context context, AttributeSet attrs, int defStyleAttr) {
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

        // 定义闪电的路径（这里使用简单的直线和曲线组合）
        float startX = getWidth() / 4f;
        float startY = getHeight() / 2f;
        float endX = 3 * getWidth() / 4f;
        float endY = getHeight() / 2f;
        float branchLength = 50f; // 分支长度
        float branchOffset = 20f; // 分支偏移量

        // 绘制闪电的主干
        path.moveTo(startX, startY);
        path.lineTo(endX, startY);

        // 绘制左边的分支
        path.moveTo(startX, startY - branchLength); // 分支起点
        path.quadTo((startX + (startX + branchOffset)) / 2, startY - branchLength - branchOffset, startX, startY); // 使用quadTo绘制曲线

        // 绘制右边的分支（注意：这里为了简化，我们直接绘制一条直线到主干，你可以根据需要调整）
        // 在实际应用中，你应该使用quadTo或cubicTo来创建平滑的曲线分支
        path.moveTo(endX, startY - branchLength);
        // 为了避免与主干重叠，我们可以稍微调整终点位置或绘制一个更复杂的曲线
        // 但为了简化示例，这里直接绘制到主干附近的一个点
        path.lineTo(endX - branchOffset / 2, startY); // 简化处理，直接绘制到主干附近

        // 注意：上面的代码中的分支绘制是简化的，实际应用中需要更精细的调整。
        // 你可能需要为每个分支使用单独的Path对象，并仔细调整控制点的位置。

        // 绘制路径
        canvas.drawPath(path, paint);
    }
}