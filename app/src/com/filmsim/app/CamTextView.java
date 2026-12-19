package com.filmsim.app;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.TextView;

/** A TextView whose text is set in {@link CamFont} where the font has the characters. */
public class CamTextView extends TextView {
    public CamTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void setText(CharSequence text, BufferType type) {
        CharSequence styled = CamFont.apply(getContext(), text);
        super.setText(styled, styled == text ? type : BufferType.SPANNABLE);
    }
}
