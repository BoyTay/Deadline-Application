package com.example.studyflow.ui.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import androidx.annotation.Nullable;

public class SimplePieChartView extends View {
    private Paint backgroundPaint;
    private Paint progressPaint;
    private RectF rectF;
    private float currentPercentage = 0;
    private float targetPercentage = 0;
    private float strokeWidth = 22f; // Slimmer, more professional stroke
    private ValueAnimator animator;

    public SimplePieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(strokeWidth);
        backgroundPaint.setColor(0xFFF2F2F7); // Very light gray track (iOS/Material style)

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setStrokeWidth(strokeWidth);
        progressPaint.setColor(0xFF34C759); // Professional Apple-style Green

        rectF = new RectF();
    }

    public void setData(int done, int total) {
        float newPercentage = total > 0 ? (float) done / total : 0;
        if (newPercentage == targetPercentage) return;
        
        targetPercentage = newPercentage;
        
        if (animator != null) {
            animator.cancel();
        }

        animator = ValueAnimator.ofFloat(currentPercentage, targetPercentage);
        animator.setDuration(1000); // Slightly longer for smoother feel
        animator.setInterpolator(new DecelerateInterpolator(1.5f));
        animator.addUpdateListener(animation -> {
            currentPercentage = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        float size = Math.min(width, height) - (strokeWidth * 2);
        
        float left = (width - size) / 2;
        float top = (height - size) / 2;
        
        rectF.set(left, top, left + size, top + size);

        // Draw background track
        canvas.drawArc(rectF, 0, 360, false, backgroundPaint);

        // Draw progress arc
        if (currentPercentage > 0) {
            float sweepAngle = currentPercentage * 360;
            // Always draw from the top (-90 degrees)
            canvas.drawArc(rectF, -90, sweepAngle, false, progressPaint);
        }
    }
}
