package com.notas.app.presentation.editor.richtext.spans;

import android.graphics.Typeface;
import android.text.style.StyleSpan;

public final class BoldSpan extends StyleSpan implements RichSpan {

    public BoldSpan() {
        super(Typeface.BOLD);
    }

    @Override
    public RichSpan copy() {
        return new BoldSpan();
    }
}
