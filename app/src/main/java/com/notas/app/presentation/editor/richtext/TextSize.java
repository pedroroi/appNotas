package com.notas.app.presentation.editor.richtext;

import androidx.annotation.StringRes;

import com.notas.app.R;

/** Tamanhos de texto disponíveis, relativos ao tamanho base do editor. */
public enum TextSize {
    TITLE(1.6f, R.string.size_title),
    HEADING(1.35f, R.string.size_heading),
    SUBHEADING(1.15f, R.string.size_subheading),
    BODY(1f, R.string.size_body),
    SMALL(0.85f, R.string.size_small);

    private final float multiplier;
    @StringRes
    private final int labelRes;

    TextSize(float multiplier, @StringRes int labelRes) {
        this.multiplier = multiplier;
        this.labelRes = labelRes;
    }

    public float getMultiplier() {
        return multiplier;
    }

    @StringRes
    public int getLabelRes() {
        return labelRes;
    }

    /** Converte o nome salvo de volta para o enum; valores desconhecidos viram {@link #BODY}. */
    public static TextSize fromName(String name) {
        for (TextSize size : values()) {
            if (size.name().equals(name)) {
                return size;
            }
        }
        return BODY;
    }
}
