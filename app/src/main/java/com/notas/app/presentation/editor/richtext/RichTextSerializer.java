package com.notas.app.presentation.editor.richtext;

import android.text.Spannable;
import android.text.Spanned;

/** Converte texto formatado em String (para salvar) e vice-versa. */
public interface RichTextSerializer {

    String serialize(Spanned text);

    Spannable deserialize(String data);
}
