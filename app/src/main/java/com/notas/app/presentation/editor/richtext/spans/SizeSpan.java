package com.notas.app.presentation.editor.richtext.spans;

import android.text.style.RelativeSizeSpan;

import com.notas.app.presentation.editor.richtext.TextSize;

public final class SizeSpan extends RelativeSizeSpan implements RichSpan {

    private final TextSize size;

    public SizeSpan(TextSize size) {
        super(size.getMultiplier());
        this.size = size;
    }

    public TextSize getTextSize() {
        return size;
    }

    @Override
    public RichSpan copy() {
        return new SizeSpan(size);
    }
}
