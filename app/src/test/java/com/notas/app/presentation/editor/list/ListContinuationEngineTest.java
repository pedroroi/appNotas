package com.notas.app.presentation.editor.list;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class ListContinuationEngineTest {

    private final ListContinuationEngine engine = new ListContinuationEngine();

    /** Simula o usuário apertando Enter na posição do cursor (marcada por '|'). */
    private String pressEnter(String textWithCursor) {
        int cursor = textWithCursor.indexOf('|');
        String text = textWithCursor.replace("|", "");
        String afterEnter = text.substring(0, cursor) + "\n" + text.substring(cursor);
        return apply(afterEnter, engine.onNewLine(afterEnter, cursor));
    }

    private String toggle(String textWithCursor, ListMarker.Type type) {
        int cursor = textWithCursor.indexOf('|');
        String text = textWithCursor.replace("|", "");
        return apply(text, engine.toggleMarker(text, cursor, type));
    }

    private static String apply(String text, List<TextEdit> edits) {
        String result = text;
        for (TextEdit edit : edits) {
            result = edit.applyTo(result);
        }
        return result;
    }

    @Test
    public void numberedItem_continuesWithNextNumber() {
        assertEquals("1. Arroz\n2. ", pressEnter("1. Arroz|"));
    }

    @Test
    public void bareOne_continuesWithTwo() {
        assertEquals("1.\n2. ", pressEnter("1.|"));
    }

    @Test
    public void bulletItem_continuesWithBullet() {
        assertEquals("- Arroz\n- ", pressEnter("- Arroz|"));
    }

    @Test
    public void otherBulletSymbols_areKept() {
        assertEquals("• Leite\n• ", pressEnter("• Leite|"));
        assertEquals("* Leite\n* ", pressEnter("* Leite|"));
    }

    @Test
    public void parenthesisDelimiter_isKept() {
        assertEquals("1) Um\n2) ", pressEnter("1) Um|"));
    }

    @Test
    public void indentation_isKept() {
        assertEquals("  3. Sub\n  4. ", pressEnter("  3. Sub|"));
    }

    @Test
    public void emptyItemAfterList_exitsList() {
        assertEquals("1. Arroz\n", pressEnter("1. Arroz\n2. |"));
        assertEquals("- Arroz\n", pressEnter("- Arroz\n- |"));
    }

    @Test
    public void plainText_isUntouched() {
        assertEquals("Olá\n", pressEnter("Olá|"));
        assertEquals("1.5 kg\n", pressEnter("1.5 kg|"));
        assertEquals("-5 graus\n", pressEnter("-5 graus|"));
    }

    @Test
    public void splittingAnItem_movesTextToNewItem() {
        assertEquals("1. Arroz\n2. Feijão", pressEnter("1. Arroz|Feijão"));
    }

    @Test
    public void insertingInMiddle_renumbersFollowingItems() {
        assertEquals("1. A\n2. \n3. B\n4. C\nfim", pressEnter("1. A|\n2. B\n3. C\nfim"));
    }

    @Test
    public void renumbering_stopsAtDifferentIndent() {
        assertEquals("1. A\n2. \n  2. sub", pressEnter("1. A|\n  2. sub"));
    }

    @Test
    public void toggleNumbered_addsAndRemovesMarker() {
        assertEquals("1. Tarefa", toggle("Tare|fa", ListMarker.Type.NUMBERED));
        assertEquals("Tarefa", toggle("1. Tare|fa", ListMarker.Type.NUMBERED));
    }

    @Test
    public void toggleNumbered_continuesPreviousNumber() {
        assertEquals("1. A\n2. B", toggle("1. A\n|B", ListMarker.Type.NUMBERED));
    }

    @Test
    public void toggleBullet_replacesNumberedMarker() {
        assertEquals("- Item", toggle("1. It|em", ListMarker.Type.BULLET));
    }

    @Test
    public void notANewline_returnsNoEdits() {
        assertTrue(engine.onNewLine("abc", 1).isEmpty());
    }
}
