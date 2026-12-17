package com.notas.app.presentation.editor.richtext;

/** Conteúdo do editor pronto para salvar: texto rico serializado + texto puro. */
public final class RichContent {

    private final String serialized;
    private final String plainText;

    public RichContent(String serialized, String plainText) {
        this.serialized = serialized;
        this.plainText = plainText;
    }

    public String getSerialized() {
        return serialized;
    }

    public String getPlainText() {
        return plainText;
    }
}
