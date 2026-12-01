package com.moviles.alertamovimiento.presentation.sensor;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import androidx.annotation.Nullable;

public final class RgbActivityOrbView extends View {

    private static final int DOT_COUNT = 56;
    private static final float MAX_INTENSIDAD = 20.0f;
    private static final int[] RGB_SPECTRUM = {
        0xFF00E5FF, // Cyan
        0xFF4F7BFF, // Azul eléctrico
        0xFFA855F7, // Violeta
        0xFFEC4899, // Magenta
        0xFFFB7185, // Coral
        0xFFF59E0B, // Ámbar
        0xFF10B981, // Esmeralda
        0xFF00E5FF  // Cierre continuo
    };

    private final Paint paintHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintSpectrumRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintCore = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintInnerGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix shaderMatrix = new Matrix();

    private SweepGradient sweepShader;
    private ValueAnimator animator;

    private boolean activo = false;
    private float intensidadSuavizada = 0f;
    private float huePhase = 0f;

    public RgbActivityOrbView(Context context) {
        super(context);
        init();
    }

    public RgbActivityOrbView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RgbActivityOrbView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paintSpectrumRing.setStyle(Paint.Style.STROKE);
        paintSpectrumRing.setStrokeCap(Paint.Cap.ROUND);

        paintCore.setStyle(Paint.Style.FILL);
        paintInnerGlow.setStyle(Paint.Style.FILL);
        paintDot.setStyle(Paint.Style.FILL);

        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(4200L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(
                anim -> {
                    float step = 0.0045f + (intensidadSuavizada / MAX_INTENSIDAD) * 0.015f;
                    huePhase = (huePhase + step) % 1.0f;
                    invalidate();
                });
    }

    public void setEstado(boolean activo, float intensidad) {
        boolean cambioActivo = this.activo != activo;
        this.activo = activo;

        float clamped = Math.max(0f, Math.min(MAX_INTENSIDAD, intensidad));
        if (!activo) {
            this.intensidadSuavizada = 0f;
        } else {
            this.intensidadSuavizada = (this.intensidadSuavizada * 0.55f) + (clamped * 0.45f);
        }

        if (cambioActivo) {
            if (activo && isAttachedToWindow() && !animator.isStarted()) {
                animator.start();
            } else if (!activo && animator.isStarted()) {
                animator.cancel();
            }
        }
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (activo && !animator.isStarted()) {
            animator.start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator.isStarted()) {
            animator.cancel();
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float maxR = Math.min(w, h) * 0.5f;
        float coreR = maxR * 0.80f;

        sweepShader = new SweepGradient(cx, cy, RGB_SPECTRUM, null);
        paintSpectrumRing.setShader(sweepShader);

        paintCore.setShader(
                new RadialGradient(
                        cx - coreR * 0.18f,
                        cy - coreR * 0.22f,
                        coreR * 1.25f,
                        new int[] {0xFF28312C, 0xFF1A1F1D},
                        new float[] {0.1f, 1.0f},
                        Shader.TileMode.CLAMP));

        paintHalo.setShader(
                new RadialGradient(
                        cx,
                        cy,
                        maxR,
                        new int[] {0x3081A594, 0x0081A594},
                        new float[] {0.65f, 1.0f},
                        Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float maxR = Math.min(w, h) * 0.5f;
        float density = getResources().getDisplayMetrics().density;

        float norm = Math.min(1f, intensidadSuavizada / MAX_INTENSIDAD);
        float pulseScale = activo ? (1.0f + norm * 0.045f) : 1.0f;
        float coreR = maxR * 0.78f * pulseScale;

        // 1. Halo exterior reactivo al color RGB dominante actual
        if (activo) {
            int dominantColor = sampleSpectrumColor(huePhase);
            int alphaHalo = Math.round(48 + norm * 92);
            int haloCenter = (alphaHalo << 24) | (dominantColor & 0x00FFFFFF);
            paintHalo.setShader(
                    new RadialGradient(
                            cx,
                            cy,
                            maxR,
                            new int[] {haloCenter, 0x00000000},
                            new float[] {0.55f, 1.0f},
                            Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, maxR, paintHalo);
        } else {
            canvas.drawCircle(cx, cy, maxR, paintHalo);
        }

        // 2. Aro degradado multicolor RGB animado
        if (sweepShader != null) {
            shaderMatrix.setRotate(huePhase * 360f, cx, cy);
            sweepShader.setLocalMatrix(shaderMatrix);
        }
        float ringWidth = (activo ? (5.0f + norm * 5.0f) : 3.0f) * density;
        paintSpectrumRing.setStrokeWidth(ringWidth);
        paintSpectrumRing.setAlpha(activo ? 245 : 95);
        canvas.drawCircle(cx, cy, coreR + (ringWidth * 0.45f), paintSpectrumRing);

        // 3. Núcleo oscuro tipo cristal ahumado para máximo contraste de la tipografía LED
        canvas.drawCircle(cx, cy, coreR, paintCore);

        // 4. Sutil resplandor interior RGB en el borde del núcleo cuando está activo
        if (activo) {
            int edgeRgb = sampleSpectrumColor((huePhase + 0.18f) % 1.0f);
            int edgeAlpha = Math.round(28 + norm * 65);
            paintInnerGlow.setShader(
                    new RadialGradient(
                            cx,
                            cy,
                            coreR,
                            new int[] {0x00000000, (edgeAlpha << 24) | (edgeRgb & 0x00FFFFFF)},
                            new float[] {0.55f, 1.0f},
                            Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, coreR, paintInnerGlow);
        }

        // 5. Anillo interior de puntos LED con degradado RGB cambiante
        float dotRingR = coreR * 0.88f;
        float baseDotR = (activo ? 1.75f : 1.45f) * density;
        for (int i = 0; i < DOT_COUNT; i++) {
            float pos = (float) i / DOT_COUNT;
            double angle = (2.0 * Math.PI * pos) - (Math.PI * 0.5);
            float dx = cx + (float) (Math.cos(angle) * dotRingR);
            float dy = cy + (float) (Math.sin(angle) * dotRingR);

            if (activo) {
                int dotColor = sampleSpectrumColor((pos + huePhase) % 1.0f);
                float activeSweep = Math.max(0.18f, norm);
                boolean lit = pos <= activeSweep || (i % 2 == 0);
                int alpha = lit ? 235 : 85;
                paintDot.setColor((alpha << 24) | (dotColor & 0x00FFFFFF));
                float r = lit ? baseDotR * (1.0f + norm * 0.35f) : baseDotR * 0.8f;
                canvas.drawCircle(dx, dy, r, paintDot);
            } else {
                paintDot.setColor(0x55FFFFFF);
                canvas.drawCircle(dx, dy, baseDotR, paintDot);
            }
        }
    }

    private int sampleSpectrumColor(float t) {
        float scaled = (t - (float) Math.floor(t)) * (RGB_SPECTRUM.length - 1);
        int idx = (int) Math.floor(scaled);
        float frac = scaled - idx;
        int c1 = RGB_SPECTRUM[idx];
        int c2 = RGB_SPECTRUM[Math.min(idx + 1, RGB_SPECTRUM.length - 1)];

        int r = Math.round(Color.red(c1) + (Color.red(c2) - Color.red(c1)) * frac);
        int g = Math.round(Color.green(c1) + (Color.green(c2) - Color.green(c1)) * frac);
        int b = Math.round(Color.blue(c1) + (Color.blue(c2) - Color.blue(c1)) * frac);
        return Color.rgb(r, g, b);
    }
}
