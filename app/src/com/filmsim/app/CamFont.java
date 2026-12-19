package com.filmsim.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;

/**
 * F5.6 by Sora Sagano (SIL Open Font License, see assets/F5.6_OFL.txt). It only has letters, digits and a
 * few marks, so every other character is left in the camera's own font.
 */
final class CamFont {
    private static Typeface face;
    private static boolean tried;

    static Typeface face(Context context) {
        if (!tried) {
            tried = true;
            try {
                face = Typeface.createFromAsset(context.getAssets(), "fonts/F5.6-Regular.otf");
            } catch (Throwable t) {
                face = null;
            }
        }
        return face;
    }

    private static boolean has(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9'
                || c == ' ' || c == '.' || c == ':' || c == '/' || c == '-';
    }

    private static int runEnd(CharSequence s, int from) {
        boolean in = has(s.charAt(from));
        int i = from + 1;
        while (i < s.length() && has(s.charAt(i)) == in) i++;
        return i;
    }

    /** For text views: the same text with the font applied to the characters it has. */
    static CharSequence apply(Context context, CharSequence text) {
        Typeface f = face(context);
        if (f == null || text == null || text.length() == 0) return text;
        Spannable out = new SpannableString(text);
        for (int i = 0; i < out.length(); ) {
            int end = runEnd(out, i);
            if (has(out.charAt(i))) out.setSpan(new Face(f), i, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            i = end;
        }
        return out;
    }

    static float measure(Context context, String s, Paint paint) {
        return run(context, null, s, 0, 0, paint);
    }

    /** Draws from x leftwards-aligned and returns the width; with no canvas it only measures. */
    static float run(Context context, Canvas canvas, String s, float x, float y, Paint paint) {
        Typeface f = face(context);
        Typeface normal = paint.getTypeface();
        float at = x;
        for (int i = 0; i < s.length(); ) {
            int end = runEnd(s, i);
            paint.setTypeface(f != null && has(s.charAt(i)) ? f : normal);
            if (canvas != null) canvas.drawText(s, i, end, at, y, paint);
            at += paint.measureText(s, i, end);
            i = end;
        }
        paint.setTypeface(normal);
        return at - x;
    }

    private static final class Face extends MetricAffectingSpan {
        private final Typeface face;

        Face(Typeface face) {
            this.face = face;
        }

        @Override
        public void updateDrawState(TextPaint paint) {
            paint.setTypeface(face);
        }

        @Override
        public void updateMeasureState(TextPaint paint) {
            paint.setTypeface(face);
        }
    }
}
