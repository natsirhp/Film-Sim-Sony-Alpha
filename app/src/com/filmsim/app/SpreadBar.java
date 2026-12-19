package com.filmsim.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

/**
 * One row of short items spread evenly across the width: the first at the left edge, the last at the right
 * edge and equal gaps between. Text shrinks only when the items would not fit with a small gap.
 */
public class SpreadBar extends View {
    private static final float SIZE_SP = 17f, MIN_GAP_DP = 8f;
    private static final String SAMPLE = "0123456789MAPSFISO/.+-x%K";

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect bounds = new Rect();
    private String[] items = new String[0];
    private float ascent, descent;

    public SpreadBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setTypeface(Typeface.SANS_SERIF);
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(sp());
    }

    private float sp() {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, SIZE_SP, getResources().getDisplayMetrics());
    }

    public void setItems(String[] items) {
        this.items = items;
        invalidate();
    }

    /** Room above and below taken from the tallest glyphs of either font, so nothing is clipped. */
    private void measureFont() {
        Typeface normal = paint.getTypeface();
        ascent = -paint.ascent();
        descent = paint.descent();
        Typeface[] faces = {normal, CamFont.face(getContext())};
        for (Typeface t : faces) {
            if (t == null) continue;
            paint.setTypeface(t);
            paint.getTextBounds(SAMPLE, 0, SAMPLE.length(), bounds);
            ascent = Math.max(ascent, Math.max(-paint.ascent(), -bounds.top));
            descent = Math.max(descent, Math.max(paint.descent(), bounds.bottom));
        }
        paint.setTypeface(normal);
    }

    private float pad() {
        return 4 * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        paint.setTextSize(sp());
        measureFont();
        setMeasuredDimension(View.MeasureSpec.getSize(widthSpec), (int) Math.ceil(ascent + descent + 2 * pad()));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (items.length == 0) return;
        float width = getWidth();
        float minGap = MIN_GAP_DP * getResources().getDisplayMetrics().density;
        float size = sp();
        paint.setTextSize(size);
        float total = 0;
        for (String s : items) total += CamFont.measure(getContext(), s, paint);
        float need = total + minGap * (items.length - 1);
        if (need > width) {
            size = size * width / need;
            paint.setTextSize(size);
            total = 0;
            for (String s : items) total += CamFont.measure(getContext(), s, paint);
        }
        float gap = items.length > 1 ? (width - total) / (items.length - 1) : 0;
        float x = items.length > 1 ? 0 : (width - total) / 2;
        float baseline = pad() + ascent * size / sp();
        for (String s : items) {
            x += CamFont.run(getContext(), canvas, s, x, baseline, paint) + gap;
        }
    }
}
