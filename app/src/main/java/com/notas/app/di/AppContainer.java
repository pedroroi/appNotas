package com.notas.app.di;

import android.content.Context;

import androidx.lifecycle.ViewModelProvider;

import com.notas.app.core.executor.AppExecutors;
import com.notas.app.data.local.NotesDatabase;
import com.notas.app.data.repository.NoteRepositoryImpl;
import com.notas.app.data.system.SystemTimeClock;
import com.notas.app.data.system.UuidIdGenerator;
import com.notas.app.domain.common.Clock;
import com.notas.app.domain.usecase.DeleteNoteUseCase;
import com.notas.app.domain.usecase.GetNoteUseCase;
import com.notas.app.domain.usecase.ObserveNotesUseCase;
import com.notas.app.domain.usecase.RestoreNoteUseCase;
import com.notas.app.domain.usecase.SaveNoteUseCase;
import com.notas.app.presentation.editor.NoteEditorViewModel;
import com.notas.app.presentation.editor.list.ListContinuationEngine;
import com.notas.app.presentation.editor.richtext.JsonRichTextSerializer;
import com.notas.app.presentation.editor.richtext.RichEditText;
import com.notas.app.presentation.editor.richtext.RichTextEditorController;
import com.notas.app.presentation.editor.richtext.RichTextFormatter;
import com.notas.app.presentation.editor.richtext.RichTextSerializer;
import com.notas.app.presentation.editor.richtext.SpanRichTextFormatter;
import com.notas.app.presentation.notes.NotesListViewModel;

/**
 * Raiz de composição (injeção de dependência manual). É o ÚNICO lugar que conhece as
 * implementações concretas; o resto do app depende apenas de abstrações.
 */
public final class AppContainer {

    private final Clock clock = new SystemTimeClock();

    private final ObserveNotesUseCase observeNotes;
    private final GetNoteUseCase getNote;
    private final SaveNoteUseCase saveNote;
    private final DeleteNoteUseCase deleteNote;
    private final RestoreNoteUseCase restoreNote;

    private final RichTextFormatter formatter = new SpanRichTextFormatter();
    private final RichTextSerializer serializer = new JsonRichTextSerializer();
    private final ListContinuationEngine listEngine = new ListContinuationEngine();

    public AppContainer(Context context) {
        NotesDatabase database = NotesDatabase.create(context);
        NoteRepositoryImpl repository = new NoteRepositoryImpl(database.noteDao(), AppExecutors.create());

        observeNotes = new ObserveNotesUseCase(repository);
        getNote = new GetNoteUseCase(repository);
        saveNote = new SaveNoteUseCase(repository, clock, new UuidIdGenerator());
        deleteNote = new DeleteNoteUseCase(repository);
        restoreNote = new RestoreNoteUseCase(repository);
    }

    public ViewModelProvider.Factory notesListViewModelFactory() {
        return new ViewModelFactory<>(NotesListViewModel.class,
                () -> new NotesListViewModel(observeNotes, deleteNote, restoreNote));
    }

    public ViewModelProvider.Factory noteEditorViewModelFactory() {
        return new ViewModelFactory<>(NoteEditorViewModel.class,
                () -> new NoteEditorViewModel(getNote, saveNote, deleteNote, clock));
    }

    public RichTextEditorController createEditorController(RichEditText editText) {
        return new RichTextEditorController(editText, formatter, serializer, listEngine);
    }
}
