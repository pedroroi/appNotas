package com.notas.app.presentation.editor.richtext;

import android.text.Editable;
import android.text.TextWatcher;

import java.util.function.Supplier;

/**
 * Aplica a formatação ativa (ex.: negrito ligado sem seleção) a todo texto recém-inserido.
 */
public final class TypingStyleWatcher implements TextWatcher {

    private final RichTextFormatter formatter;
    private final Supplier<FormattingState> activeState;
    private int pendingStart = -1;
    private int pendingEnd = -1;

    public TypingStyleWatcher(RichTextFormatter formatter, Supplier<FormattingState> activeState) {
        this.formatter = formatter;
        this.activeState = activeState;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // não utilizado
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        if (count > 0) {
            pendingStart = start;
            pendingEnd = start + count;
        }
    }

    @Override
    public void afterTextChanged(Editable editable) {
        if (pendingStart < 0) {
            return;
        }
        int start = pendingStart;
        int end = Math.min(pendingEnd, editable.length());
        pendingStart = -1;
        pendingEnd = -1;
        if (start < end) {
            formatter.applyState(editable, start, end, activeState.get());
        }
    }
}
