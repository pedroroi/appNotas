package com.notas.app.presentation.editor.list;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Regras de listas automáticas (lógica pura, sem Android, 100% testável):
 *
 * <ul>
 *   <li>Linha "1. Arroz" + Enter → a próxima linha começa com "2. ".</li>
 *   <li>Linha "- Arroz" + Enter → a próxima linha começa com "- ".</li>
 *   <li>Enter num item vazio que continua uma lista ("2. " vazio) → encerra a lista,
 *       removendo o marcador (como no Notes da Apple).</li>
 *   <li>Ao inserir um item no meio de uma lista numerada, os itens seguintes são renumerados.</li>
 * </ul>
 *
 * Todas as edições retornadas estão em ordem DECRESCENTE de posição, para serem aplicadas
 * em sequência sem que uma desloque a outra.
 */
public final class ListContinuationEngine {

    /**
     * Calcula as edições após um '\n' ter sido inserido em {@code newlineIndex}.
     */
    public List<TextEdit> onNewLine(CharSequence text, int newlineIndex) {
        String s = text.toString();
        if (newlineIndex < 0 || newlineIndex >= s.length() || s.charAt(newlineIndex) != '\n') {
            return Collections.emptyList();
        }

        int lineStart = lineStartOf(s, newlineIndex);
        ListMarker marker = ListMarker.parse(s.substring(lineStart, newlineIndex));
        if (marker == null) {
            return Collections.emptyList();
        }

        if (!marker.hasContent() && isPrecededBySameList(s, lineStart, marker)) {
            // Item vazio no fim da lista: sai da lista removendo o marcador e o Enter.
            return Collections.singletonList(TextEdit.delete(lineStart, newlineIndex + 1));
        }

        int insertAt = newlineIndex + 1;
        ListMarker next = marker.next();
        List<TextEdit> edits = new ArrayList<>();
        if (marker.getType() == ListMarker.Type.NUMBERED) {
            edits.addAll(renumberFollowing(s, insertAt, marker.getIndent(), next.getNumber() + 1));
        }
        edits.add(TextEdit.insert(insertAt, next.render()));
        sortDescending(edits);
        return edits;
    }

    /**
     * Liga/desliga o marcador de lista na linha do cursor (botões "1." e "-" da barra de formatação).
     */
    public List<TextEdit> toggleMarker(CharSequence text, int cursor, ListMarker.Type type) {
        String s = text.toString();
        int pos = Math.max(0, Math.min(cursor, s.length()));
        int lineStart = lineStartOf(s, pos);
        int lineEnd = lineEndOf(s, pos);
        String line = s.substring(lineStart, lineEnd);
        ListMarker current = ListMarker.parse(line);

        if (current != null) {
            int start = lineStart + current.getIndent().length();
            int end = lineStart + current.getMarkerEnd();
            if (current.getType() == type) {
                return Collections.singletonList(TextEdit.delete(start, end));
            }
            ListMarker replacement = newMarker(type, s, lineStart, current.getIndent());
            return Collections.singletonList(TextEdit.replace(start, end, replacement.renderWithoutIndent()));
        }

        String indent = leadingWhitespace(line);
        ListMarker marker = newMarker(type, s, lineStart, indent);
        return Collections.singletonList(TextEdit.insert(lineStart + indent.length(), marker.renderWithoutIndent()));
    }

    private ListMarker newMarker(ListMarker.Type type, String s, int lineStart, String indent) {
        if (type == ListMarker.Type.BULLET) {
            return ListMarker.bullet(indent, ListMarker.DEFAULT_BULLET);
        }
        ListMarker previous = previousLineMarker(s, lineStart);
        boolean continues = previous != null
                && previous.getType() == ListMarker.Type.NUMBERED
                && previous.getIndent().equals(indent);
        return continues
                ? ListMarker.numbered(indent, previous.getNumber() + 1, previous.getSymbol())
                : ListMarker.numbered(indent, 1, ListMarker.DEFAULT_DELIMITER);
    }

    /** Renumera os itens numerados consecutivos que vêm depois da nova linha. */
    private List<TextEdit> renumberFollowing(String s, int newLineStart, String indent, int firstExpected) {
        List<TextEdit> edits = new ArrayList<>();
        int expected = firstExpected;
        int lineBreak = s.indexOf('\n', newLineStart);
        while (lineBreak != -1) {
            int start = lineBreak + 1;
            int nextBreak = s.indexOf('\n', start);
            int end = nextBreak == -1 ? s.length() : nextBreak;
            ListMarker m = ListMarker.parse(s.substring(start, end));
            if (m == null || m.getType() != ListMarker.Type.NUMBERED || !m.getIndent().equals(indent)) {
                break;
            }
            if (m.getNumber() != expected) {
                int numberStart = start + m.getNumberStart();
                edits.add(TextEdit.replace(numberStart, numberStart + m.getNumberLength(), String.valueOf(expected)));
            }
            expected++;
            lineBreak = nextBreak;
        }
        return edits;
    }

    private boolean isPrecededBySameList(String s, int lineStart, ListMarker marker) {
        ListMarker previous = previousLineMarker(s, lineStart);
        return previous != null
                && previous.getType() == marker.getType()
                && previous.getIndent().equals(marker.getIndent());
    }

    private ListMarker previousLineMarker(String s, int lineStart) {
        if (lineStart == 0) {
            return null;
        }
        int previousEnd = lineStart - 1;
        int previousStart = lineStartOf(s, previousEnd);
        return ListMarker.parse(s.substring(previousStart, previousEnd));
    }

    private static int lineStartOf(String s, int index) {
        return s.lastIndexOf('\n', index - 1) + 1;
    }

    private static int lineEndOf(String s, int index) {
        int i = s.indexOf('\n', index);
        return i == -1 ? s.length() : i;
    }

    private static String leadingWhitespace(String line) {
        int i = 0;
        while (i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t')) {
            i++;
        }
        return line.substring(0, i);
    }

    private static void sortDescending(List<TextEdit> edits) {
        edits.sort((a, b) -> Integer.compare(b.getStart(), a.getStart()));
    }
}
