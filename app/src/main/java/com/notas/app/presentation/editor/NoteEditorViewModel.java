package com.notas.app.presentation.editor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.notas.app.domain.common.Clock;
import com.notas.app.domain.model.Note;
import com.notas.app.domain.usecase.DeleteNoteUseCase;
import com.notas.app.domain.usecase.GetNoteUseCase;
import com.notas.app.domain.usecase.SaveNoteUseCase;

/**
 * ViewModel do editor. Carrega a nota, salva automaticamente e apaga notas que ficaram vazias.
 * Sobrevive a rotações de tela, mantendo o texto mais recente.
 */
public final class NoteEditorViewModel extends ViewModel {

    private final GetNoteUseCase getNote;
    private final SaveNoteUseCase saveNote;
    private final DeleteNoteUseCase deleteNote;
    private final Clock clock;

    private final MutableLiveData<EditorUiState> uiState = new MutableLiveData<>();
    private Note current;
    private boolean started;
    private boolean deleted;

    public NoteEditorViewModel(GetNoteUseCase getNote,
                               SaveNoteUseCase saveNote,
                               DeleteNoteUseCase deleteNote,
                               Clock clock) {
        this.getNote = getNote;
        this.saveNote = saveNote;
        this.deleteNote = deleteNote;
        this.clock = clock;
    }

    public LiveData<EditorUiState> getUiState() {
        return uiState;
    }

    /** @param noteId id da nota existente, ou {@code null} para uma nova nota */
    public void start(String noteId) {
        if (started) {
            return;
        }
        started = true;
        if (noteId == null) {
            uiState.setValue(EditorUiState.newNote(clock.now()));
            return;
        }
        getNote.execute(noteId, note -> {
            current = note;
            uiState.setValue(note == null ? EditorUiState.newNote(clock.now()) : EditorUiState.from(note));
        });
    }

    /**
     * Recebe o conteúdo atual do editor.
     *
     * @param leaving {@code true} quando o usuário está saindo da tela; só então uma nota
     *                vazia é apagada (evita apagar a nota enquanto o texto é reescrito).
     */
    public void onContentChanged(String serialized, String plainText, boolean leaving) {
        EditorUiState state = uiState.getValue();
        if (state == null || deleted) {
            return;
        }
        boolean blank = plainText.trim().isEmpty();
        if (blank) {
            if (leaving && current != null) {
                deleteNote.execute(current.getId());
                current = null;
            }
        } else if (current == null || !serialized.equals(current.getContent())) {
            current = saveNote.execute(current, serialized, plainText);
        }
        long timestamp = current != null ? current.getUpdatedAt() : state.getTimestamp();
        uiState.setValue(state.withContent(serialized, timestamp));
    }

    public void deleteCurrentNote() {
        if (current != null) {
            deleteNote.execute(current.getId());
            current = null;
        }
        deleted = true;
    }
}
