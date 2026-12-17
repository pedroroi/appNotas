package com.notas.app.presentation.notes;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.notas.app.NotesApplication;
import com.notas.app.R;
import com.notas.app.databinding.ActivityNotesListBinding;
import com.notas.app.domain.model.Note;
import com.notas.app.presentation.common.InsetsHelper;
import com.notas.app.presentation.common.NoteDateFormatter;
import com.notas.app.presentation.editor.NoteEditorActivity;

import java.util.List;

/** Tela inicial: lista de notas com busca, criação e "deslizar para apagar". */
public final class NotesListActivity extends AppCompatActivity {

    private ActivityNotesListBinding binding;
    private NotesListViewModel viewModel;
    private NotesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityNotesListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this,
                NotesApplication.from(this).getContainer().notesListViewModelFactory())
                .get(NotesListViewModel.class);

        setupList();
        setupSearch();
        binding.fabNewNote.setOnClickListener(v -> openEditor(null));
        InsetsHelper.padForSystemBarsBottom(binding.recyclerView);
        InsetsHelper.marginForSystemBars(binding.fabNewNote);

        viewModel.getNotes().observe(this, this::renderNotes);
    }

    private void setupList() {
        adapter = new NotesAdapter(new NoteDateFormatter(getString(R.string.date_yesterday)),
                note -> openEditor(note.getId()));
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
        new ItemTouchHelper(new SwipeToDeleteCallback(this, this::deleteAt))
                .attachToRecyclerView(binding.recyclerView);
    }

    private void setupSearch() {
        binding.toolbar.inflateMenu(R.menu.menu_notes_list);
        MenuItem searchItem = binding.toolbar.getMenu().findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView == null) {
            return;
        }
        searchView.setQueryHint(getString(R.string.search_hint));
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                viewModel.setQuery(newText);
                return true;
            }
        });
    }

    private void renderNotes(List<Note> notes) {
        adapter.submitList(notes);
        boolean empty = notes.isEmpty();
        binding.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.emptyView.setText(viewModel.isSearching() ? R.string.empty_search : R.string.empty_notes);
    }

    private void deleteAt(int position) {
        Note note = adapter.getNoteAt(position);
        viewModel.delete(note);
        Snackbar.make(binding.getRoot(), R.string.note_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.undo, v -> viewModel.restore(note))
                .setAnchorView(binding.fabNewNote)
                .show();
    }

    private void openEditor(String noteId) {
        startActivity(NoteEditorActivity.newIntent(this, noteId));
    }
}
