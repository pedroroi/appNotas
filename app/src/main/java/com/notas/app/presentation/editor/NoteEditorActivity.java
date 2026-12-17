package com.notas.app.presentation.editor;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.notas.app.NotesApplication;
import com.notas.app.R;
import com.notas.app.databinding.ActivityNoteEditorBinding;
import com.notas.app.di.AppContainer;
import com.notas.app.presentation.common.InsetsHelper;
import com.notas.app.presentation.common.NoteDateFormatter;
import com.notas.app.presentation.editor.list.ListMarker;
import com.notas.app.presentation.editor.richtext.FormattingState;
import com.notas.app.presentation.editor.richtext.RichContent;
import com.notas.app.presentation.editor.richtext.RichTextEditorController;
import com.notas.app.presentation.editor.richtext.TextSize;
import com.notas.app.presentation.editor.richtext.TextStyle;

/** Tela de edição de uma nota. Salva automaticamente enquanto o usuário digita e ao sair. */
public final class NoteEditorActivity extends AppCompatActivity {

    private static final String EXTRA_NOTE_ID = "com.notas.app.extra.NOTE_ID";
    private static final long AUTOSAVE_DELAY_MS = 800;

    private ActivityNoteEditorBinding binding;
    private NoteEditorViewModel viewModel;
    private RichTextEditorController editor;
    private NoteDateFormatter dateFormatter;
    private boolean contentBound;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable autosave = () -> persist(false);

    public static Intent newIntent(Context context, String noteId) {
        Intent intent = new Intent(context, NoteEditorActivity.class);
        if (noteId != null) {
            intent.putExtra(EXTRA_NOTE_ID, noteId);
        }
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityNoteEditorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.padForSystemBarsAndKeyboard(binding.getRoot());

        AppContainer container = NotesApplication.from(this).getContainer();
        viewModel = new ViewModelProvider(this, container.noteEditorViewModelFactory())
                .get(NoteEditorViewModel.class);
        editor = container.createEditorController(binding.editor);
        dateFormatter = new NoteDateFormatter(getString(R.string.date_yesterday));

        setupToolbar();
        setupFormattingBar();
        editor.setOnFormattingStateChangedListener(this::renderFormattingState);
        editor.setOnContentChangedListener(this::scheduleAutosave);

        viewModel.getUiState().observe(this, this::render);
        viewModel.start(getIntent().getStringExtra(EXTRA_NOTE_ID));
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(autosave);
        persist(isFinishing());
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(autosave);
        super.onDestroy();
    }

    private void render(EditorUiState state) {
        binding.dateLabel.setText(dateFormatter.formatFull(state.getTimestamp()));
        if (contentBound) {
            return;
        }
        contentBound = true;
        editor.setContent(state.getContent());
        if (state.isNew() && state.getContent().isEmpty()) {
            showKeyboard();
        }
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        binding.toolbar.setOnMenuItemClickListener(this::onMenuItemClick);
    }

    private boolean onMenuItemClick(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return false;
    }

    private void setupFormattingBar() {
        binding.buttonSize.setOnClickListener(this::showSizeMenu);
        binding.buttonBold.setOnClickListener(v -> editor.toggleStyle(TextStyle.BOLD));
        binding.buttonItalic.setOnClickListener(v -> editor.toggleStyle(TextStyle.ITALIC));
        binding.buttonNumberedList.setOnClickListener(v -> editor.toggleList(ListMarker.Type.NUMBERED));
        binding.buttonBulletList.setOnClickListener(v -> editor.toggleList(ListMarker.Type.BULLET));
    }

    private void showSizeMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        Menu menu = popup.getMenu();
        TextSize currentSize = editor.getFormattingState().getSize();
        for (TextSize size : TextSize.values()) {
            menu.add(Menu.NONE, size.ordinal(), size.ordinal(), size.getLabelRes())
                    .setChecked(size == currentSize);
        }
        menu.setGroupCheckable(Menu.NONE, true, true);
        popup.setOnMenuItemClickListener(item -> {
            editor.applySize(TextSize.values()[item.getItemId()]);
            return true;
        });
        popup.show();
    }

    private void renderFormattingState(FormattingState state) {
        binding.buttonBold.setChecked(state.isBold());
        binding.buttonItalic.setChecked(state.isItalic());
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_dialog_title)
                .setMessage(R.string.delete_dialog_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteCurrentNote();
                    finish();
                })
                .show();
    }

    private void scheduleAutosave() {
        handler.removeCallbacks(autosave);
        handler.postDelayed(autosave, AUTOSAVE_DELAY_MS);
    }

    private void persist(boolean leaving) {
        if (!contentBound) {
            return;
        }
        RichContent content = editor.exportContent();
        viewModel.onContentChanged(content.getSerialized(), content.getPlainText(), leaving);
    }

    private void showKeyboard() {
        binding.editor.requestFocus();
        WindowCompat.getInsetsController(getWindow(), binding.editor).show(WindowInsetsCompat.Type.ime());
    }
}
