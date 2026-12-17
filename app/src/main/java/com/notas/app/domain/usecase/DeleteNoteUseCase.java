package com.notas.app.domain.usecase;

import com.notas.app.domain.repository.NoteWriteRepository;

/** Apaga uma nota. */
public final class DeleteNoteUseCase {

    private final NoteWriteRepository repository;

    public DeleteNoteUseCase(NoteWriteRepository repository) {
        this.repository = repository;
    }

    public void execute(String id) {
        repository.delete(id);
    }
}
