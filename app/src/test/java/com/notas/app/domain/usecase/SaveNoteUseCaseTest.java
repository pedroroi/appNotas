package com.notas.app.domain.usecase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import com.notas.app.domain.model.Note;
import com.notas.app.domain.repository.NoteWriteRepository;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class SaveNoteUseCaseTest {

    private static final class FakeWriteRepository implements NoteWriteRepository {
        final List<Note> saved = new ArrayList<>();

        @Override
        public void save(Note note) {
            saved.add(note);
        }

        @Override
        public void delete(String id) {
        }
    }

    private final FakeWriteRepository repository = new FakeWriteRepository();
    private long now = 1_000L;
    private final SaveNoteUseCase useCase = new SaveNoteUseCase(repository, () -> now, () -> "id-1");

    @Test
    public void newNote_getsIdAndTimestamps() {
        Note note = useCase.execute(null, "{json}", "Compras\nArroz");

        assertEquals("id-1", note.getId());
        assertEquals(1_000L, note.getCreatedAt());
        assertEquals(1_000L, note.getUpdatedAt());
        assertSame(note, repository.saved.get(0));
    }

    @Test
    public void existingNote_keepsIdAndCreationDate() {
        Note first = useCase.execute(null, "a", "a");
        now = 5_000L;

        Note updated = useCase.execute(first, "b", "b");

        assertEquals(first.getId(), updated.getId());
        assertEquals(1_000L, updated.getCreatedAt());
        assertEquals(5_000L, updated.getUpdatedAt());
        assertEquals("b", updated.getPlainText());
    }

    @Test
    public void titleAndPreview_comeFromFirstNonEmptyLines() {
        Note note = useCase.execute(null, "", "\n  Compras \n\nArroz\nFeijão");

        assertEquals("Compras", note.getTitle());
        assertEquals("Arroz", note.getPreview());
    }
}
