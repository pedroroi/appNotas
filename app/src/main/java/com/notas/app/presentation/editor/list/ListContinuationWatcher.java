package com.notas.app.presentation.editor.list;

import android.text.Editable;
import android.text.TextWatcher;

import java.util.List;

/**
 * Adaptador entre o {@link android.widget.EditText} e o {@link ListContinuationEngine}:
 * detecta quando o usuário pressiona Enter e aplica as edições calculadas pelo motor.
 */
public final class ListContinuationWatcher implements TextWatcher {

    private static final int NONE = -1;

    private final ListContinuationEngine engine;
    private int pendingNewline = NONE;
    private boolean applying;

    public ListContinuationWatcher(ListContinuationEngine engine) {
        this.engine = engine;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // não utilizado
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        if (applying) {
            return;
        }
        // Um único '\n' adicionado no fim do trecho inserido. Cobre tanto a tecla Enter
        // simples quanto teclados que reenviam a palavra em composição junto com o Enter.
        if (count > 0 && count == before + 1) {
            int last = start + count - 1;
            if (s.charAt(last) == '\n' && !containsNewline(s, start, last)) {
                pendingNewline = last;
            }
        }
    }

    @Override
    public void afterTextChanged(Editable editable) {
        if (pendingNewline == NONE) {
            return;
        }
        int index = pendingNewline;
        pendingNewline = NONE;
        if (index >= editable.length() || editable.charAt(index) != '\n') {
            return;
        }
        List<TextEdit> edits = engine.onNewLine(editable, index);
        if (edits.isEmpty()) {
            return;
        }
        applying = true;
        try {
            EditableEdits.apply(editable, edits);
        } finally {
            applying = false;
        }
    }

    private static boolean containsNewline(CharSequence s, int from, int to) {
        for (int i = from; i < to; i++) {
            if (s.charAt(i) == '\n') {
                return true;
            }
        }
        return false;
    }
}
