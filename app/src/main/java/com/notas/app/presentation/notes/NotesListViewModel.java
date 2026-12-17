package com.notas.app.presentation.notes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.notas.app.core.livedata.LiveDataOps;
import com.notas.app.domain.model.Note;
import com.notas.app.domain.usecase.DeleteNoteUseCase;
import com.notas.app.domain.usecase.ObserveNotesUseCase;
import com.notas.app.domain.usecase.RestoreNoteUseCase;

import java.util.List;

/** ViewModel da lista de notas: busca, exclusão e "desfazer". */
public final class NotesListViewModel extends ViewModel {

    private final DeleteNoteUseCase deleteNote;
    private final RestoreNoteUseCase restoreNote;

    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final LiveData<List<Note>> notes;

    public NotesListViewModel(ObserveNotesUseCase observeNotes,
                              DeleteNoteUseCase deleteNote,
                              RestoreNoteUseCase restoreNote) {
        this.deleteNote = deleteNote;
        this.restoreNote = restoreNote;
        this.notes = LiveDataOps.switchMap(query, observeNotes::execute);
    }

    public LiveData<List<Note>> getNotes() {
        return notes;
    }

    public boolean isSearching() {
        String current = query.getValue();
        return current != null && !current.trim().isEmpty();
    }

    public void setQuery(String text) {
        String value = text == null ? "" : text;
        if (!value.equals(query.getValue())) {
            query.setValue(value);
        }
    }

    public void delete(Note note) {
        deleteNote.execute(note.getId());
    }

    public void restore(Note note) {
        restoreNote.execute(note);
    }
}
