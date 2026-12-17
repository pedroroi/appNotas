package com.notas.app.domain.repository;

import androidx.lifecycle.LiveData;

import com.notas.app.domain.common.ResultCallback;
import com.notas.app.domain.model.Note;

import java.util.List;

/**
 * Contrato de leitura de notas (Segregação de Interface: leitura separada da escrita).
 *
 * <p>Usa {@link LiveData} como tipo observável — decisão pragmática comum em apps Android
 * em Java, já que LiveData não depende de Activity/Context.</p>
 */
public interface NoteReadRepository {

    /** Todas as notas, da mais recente para a mais antiga. */
    LiveData<List<Note>> observeAll();

    /** Notas cujo texto contém {@code query}. */
    LiveData<List<Note>> search(String query);

    /** Busca uma nota pelo id. Entrega {@code null} se não existir. */
    void findById(String id, ResultCallback<Note> callback);
}
