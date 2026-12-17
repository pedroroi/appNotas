package com.notas.app.presentation.editor.richtext;

import android.text.Editable;
import android.text.Spanned;

import com.notas.app.presentation.editor.richtext.spans.BoldSpan;
import com.notas.app.presentation.editor.richtext.spans.ItalicSpan;
import com.notas.app.presentation.editor.richtext.spans.RichSpan;
import com.notas.app.presentation.editor.richtext.spans.SizeSpan;

import java.util.ArrayList;
import java.util.List;

/** Implementação de {@link RichTextFormatter} baseada em spans do Android. */
public final class SpanRichTextFormatter implements RichTextFormatter {

    /** Spans não se expandem sozinhos; o texto novo recebe o estilo pelo {@link TypingStyleWatcher}. */
    static final int SPAN_FLAGS = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;

    @Override
    public FormattingState stateAt(Spanned text, int start, int end) {
        if (text == null || text.length() == 0) {
            return FormattingState.DEFAULT;
        }
        int s = Math.max(0, Math.min(start, end));
        int e = Math.min(text.length(), Math.max(start, end));
        if (s < e) {
            return stateOfRange(text, s, e);
        }
        // Cursor: herda do caractere anterior; no início da linha, do seguinte.
        int pos = s;
        if (pos > 0 && text.charAt(pos - 1) != '\n') {
            return stateOfRange(text, pos - 1, pos);
        }
        if (pos < text.length() && text.charAt(pos) != '\n') {
            return stateOfRange(text, pos, pos + 1);
        }
        // Linha vazia: mantém negrito/itálico, mas volta ao tamanho de corpo.
        return pos > 0
                ? stateOfRange(text, pos - 1, pos).withSize(TextSize.BODY)
                : FormattingState.DEFAULT;
    }

    @Override
    public void toggleStyle(Editable text, int start, int end, TextStyle style) {
        Class<? extends RichSpan> type = spanClassOf(style);
        boolean alreadyApplied = covers(text, start, end, type);
        removeInRange(text, start, end, type);
        if (!alreadyApplied) {
            text.setSpan(newStyleSpan(style), start, end, SPAN_FLAGS);
        }
    }

    @Override
    public void applySize(Editable text, int start, int end, TextSize size) {
        if (start >= end) {
            return;
        }
        removeInRange(text, start, end, SizeSpan.class);
        if (size != TextSize.BODY) {
            text.setSpan(new SizeSpan(size), start, end, SPAN_FLAGS);
        }
    }

    @Override
    public void applyState(Editable text, int start, int end, FormattingState state) {
        if (start >= end) {
            return;
        }
        for (TextStyle style : TextStyle.values()) {
            removeInRange(text, start, end, spanClassOf(style));
            if (state.has(style)) {
                text.setSpan(newStyleSpan(style), start, end, SPAN_FLAGS);
            }
        }
        applySize(text, start, end, state.getSize());
    }

    private FormattingState stateOfRange(Spanned text, int start, int end) {
        return new FormattingState(
                covers(text, start, end, BoldSpan.class),
                covers(text, start, end, ItalicSpan.class),
                sizeAt(text, start));
    }

    private TextSize sizeAt(Spanned text, int position) {
        for (SizeSpan span : text.getSpans(position, position + 1, SizeSpan.class)) {
            if (text.getSpanStart(span) <= position && text.getSpanEnd(span) > position) {
                return span.getTextSize();
            }
        }
        return TextSize.BODY;
    }

    /** Verifica se spans do tipo cobrem todo o intervalo [start, end), sem buracos. */
    private boolean covers(Spanned text, int start, int end, Class<?> type) {
        if (start >= end) {
            return false;
        }
        List<int[]> ranges = new ArrayList<>();
        for (Object span : text.getSpans(start, end, type)) {
            ranges.add(new int[]{text.getSpanStart(span), text.getSpanEnd(span)});
        }
        ranges.sort((a, b) -> Integer.compare(a[0], b[0]));
        int covered = start;
        for (int[] range : ranges) {
            if (range[0] > covered) {
                return false;
            }
            covered = Math.max(covered, range[1]);
            if (covered >= end) {
                return true;
            }
        }
        return false;
    }

    /** Remove o tipo de span do intervalo, preservando as partes que ficam fora dele. */
    private <T extends RichSpan> void removeInRange(Editable text, int start, int end, Class<T> type) {
        for (T span : text.getSpans(start, end, type)) {
            int spanStart = text.getSpanStart(span);
            int spanEnd = text.getSpanEnd(span);
            if (spanEnd <= start || spanStart >= end) {
                continue;
            }
            text.removeSpan(span);
            if (spanStart < start) {
                text.setSpan(span.copy(), spanStart, start, SPAN_FLAGS);
            }
            if (spanEnd > end) {
                text.setSpan(span.copy(), end, spanEnd, SPAN_FLAGS);
            }
        }
    }

    private static Class<? extends RichSpan> spanClassOf(TextStyle style) {
        return style == TextStyle.BOLD ? BoldSpan.class : ItalicSpan.class;
    }

    private static RichSpan newStyleSpan(TextStyle style) {
        return style == TextStyle.BOLD ? new BoldSpan() : new ItalicSpan();
    }
}
