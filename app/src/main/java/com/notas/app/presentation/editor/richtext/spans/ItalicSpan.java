package com.notas.app.presentation.editor.richtext.spans;

import android.graphics.Typeface;
import android.text.style.StyleSpan;

public final class ItalicSpan extends StyleSpan implements RichSpan {

    public ItalicSpan() {
        super(Typeface.ITALIC);
    }

    @Override
    public RichSpan copy() {
        return new ItalicSpan();
    }
}
