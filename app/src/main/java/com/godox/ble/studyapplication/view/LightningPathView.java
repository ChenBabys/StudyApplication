package com.godox.ble.studyapplication.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * 压根不像闪电
 */
public class LightningPathView extends View {
    private Paint paint;
    private Path path;

    public LightningPathView(Context context) {
        super(context);
        init();
    }

    public LightningPathView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LightningPathView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.WHITE); // 设置闪电颜色
        paint.setStrokeWidth(8f);    // 设置闪电线条宽度
        paint.setStyle(Paint.Style.STROKE); // 设置为描边模式
        paint.setAntiAlias(true);    // 设置抗锯齿

        path = new Path();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 重置路径
        path.reset();

        // 定义闪电的路径
        float startX = 100f;
        float startY = getHeight() / 2f;
        float endX = 300f;
        float endY = getHeight() / 2f;

        // 移动到起点
        path.moveTo(startX, startY);

        // 绘制闪电的主干
        path.lineTo(endX, endY);

        // 定义分支的偏移量和长度
        float branchLength = 50f;
        float branchOffset = 20f;

        // 添加左边分支
        path.moveTo(startX, startY); // 回到起点以添加分支
        path.rQuadTo(-branchOffset, -branchLength, -branchOffset, branchLength); // 使用rQuadTo绘制曲线分支
        path.rQuadTo(0, branchLength * 2, branchOffset, branchLength); // 绘制另一个分支

        // 添加到路径中（注意：这里我们其实应该使用新的moveTo来开始新的分支路径，但为了简化，我们直接连接到主干上，你可能需要调整以避免线条重叠）
        // 在实际应用中，你可能需要为每个分支创建一个新的Path对象或使用更复杂的逻辑来避免重叠

        // 为了简化示例，我们直接绘制右边的直线分支
        // 更好的做法是使用quadTo或rQuadTo为每个分支创建平滑的曲线
        path.lineTo(endX, startY - branchLength); // 假设这是一个分支的起点（实际上应该是一个更平滑的曲线）
        path.lineTo(endX, startY); // 连接到主干
        path.lineTo(endX, startY + branchLength); // 另一个分支的起点（同样需要平滑处理）
        path.lineTo(endX, startY); // 回到主干结束点

        // 注意：上面的代码只是为了演示如何添加路径到Path对象，它并不会绘制出一个漂亮的闪电形状。
        // 在实际应用中，你需要为每个分支使用quadTo或cubicTo方法来创建平滑的曲线。

        // 由于上面的路径添加方式存在问题（例如重叠和直线分支），下面是一个更简单的示例，只绘制主干和两个简单的分支：

        // 重置路径并重新绘制
        path.reset();
        path.moveTo(startX, startY);
        path.lineTo(endX, startY); // 主干（这里简化为水平线，你可以根据需要调整）

        // 左边分支
        path.moveTo(startX, startY - branchLength); // 分支起点（可以调整位置）
        path.quadTo((startX + startX + branchOffset) / 2, startY - branchLength - branchOffset, startX, startY); // 使用quadTo绘制曲线

        // 右边分支（类似地，你可以调整位置和曲线）
        path.moveTo(endX, startY - branchLength);
        path.quadTo((endX + endX - branchOffset) / 2, startY - branchLength - branchOffset, endX, startY);

        // 绘制路径
        canvas.drawPath(path, paint);
    }
}