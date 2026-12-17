package com.notas.app.presentation.editor.list;

import android.text.Editable;

import java.util.List;

/** Aplica uma lista de {@link TextEdit} (em ordem decrescente) a um {@link Editable}. */
public final class EditableEdits {

    private EditableEdits() {
    }

    public static void apply(Editable editable, List<TextEdit> edits) {
        for (TextEdit edit : edits) {
            editable.replace(edit.getStart(), edit.getEnd(), edit.getReplacement());
        }
    }
}
