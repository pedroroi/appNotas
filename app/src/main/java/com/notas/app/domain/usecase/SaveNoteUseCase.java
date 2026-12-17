package com.notas.app.domain.usecase;

import com.notas.app.domain.common.Clock;
import com.notas.app.domain.common.IdGenerator;
import com.notas.app.domain.model.Note;
import com.notas.app.domain.repository.NoteWriteRepository;

/**
 * Cria ou atualiza uma nota.
 *
 * <p>O id é gerado aqui, de forma síncrona, e a nota resultante é devolvida imediatamente.
 * Assim, salvamentos seguidos (autosave) sempre atualizam a mesma nota, sem duplicar.</p>
 */
public final class SaveNoteUseCase {

    private final NoteWriteRepository repository;
    private final Clock clock;
    private final IdGenerator idGenerator;

    public SaveNoteUseCase(NoteWriteRepository repository, Clock clock, IdGenerator idGenerator) {
        this.repository = repository;
        this.clock = clock;
        this.idGenerator = idGenerator;
    }

    /**
     * @param existing nota atual, ou {@code null} para criar uma nova
     * @return a nota como foi salva
     */
    public Note execute(Note existing, String content, String plainText) {
        long now = clock.now();
        Note note = existing == null
                ? new Note(idGenerator.newId(), content, plainText, now, now)
                : existing.withContent(content, plainText, now);
        repository.save(note);
        return note;
    }
}
