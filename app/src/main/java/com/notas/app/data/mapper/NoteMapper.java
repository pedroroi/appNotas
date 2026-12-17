package com.notas.app.data.mapper;

import com.notas.app.data.local.NoteEntity;
import com.notas.app.domain.model.Note;

import java.util.ArrayList;
import java.util.List;

/** Converte entre o modelo de banco ({@link NoteEntity}) e o modelo de domínio ({@link Note}). */
public final class NoteMapper {

    private NoteMapper() {
    }

    public static Note toDomain(NoteEntity entity) {
        return new Note(entity.id, entity.content, entity.plainText, entity.createdAt, entity.updatedAt);
    }

    public static List<Note> toDomainList(List<NoteEntity> entities) {
        List<Note> notes = new ArrayList<>(entities.size());
        for (NoteEntity entity : entities) {
            notes.add(toDomain(entity));
        }
        return notes;
    }

    public static NoteEntity toEntity(Note note) {
        NoteEntity entity = new NoteEntity();
        entity.id = note.getId();
        entity.content = note.getContent();
        entity.plainText = note.getPlainText();
        entity.createdAt = note.getCreatedAt();
        entity.updatedAt = note.getUpdatedAt();
        return entity;
    }
}
