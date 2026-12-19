package com.filmsim.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.style.ReplacementSpan;

/** A round dot drawn as a shape, so it is a true circle whatever the font draws for the bullet character. */
final class DotSpan extends ReplacementSpan {
    private final int color;

    DotSpan(int color) {
        this.color = color;
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        return Math.round(paint.getTextSize() * 0.8f);
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
        float size = paint.getTextSize();
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(color);
        canvas.drawCircle(x + size * 0.32f, y - size * 0.34f, size * 0.24f, dot);
    }
}
