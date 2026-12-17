package com.notas.app.presentation.editor.richtext;

import android.text.Editable;
import android.text.Spanned;

/** Lê e aplica formatação (negrito, itálico, tamanho) em trechos de texto. */
public interface RichTextFormatter {

    /** Formatação no cursor (start == end) ou comum a toda a seleção. */
    FormattingState stateAt(Spanned text, int start, int end);

    /** Liga o estilo na seleção; se toda a seleção já o tiver, desliga. */
    void toggleStyle(Editable text, int start, int end, TextStyle style);

    void applySize(Editable text, int start, int end, TextSize size);

    /** Aplica exatamente o estado informado ao trecho (usado no texto recém-digitado). */
    void applyState(Editable text, int start, int end, FormattingState state);
}
