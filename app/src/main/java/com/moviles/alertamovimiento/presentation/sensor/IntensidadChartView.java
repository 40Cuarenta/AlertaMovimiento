package com.moviles.alertamovimiento.presentation.sensor;

import static com.moviles.alertamovimiento.domain.model.ConfiguracionUmbrales.UMBRAL_MOVIMIENTO_FUERTE_DEFAULT;
import static com.moviles.alertamovimiento.domain.model.ConfiguracionUmbrales.UMBRAL_POSIBLE_CAIDA_DEFAULT;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import androidx.annotation.Nullable;
import java.util.Arrays;

public final class IntensidadChartView extends View {

    private static final int CAPACIDAD_MUESTRAS = 36;
    private static final float ESCALA_MAXIMA = 20.0f;
    private static final float UMBRAL_FUERTE = UMBRAL_MOVIMIENTO_FUERTE_DEFAULT;
    private static final float UMBRAL_CAIDA = UMBRAL_POSIBLE_CAIDA_DEFAULT;

    private static final int[] RGB_STROKE = {
        0xFF00E5FF,
        0xFF5B8DEF,
        0xFFA855F7,
        0xFFEC4899,
        0xFFF59E0B,
        0xFF10B981,
        0xFF00E5FF
    };

    private static final int[] RGB_FILL = {
        0x4800E5FF,
        0x445B8DEF,
        0x44A855F7,
        0x44EC4899,
        0x44F59E0B,
        0x4410B981,
        0x4800E5FF
    };

    private final float[] muestras = new float[CAPACIDAD_MUESTRAS];
    private final Paint paintLinea = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintRelleno = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintUmbral = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAxisText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintHeadGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintHeadDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path pathLinea = new Path();
    private final Path pathRelleno = new Path();
    private final Matrix gradientMatrix = new Matrix();

    private LinearGradient strokeGradient;
    private LinearGradient fillGradient;
    private ValueAnimator rgbAnimator;
    private float phase = 0f;
    private boolean activo = false;

    public IntensidadChartView(Context context) {
        super(context);
        inicializar(context);
    }

    public IntensidadChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        inicializar(context);
    }

    public IntensidadChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        inicializar(context);
    }

    private void inicializar(Context context) {
        float density = context.getResources().getDisplayMetrics().density;

        paintLinea.setStyle(Paint.Style.STROKE);
        paintLinea.setStrokeWidth(2.6f * density);
        paintLinea.setStrokeCap(Paint.Cap.ROUND);
        paintLinea.setStrokeJoin(Paint.Join.ROUND);

        paintRelleno.setStyle(Paint.Style.FILL);

        paintUmbral.setStyle(Paint.Style.STROKE);
        paintUmbral.setStrokeWidth(1.0f * density);
        paintUmbral.setColor(0x36FFFFFF);
        paintUmbral.setPathEffect(new DashPathEffect(new float[] {5f * density, 5f * density}, 0f));

        paintAxisText.setColor(0x78FFFFFF);
        paintAxisText.setTextSize(10f * density);

        paintHeadGlow.setStyle(Paint.Style.FILL);
        paintHeadGlow.setColor(0x55FFFFFF);

        paintHeadDot.setStyle(Paint.Style.FILL);
        paintHeadDot.setColor(0xFFFFFFFF);

        Arrays.fill(muestras, 0f);

        rgbAnimator = ValueAnimator.ofFloat(0f, 1f);
        rgbAnimator.setDuration(3600L);
        rgbAnimator.setRepeatCount(ValueAnimator.INFINITE);
        rgbAnimator.setInterpolator(new LinearInterpolator());
        rgbAnimator.addUpdateListener(
                anim -> {
                    phase = (float) anim.getAnimatedValue();
                    invalidate();
                });
    }

    public void setActivo(boolean activo) {
        if (this.activo == activo) {
            return;
        }
        this.activo = activo;
        if (activo && isAttachedToWindow() && !rgbAnimator.isStarted()) {
            rgbAnimator.start();
        } else if (!activo && rgbAnimator.isStarted()) {
            rgbAnimator.cancel();
        }
        invalidate();
    }

    public void agregarMuestra(float intensidad) {
        float valor = Math.max(0f, Math.min(ESCALA_MAXIMA, intensidad));
        System.arraycopy(muestras, 1, muestras, 0, CAPACIDAD_MUESTRAS - 1);
        muestras[CAPACIDAD_MUESTRAS - 1] = valor;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (activo && !rgbAnimator.isStarted()) {
            rgbAnimator.start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (rgbAnimator.isStarted()) {
            rgbAnimator.cancel();
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            strokeGradient =
                    new LinearGradient(
                            0f, 0f, w, 0f, RGB_STROKE, null, Shader.TileMode.REPEAT);
            fillGradient =
                    new LinearGradient(
                            0f, 0f, w, 0f, RGB_FILL, null, Shader.TileMode.REPEAT);
            paintLinea.setShader(strokeGradient);
            paintRelleno.setShader(fillGradient);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float padLeft = 24f * density;
        float padRight = 8f * density;
        float padTop = height * 0.12f;
        float padBottom = height * 0.12f;
        float chartWidth = Math.max(1f, width - padLeft - padRight);
        float altoUtil = Math.max(1f, height - padTop - padBottom);
        float bottomY = height - padBottom;

        if (strokeGradient != null && fillGradient != null) {
            gradientMatrix.setTranslate(phase * width, 0f);
            strokeGradient.setLocalMatrix(gradientMatrix);
            fillGradient.setLocalMatrix(gradientMatrix);
        }

        float yFuerte = bottomY - ((UMBRAL_FUERTE / ESCALA_MAXIMA) * altoUtil);
        float yCaida = bottomY - ((UMBRAL_CAIDA / ESCALA_MAXIMA) * altoUtil);
        canvas.drawLine(padLeft, yFuerte, width - padRight, yFuerte, paintUmbral);
        canvas.drawLine(padLeft, yCaida, width - padRight, yCaida, paintUmbral);

        canvas.drawText("14", 0f, yCaida + 3f * density, paintAxisText);
        canvas.drawText("6", 2f * density, yFuerte + 3f * density, paintAxisText);
        canvas.drawText("0", 2f * density, bottomY, paintAxisText);

        pathLinea.reset();
        pathRelleno.reset();

        float pasoX = chartWidth / (CAPACIDAD_MUESTRAS - 1);
        float prevX = padLeft;
        float prevY = bottomY - ((muestras[0] / ESCALA_MAXIMA) * altoUtil);
        pathLinea.moveTo(prevX, prevY);
        pathRelleno.moveTo(prevX, bottomY);
        pathRelleno.lineTo(prevX, prevY);

        for (int i = 1; i < CAPACIDAD_MUESTRAS; i++) {
            float x = padLeft + (i * pasoX);
            float y = bottomY - ((muestras[i] / ESCALA_MAXIMA) * altoUtil);
            float midX = (prevX + x) * 0.5f;
            pathLinea.cubicTo(midX, prevY, midX, y, x, y);
            pathRelleno.cubicTo(midX, prevY, midX, y, x, y);
            prevX = x;
            prevY = y;
        }

        pathRelleno.lineTo(prevX, bottomY);
        pathRelleno.close();

        paintRelleno.setAlpha(activo ? 210 : 90);
        paintLinea.setAlpha(activo ? 255 : 135);
        canvas.drawPath(pathRelleno, paintRelleno);
        canvas.drawPath(pathLinea, paintLinea);

        // Punto vivo al final de la curva
        canvas.drawCircle(prevX, prevY, 6.5f * density, paintHeadGlow);
        canvas.drawCircle(prevX, prevY, 3.2f * density, paintHeadDot);
    }
}
