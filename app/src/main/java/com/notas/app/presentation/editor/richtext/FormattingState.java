package com.notas.app.presentation.editor.richtext;

import java.util.Objects;

/** Formatação ativa no cursor/seleção. Imutável. */
public final class FormattingState {

    public static final FormattingState DEFAULT = new FormattingState(false, false, TextSize.BODY);

    private final boolean bold;
    private final boolean italic;
    private final TextSize size;

    public FormattingState(boolean bold, boolean italic, TextSize size) {
        this.bold = bold;
        this.italic = italic;
        this.size = size;
    }

    public boolean isBold() {
        return bold;
    }

    public boolean isItalic() {
        return italic;
    }

    public TextSize getSize() {
        return size;
    }

    public boolean has(TextStyle style) {
        return style == TextStyle.BOLD ? bold : italic;
    }

    public FormattingState with(TextStyle style, boolean enabled) {
        return style == TextStyle.BOLD
                ? new FormattingState(enabled, italic, size)
                : new FormattingState(bold, enabled, size);
    }

    public FormattingState toggle(TextStyle style) {
        return with(style, !has(style));
    }

    public FormattingState withSize(TextSize newSize) {
        return new FormattingState(bold, italic, newSize);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FormattingState)) return false;
        FormattingState other = (FormattingState) o;
        return bold == other.bold && italic == other.italic && size == other.size;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bold, italic, size);
    }
}
