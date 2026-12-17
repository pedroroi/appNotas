package com.notas.app.domain.usecase;

import com.notas.app.domain.model.Note;
import com.notas.app.domain.repository.NoteWriteRepository;

/** Restaura uma nota apagada exatamente como era (usado pelo "Desfazer"). */
public final class RestoreNoteUseCase {

    private final NoteWriteRepository repository;

    public RestoreNoteUseCase(NoteWriteRepository repository) {
        this.repository = repository;
    }

    public void execute(Note note) {
        repository.save(note);
    }
}
