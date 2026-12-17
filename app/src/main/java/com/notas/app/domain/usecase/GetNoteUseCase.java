package com.notas.app.domain.usecase;

import com.notas.app.domain.common.ResultCallback;
import com.notas.app.domain.model.Note;
import com.notas.app.domain.repository.NoteReadRepository;

/** Carrega uma nota específica. */
public final class GetNoteUseCase {

    private final NoteReadRepository repository;

    public GetNoteUseCase(NoteReadRepository repository) {
        this.repository = repository;
    }

    public void execute(String id, ResultCallback<Note> callback) {
        repository.findById(id, callback);
    }
}
