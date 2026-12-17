package com.notas.app.presentation.editor.list;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Marcador de lista no início de uma linha: numerado ("1.", "2)") ou com marcador ("-", "•", "*").
 * Classe pura, sem dependência do Android.
 */
public final class ListMarker {

    public enum Type { NUMBERED, BULLET }

    public static final String DEFAULT_DELIMITER = ".";
    public static final String DEFAULT_BULLET = "-";

    // "1." / "12)" seguidos de espaço+conteúdo, ou sozinhos no fim da linha. "1.5 kg" NÃO é lista.
    private static final Pattern NUMBERED_PATTERN =
            Pattern.compile("^([ \\t]*)(\\d{1,9})([.)])(?:[ \\t]+(.*))?$");
    // "-" / "•" / "*" seguidos de espaço+conteúdo, ou sozinhos. "-5 graus" NÃO é lista.
    private static final Pattern BULLET_PATTERN =
            Pattern.compile("^([ \\t]*)([-•*])(?:[ \\t]+(.*))?$");

    private final Type type;
    private final String indent;
    private final int number;
    private final String symbol;
    private final boolean hasContent;
    private final int markerEnd;

    private ListMarker(Type type, String indent, int number, String symbol, boolean hasContent, int markerEnd) {
        this.type = type;
        this.indent = indent;
        this.number = number;
        this.symbol = symbol;
        this.hasContent = hasContent;
        this.markerEnd = markerEnd;
    }

    public static ListMarker numbered(String indent, int number, String delimiter) {
        return new ListMarker(Type.NUMBERED, indent, number, delimiter, false, -1);
    }

    public static ListMarker bullet(String indent, String symbol) {
        return new ListMarker(Type.BULLET, indent, 0, symbol, false, -1);
    }

    /** Lê o marcador de uma linha (sem o '\n'). Retorna {@code null} se a linha não for item de lista. */
    public static ListMarker parse(String line) {
        Matcher m = NUMBERED_PATTERN.matcher(line);
        if (m.matches()) {
            String content = m.group(4);
            int end = content != null ? m.start(4) : line.length();
            return new ListMarker(Type.NUMBERED, m.group(1), Integer.parseInt(m.group(2)), m.group(3),
                    content != null && !content.trim().isEmpty(), end);
        }
        m = BULLET_PATTERN.matcher(line);
        if (m.matches()) {
            String content = m.group(3);
            int end = content != null ? m.start(3) : line.length();
            return new ListMarker(Type.BULLET, m.group(1), 0, m.group(2),
                    content != null && !content.trim().isEmpty(), end);
        }
        return null;
    }

    /** Marcador do próximo item: "1." vira "2.", "-" continua "-". */
    public ListMarker next() {
        return type == Type.NUMBERED ? numbered(indent, number + 1, symbol) : bullet(indent, symbol);
    }

    /** Texto do marcador com indentação e espaço final, ex.: "  2. ". */
    public String render() {
        return indent + renderWithoutIndent();
    }

    /** Texto do marcador sem indentação, ex.: "2. ". */
    public String renderWithoutIndent() {
        return (type == Type.NUMBERED ? number + symbol : symbol) + " ";
    }

    public Type getType() {
        return type;
    }

    public String getIndent() {
        return indent;
    }

    public int getNumber() {
        return number;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean hasContent() {
        return hasContent;
    }

    /** Posição, dentro da linha, onde o conteúdo do item começa (após marcador e espaços). */
    public int getMarkerEnd() {
        return markerEnd;
    }

    /** Posição, dentro da linha, onde os dígitos começam (apenas para listas numeradas). */
    public int getNumberStart() {
        return indent.length();
    }

    public int getNumberLength() {
        return String.valueOf(number).length();
    }
}
