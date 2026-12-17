package com.notas.app.presentation.editor.list;

/** Uma substituição de texto no intervalo [start, end). Objeto de valor imutável. */
public final class TextEdit {

    private final int start;
    private final int end;
    private final String replacement;

    private TextEdit(int start, int end, String replacement) {
        this.start = start;
        this.end = end;
        this.replacement = replacement;
    }

    public static TextEdit insert(int at, String text) {
        return new TextEdit(at, at, text);
    }

    public static TextEdit delete(int start, int end) {
        return new TextEdit(start, end, "");
    }

    public static TextEdit replace(int start, int end, String text) {
        return new TextEdit(start, end, text);
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public String getReplacement() {
        return replacement;
    }

    /** Aplica a edição a uma String (útil em testes e em qualquer código sem Android). */
    public String applyTo(String text) {
        return text.substring(0, start) + replacement + text.substring(end);
    }

    @Override
    public String toString() {
        return "TextEdit[" + start + "," + end + ")->\"" + replacement + "\"";
    }
}
