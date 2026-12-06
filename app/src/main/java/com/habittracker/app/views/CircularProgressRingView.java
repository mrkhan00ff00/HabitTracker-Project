package com.habittracker.app.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

public class CircularProgressRingView extends View {
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();
    private float animatedPercent = 0f;

    public CircularProgressRingView(Context context) {
        super(context);
        init();
    }

    public CircularProgressRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularProgressRingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(28f);
        trackPaint.setColor(Color.parseColor("#242B5A"));
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(28f);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(Color.parseColor("#22C55E"));
    }

    public void setProgressAnimated(int targetPercent) {
        int clamped = Math.max(0, Math.min(100, targetPercent));
        ValueAnimator animator = ValueAnimator.ofFloat(0f, clamped);
        animator.setDuration(750);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            animatedPercent = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float pad = 22f;
        arcBounds.set(pad, pad, w - pad, h - pad);
        SweepGradient gradient = new SweepGradient(
                w / 2f,
                h / 2f,
                new int[]{
                        Color.parseColor("#10B981"),
                        Color.parseColor("#2DD4BF"),
                        Color.parseColor("#34D399"),
                        Color.parseColor("#10B981")
                },
                null
        );
        progressPaint.setShader(gradient);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawOval(arcBounds, trackPaint);
        float sweepAngle = (animatedPercent / 100f) * 360f;
        canvas.drawArc(arcBounds, -90f, sweepAngle, false, progressPaint);
    }
}
