package com.notas.app.domain.usecase;

import androidx.lifecycle.LiveData;

import com.notas.app.domain.model.Note;
import com.notas.app.domain.repository.NoteReadRepository;

import java.util.List;

/** Observa a lista de notas, opcionalmente filtrada por um termo de busca. */
public final class ObserveNotesUseCase {

    private final NoteReadRepository repository;

    public ObserveNotesUseCase(NoteReadRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<Note>> execute(String query) {
        String trimmed = query == null ? "" : query.trim();
        return trimmed.isEmpty() ? repository.observeAll() : repository.search(trimmed);
    }
}
