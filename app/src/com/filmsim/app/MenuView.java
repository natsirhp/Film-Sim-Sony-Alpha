package com.filmsim.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Minimal menu: black ground, label left, value right, hairline dividers and one red marker on the
 * selected row. A full menu covers the screen; a compact one is a short panel at the bottom so the
 * picture stays visible while choosing something that changes it.
 */
public class MenuView extends View {
    private static final int WHITE = 0xFFFFFFFF, GREY = 0xFF909090, HINT = 0xFFB0B0B0, LINE = 0xFF2A2A2A, RED = 0xFFE0001A;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String[] labels = new String[0];
    private String[] values = new String[0];
    private int selected;
    private String footer = "";
    private boolean full;
    private View below;

    public MenuView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setTypeface(Typeface.SANS_SERIF);
    }

    /** rows are the visible ones only; a compact panel sits above the view given as below, if it is showing. */
    public void show(String[] labels, String[] values, int selected, String footer, boolean full, View below) {
        this.labels = labels;
        this.values = values;
        this.selected = selected;
        this.footer = footer;
        this.full = full;
        this.below = below;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float u = h / 480f;
        float pad = 24 * u, rowH = 46 * u, textSize = 23 * u, smallSize = 14 * u, footLine = 18 * u;

        paint.setTextSize(smallSize);
        List<String> foot = wrap(footer, w - 2 * pad);
        float footH = foot.size() * footLine + 12 * u;
        float panelH = labels.length * rowH + footH;
        // read the height here, after layout, so a hidden or resized info line leaves no gap
        int inset = below != null && below.getVisibility() == VISIBLE ? below.getHeight() : 0;
        float top = full ? 0 : h - inset - panelH;

        paint.setColor(0xFF000000);
        canvas.drawRect(0, top, w, full ? h : top + panelH, paint);

        float y = full ? Math.max(0, (h - panelH) / 2) : top;
        for (int i = 0; i < labels.length; i++) {
            boolean on = i == selected;
            if (on) {
                paint.setColor(RED);
                canvas.drawRect(0, y + 10 * u, 6 * u, y + rowH - 10 * u, paint);
            }
            float baseline = y + rowH / 2 + textSize * 0.36f;
            paint.setTextSize(textSize);
            paint.setTextAlign(Paint.Align.LEFT);
            paint.setColor(on ? WHITE : GREY);
            CamFont.run(getContext(), canvas, labels[i], pad, baseline, paint);

            float room = w - 2 * pad - CamFont.measure(getContext(), labels[i], paint) - 20 * u;
            float wide = CamFont.measure(getContext(), values[i], paint);
            if (wide > room) paint.setTextSize(textSize * room / wide);
            paint.setColor(WHITE);
            // runs are drawn left to right, so the right edge is found by measuring first
            float at = w - pad - CamFont.measure(getContext(), values[i], paint);
            CamFont.run(getContext(), canvas, values[i], at, baseline, paint);

            y += rowH;
            if (i < labels.length - 1) {
                paint.setColor(LINE);
                canvas.drawRect(pad, y - Math.max(1, u), w - pad, y, paint);
            }
        }

        paint.setTextSize(smallSize);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setColor(HINT);
        float footY = y + 6 * u + smallSize;
        for (String line : foot) {
            canvas.drawText(line, pad, footY, paint);
            footY += footLine;
        }
    }

    /** Word wrap at the current text size; new lines in the text are kept. */
    private List<String> wrap(String text, float width) {
        List<String> out = new ArrayList<String>();
        for (String part : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            for (String word : part.split(" ")) {
                if (line.length() > 0 && paint.measureText(line + " " + word) > width) {
                    out.add(line.toString());
                    line.setLength(0);
                }
                if (line.length() > 0) line.append(' ');
                line.append(word);
            }
            out.add(line.toString());
        }
        return out;
    }
}
