package com.notas.app.presentation.editor;

import com.notas.app.domain.model.Note;

/** Estado da tela do editor. Imutável. */
public final class EditorUiState {

    private final String content;
    private final long timestamp;
    private final boolean isNew;

    private EditorUiState(String content, long timestamp, boolean isNew) {
        this.content = content;
        this.timestamp = timestamp;
        this.isNew = isNew;
    }

    public static EditorUiState newNote(long now) {
        return new EditorUiState("", now, true);
    }

    public static EditorUiState from(Note note) {
        return new EditorUiState(note.getContent(), note.getUpdatedAt(), false);
    }

    public EditorUiState withContent(String newContent, long newTimestamp) {
        return new EditorUiState(newContent, newTimestamp, isNew);
    }

    public String getContent() {
        return content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isNew() {
        return isNew;
    }
}
