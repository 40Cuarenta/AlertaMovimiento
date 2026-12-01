package com.moviles.alertamovimiento.presentation.common;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import com.moviles.alertamovimiento.R;
import java.util.HashMap;
import java.util.Map;

public final class DotMatrixTextView extends View {

    private static final int ROWS = 7;
    private static final Map<Character, int[]> GLYPHS = crearMapaGlifos();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String text = "";
    private float textSizePx;
    private boolean center = false;

    public DotMatrixTextView(Context context) {
        super(context);
        init(context, null);
    }

    public DotMatrixTextView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public DotMatrixTextView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, @Nullable AttributeSet attrs) {
        float density = context.getResources().getDisplayMetrics().density;
        textSizePx = 24f * density;
        int color = 0xFF1A1D1B;

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.DotMatrixTextView);
            String attrText = a.getString(R.styleable.DotMatrixTextView_dmText);
            if (attrText != null) {
                text = attrText;
            }
            textSizePx = a.getDimension(R.styleable.DotMatrixTextView_dmTextSize, textSizePx);
            color = a.getColor(R.styleable.DotMatrixTextView_dmTextColor, color);
            center = a.getBoolean(R.styleable.DotMatrixTextView_dmCenter, false);
            a.recycle();
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    public void setText(@Nullable String newText) {
        String safe = newText != null ? newText : "";
        if (!safe.equals(text)) {
            text = safe;
            requestLayout();
            invalidate();
        }
    }

    public void setTextColor(@ColorInt int color) {
        if (paint.getColor() != color) {
            paint.setColor(color);
            invalidate();
        }
    }

    private float getPitch() {
        return textSizePx / ROWS;
    }

    private int getGlyphCols(char ch) {
        switch (ch) {
            case '.':
            case ',':
            case ':':
                return 2;
            case ' ':
            case '-':
            case '+':
            case '°':
                return 3;
            case '/':
                return 4;
            default:
                return 5;
        }
    }

    private int calculateTotalCols() {
        if (text.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < text.length(); i++) {
            total += getGlyphCols(Character.toUpperCase(text.charAt(i)));
            if (i < text.length() - 1) {
                total += 1;
            }
        }
        return total;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float pitch = getPitch();
        int cols = calculateTotalCols();
        int desiredWidth = Math.round(cols * pitch) + getPaddingLeft() + getPaddingRight();
        int desiredHeight = Math.round(ROWS * pitch) + getPaddingTop() + getPaddingBottom();

        setMeasuredDimension(
                resolveSize(Math.max(1, desiredWidth), widthMeasureSpec),
                resolveSize(Math.max(1, desiredHeight), heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (text.isEmpty()) {
            return;
        }

        float pitch = getPitch();
        float radius = pitch * 0.36f;
        int totalCols = calculateTotalCols();
        float contentWidth = totalCols * pitch;
        float contentHeight = ROWS * pitch;

        float startX = getPaddingLeft();
        if (center) {
            float availableW = getWidth() - getPaddingLeft() - getPaddingRight();
            startX = getPaddingLeft() + Math.max(0f, (availableW - contentWidth) * 0.5f);
        }
        float availableH = getHeight() - getPaddingTop() - getPaddingBottom();
        float startY = getPaddingTop() + Math.max(0f, (availableH - contentHeight) * 0.5f);

        int colCursor = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = Character.toUpperCase(text.charAt(i));
            int cols = getGlyphCols(ch);
            int[] rows = GLYPHS.get(ch);
            if (rows != null) {
                for (int r = 0; r < ROWS; r++) {
                    int rowBits = rows[r];
                    for (int c = 0; c < cols; c++) {
                        int mask = 1 << (cols - 1 - c);
                        if ((rowBits & mask) != 0) {
                            float cx = startX + ((colCursor + c + 0.5f) * pitch);
                            float cy = startY + ((r + 0.5f) * pitch);
                            canvas.drawCircle(cx, cy, radius, paint);
                        }
                    }
                }
            }
            colCursor += cols + 1;
        }
    }

    private static Map<Character, int[]> crearMapaGlifos() {
        Map<Character, int[]> m = new HashMap<>();
        m.put('0', new int[] {0b01110, 0b10001, 0b10011, 0b10101, 0b11001, 0b10001, 0b01110});
        m.put('1', new int[] {0b00100, 0b01100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110});
        m.put('2', new int[] {0b01110, 0b10001, 0b00001, 0b00110, 0b01000, 0b10000, 0b11111});
        m.put('3', new int[] {0b01110, 0b10001, 0b00001, 0b00110, 0b00001, 0b10001, 0b01110});
        m.put('4', new int[] {0b00010, 0b00110, 0b01010, 0b10010, 0b11111, 0b00010, 0b00010});
        m.put('5', new int[] {0b11111, 0b10000, 0b11110, 0b00001, 0b00001, 0b10001, 0b01110});
        m.put('6', new int[] {0b00110, 0b01000, 0b10000, 0b11110, 0b10001, 0b10001, 0b01110});
        m.put('7', new int[] {0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b01000, 0b01000});
        m.put('8', new int[] {0b01110, 0b10001, 0b10001, 0b01110, 0b10001, 0b10001, 0b01110});
        m.put('9', new int[] {0b01110, 0b10001, 0b10001, 0b01111, 0b00001, 0b00010, 0b01100});

        m.put('.', new int[] {0b00, 0b00, 0b00, 0b00, 0b00, 0b11, 0b11});
        m.put(',', new int[] {0b00, 0b00, 0b00, 0b00, 0b01, 0b01, 0b10});
        m.put(':', new int[] {0b00, 0b11, 0b11, 0b00, 0b11, 0b11, 0b00});
        m.put('-', new int[] {0b000, 0b000, 0b000, 0b111, 0b000, 0b000, 0b000});
        m.put('+', new int[] {0b000, 0b010, 0b010, 0b111, 0b010, 0b010, 0b000});
        m.put('°', new int[] {0b010, 0b101, 0b010, 0b000, 0b000, 0b000, 0b000});
        m.put('/', new int[] {0b0001, 0b0001, 0b0010, 0b0100, 0b0100, 0b1000, 0b1000});
        m.put('%', new int[] {0b11001, 0b11001, 0b00010, 0b00100, 0b01000, 0b10011, 0b10011});
        m.put(' ', new int[] {0, 0, 0, 0, 0, 0, 0});

        m.put('A', new int[] {0b01110, 0b10001, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001});
        m.put('C', new int[] {0b01110, 0b10001, 0b10000, 0b10000, 0b10000, 0b10001, 0b01110});
        m.put('E', new int[] {0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b11111});
        m.put('F', new int[] {0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b10000});
        m.put('I', new int[] {0b01110, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110});
        m.put('K', new int[] {0b10001, 0b10010, 0b10100, 0b11000, 0b10100, 0b10010, 0b10001});
        m.put('N', new int[] {0b10001, 0b11001, 0b10101, 0b10011, 0b10001, 0b10001, 0b10001});
        m.put('O', new int[] {0b01110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110});
        m.put('S', new int[] {0b01111, 0b10000, 0b10000, 0b01110, 0b00001, 0b00001, 0b11110});
        m.put('X', new int[] {0b10001, 0b10001, 0b01010, 0b00100, 0b01010, 0b10001, 0b10001});
        m.put('Y', new int[] {0b10001, 0b10001, 0b01010, 0b00100, 0b00100, 0b00100, 0b00100});
        m.put('Z', new int[] {0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b10000, 0b11111});
        return m;
    }
}
