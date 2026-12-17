package com.notas.app.data.repository;

import androidx.lifecycle.LiveData;

import com.notas.app.core.executor.AppExecutors;
import com.notas.app.core.livedata.LiveDataOps;
import com.notas.app.data.local.NoteDao;
import com.notas.app.data.local.NoteEntity;
import com.notas.app.data.mapper.NoteMapper;
import com.notas.app.domain.common.ResultCallback;
import com.notas.app.domain.model.Note;
import com.notas.app.domain.repository.NoteReadRepository;
import com.notas.app.domain.repository.NoteWriteRepository;

import java.util.List;

/** Implementação dos repositórios usando Room. */
public final class NoteRepositoryImpl implements NoteReadRepository, NoteWriteRepository {

    private final NoteDao dao;
    private final AppExecutors executors;

    public NoteRepositoryImpl(NoteDao dao, AppExecutors executors) {
        this.dao = dao;
        this.executors = executors;
    }

    @Override
    public LiveData<List<Note>> observeAll() {
        return LiveDataOps.map(dao.observeAll(), NoteMapper::toDomainList);
    }

    @Override
    public LiveData<List<Note>> search(String query) {
        return LiveDataOps.map(dao.search(escapeLike(query)), NoteMapper::toDomainList);
    }

    @Override
    public void findById(String id, ResultCallback<Note> callback) {
        executors.io().execute(() -> {
            NoteEntity entity = dao.findById(id);
            Note note = entity == null ? null : NoteMapper.toDomain(entity);
            executors.main().execute(() -> callback.onResult(note));
        });
    }

    @Override
    public void save(Note note) {
        NoteEntity entity = NoteMapper.toEntity(note);
        executors.io().execute(() -> dao.upsert(entity));
    }

    @Override
    public void delete(String id) {
        executors.io().execute(() -> dao.deleteById(id));
    }

    /** Escapa os curingas do LIKE para que "%" e "_" sejam buscados literalmente. */
    private static String escapeLike(String query) {
        return query.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
