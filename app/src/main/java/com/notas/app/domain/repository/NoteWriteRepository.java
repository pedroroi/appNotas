package com.notas.app.domain.repository;

import com.notas.app.domain.model.Note;

/** Contrato de escrita de notas. Implementações executam a operação fora da thread principal. */
public interface NoteWriteRepository {

    /** Cria ou atualiza a nota (upsert pelo id). */
    void save(Note note);

    void delete(String id);
}
