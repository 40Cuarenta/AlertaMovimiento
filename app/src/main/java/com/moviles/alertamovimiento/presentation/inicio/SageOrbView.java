package com.moviles.alertamovimiento.presentation.inicio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;

public final class SageOrbView extends View {

    private static final int DOT_COUNT = 56;

    private final Paint paintHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintOrb = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintInnerRim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintDot = new Paint(Paint.ANTI_ALIAS_FLAG);

    private boolean disponible = true;
    private boolean activo = false;

    public SageOrbView(Context context) {
        super(context);
        init();
    }

    public SageOrbView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SageOrbView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paintInnerRim.setStyle(Paint.Style.STROKE);
        paintDot.setStyle(Paint.Style.FILL);
    }

    public void setEstado(boolean disponible, boolean activo) {
        if (this.disponible != disponible || this.activo != activo) {
            this.disponible = disponible;
            this.activo = activo;
            actualizarShaders(getWidth(), getHeight());
            invalidate();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        actualizarShaders(w, h);
    }

    private void actualizarShaders(int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float maxR = Math.min(w, h) * 0.5f;
        float orbR = maxR * 0.86f;

        int centerColor;
        int edgeColor;
        int haloColor;

        if (!disponible) {
            centerColor = 0xFFD9C5C5;
            edgeColor = 0xFFB89696;
            haloColor = 0x26DC2626;
        } else if (activo) {
            centerColor = 0xFFA2C6B5;
            edgeColor = 0xFF6B9482;
            haloColor = 0x3D6B9482;
        } else {
            centerColor = 0xFFB8D1C4;
            edgeColor = 0xFF84A696;
            haloColor = 0x2984A696;
        }

        paintHalo.setShader(
                new RadialGradient(
                        cx,
                        cy,
                        maxR,
                        new int[] {haloColor, 0x0084A696},
                        new float[] {0.72f, 1.0f},
                        Shader.TileMode.CLAMP));

        paintOrb.setShader(
                new RadialGradient(
                        cx - orbR * 0.16f,
                        cy - orbR * 0.16f,
                        orbR * 1.15f,
                        new int[] {centerColor, edgeColor},
                        new float[] {0.15f, 1.0f},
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
        float orbR = maxR * 0.86f;
        float density = getResources().getDisplayMetrics().density;

        canvas.drawCircle(cx, cy, maxR, paintHalo);
        canvas.drawCircle(cx, cy, orbR, paintOrb);

        paintInnerRim.setStrokeWidth(1.2f * density);
        paintInnerRim.setColor(0x55FFFFFF);
        canvas.drawCircle(cx, cy, orbR - density, paintInnerRim);

        float dotRingR = orbR * 0.90f;
        float dotRadius = 1.6f * density;
        for (int i = 0; i < DOT_COUNT; i++) {
            double angle = (2.0 * Math.PI * i) / DOT_COUNT - (Math.PI * 0.5);
            float dx = cx + (float) (Math.cos(angle) * dotRingR);
            float dy = cy + (float) (Math.sin(angle) * dotRingR);
            float alphaFactor = activo ? 0.90f : 0.60f;
            int alpha = Math.round(255 * alphaFactor);
            paintDot.setColor((alpha << 24) | 0x00FFFFFF);
            canvas.drawCircle(dx, dy, dotRadius, paintDot);
        }
    }
}
