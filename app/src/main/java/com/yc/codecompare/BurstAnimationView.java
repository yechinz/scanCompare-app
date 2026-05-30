package com.yc.codecompare;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BurstAnimationView extends View {

    private Paint paint;
    private List<Particle> particles = new ArrayList<>();
    private Random random = new Random();
    private boolean isAnimating = false;
    private int particleColor = Color.parseColor("#22c55e"); // 默认绿色

    public BurstAnimationView(Context context) {
        super(context);
        init();
    }

    public BurstAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BurstAnimationView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
    }

    /**
     * 触发气泡炸裂动画
     * @param isMatch true=绿色成功, false=红色失败
     */
    public void startBurst(boolean isMatch) {
        if (isAnimating) return;
        isAnimating = true;

        particleColor = isMatch
                ? Color.parseColor("#22c55e")
                : Color.parseColor("#ef4444");

        particles.clear();

        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        // 生成粒子：大小不一的圆球
        int count = 35;
        for (int i = 0; i < count; i++) {
            float size = random.nextFloat() * 12 + 4; // 4~16dp
            float angle = (float) (2 * Math.PI * i / count) + (random.nextFloat() - 0.5f) * 0.5f;
            float distance = random.nextFloat() * 120 + 60; // 飞行距离
            float duration = random.nextFloat() * 400 + 300; // 300~700ms

            // 颜色变化：基础色 + 随机明暗
            int color = adjustColor(particleColor, random.nextFloat() * 0.4f - 0.2f);

            particles.add(new Particle(
                    cx, cy,
                    cx + (float) Math.cos(angle) * distance,
                    cy + (float) Math.sin(angle) * distance,
                    size,
                    color,
                    duration
            ));
        }

        // 额外添加一些小水滴粒子（模拟滋水效果）
        for (int i = 0; i < 20; i++) {
            float size = random.nextFloat() * 5 + 2; // 2~7dp 小水滴
            float angle = (float) (2 * Math.PI * random.nextFloat());
            float distance = random.nextFloat() * 180 + 40;
            float duration = random.nextFloat() * 500 + 400;

            int color = adjustColor(particleColor, random.nextFloat() * 0.3f);
            particles.add(new Particle(
                    cx, cy,
                    cx + (float) Math.cos(angle) * distance,
                    cy + (float) Math.sin(angle) * distance,
                    size,
                    color,
                    duration
            ));
        }

        // 启动动画
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(800);
        animator.setInterpolator(new AccelerateInterpolator(0.8f));
        animator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            for (Particle p : particles) {
                float localProgress = Math.min(1f, progress / (p.duration / 800f));
                // 使用弹性插值让粒子有弹跳感
                float easedProgress = easeOutBack(localProgress);
                p.currentX = p.startX + (p.endX - p.startX) * easedProgress;
                p.currentY = p.startY + (p.endY - p.startY) * easedProgress;
                // 粒子逐渐缩小并透明
                p.currentAlpha = 1f - localProgress * localProgress;
                p.currentSize = p.size * (1f - localProgress * 0.6f);
            }
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isAnimating = false;
                particles.clear();
                invalidate();
            }
        });
        animator.start();
    }

    /**
     * 弹性缓出函数
     */
    private float easeOutBack(float t) {
        float s = 1.70158f;
        return (float) (1 + (t - 1) * (t - 1) * ((s + 1) * (t - 1) + s));
    }

    /**
     * 调整颜色明暗
     */
    private int adjustColor(int color, float factor) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        r = Math.max(0, Math.min(1, r + factor));
        g = Math.max(0, Math.min(1, g + factor));
        b = Math.max(0, Math.min(1, b + factor));
        return Color.argb(255,
                (int) (r * 255),
                (int) (g * 255),
                (int) (b * 255));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (particles.isEmpty()) return;

        for (Particle p : particles) {
            paint.setColor(p.color);
            paint.setAlpha((int) (p.currentAlpha * 255));
            canvas.drawCircle(p.currentX, p.currentY, p.currentSize, paint);
        }
    }

    private static class Particle {
        float startX, startY;
        float endX, endY;
        float currentX, currentY;
        float size, currentSize;
        int color;
        float currentAlpha;
        float duration;

        Particle(float startX, float startY, float endX, float endY,
                 float size, int color, float duration) {
            this.startX = startX;
            this.startY = startY;
            this.endX = endX;
            this.endY = endY;
            this.currentX = startX;
            this.currentY = startY;
            this.size = size;
            this.currentSize = size;
            this.color = color;
            this.currentAlpha = 1f;
            this.duration = duration;
        }
    }
}
