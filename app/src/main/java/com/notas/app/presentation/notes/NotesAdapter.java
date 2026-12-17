package com.notas.app.presentation.notes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.notas.app.R;
import com.notas.app.databinding.ItemNoteBinding;
import com.notas.app.domain.model.Note;
import com.notas.app.presentation.common.NoteDateFormatter;

/** Adapter da lista de notas, com diff automático para animações suaves. */
public final class NotesAdapter extends ListAdapter<Note, NotesAdapter.NoteViewHolder> {

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
    }

    private static final DiffUtil.ItemCallback<Note> DIFF = new DiffUtil.ItemCallback<Note>() {
        @Override
        public boolean areItemsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
            return oldItem.equals(newItem);
        }
    };

    private final NoteDateFormatter dateFormatter;
    private final OnNoteClickListener listener;

    public NotesAdapter(NoteDateFormatter dateFormatter, OnNoteClickListener listener) {
        super(DIFF);
        this.dateFormatter = dateFormatter;
        this.listener = listener;
    }

    public Note getNoteAt(int position) {
        return getItem(position);
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNoteBinding binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new NoteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    final class NoteViewHolder extends RecyclerView.ViewHolder {

        private final ItemNoteBinding binding;

        NoteViewHolder(ItemNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Note note) {
            Context context = itemView.getContext();
            String title = note.getTitle();
            String preview = note.getPreview();
            binding.title.setText(title.isEmpty() ? context.getString(R.string.note_untitled) : title);
            binding.preview.setText(preview.isEmpty() ? context.getString(R.string.note_no_preview) : preview);
            binding.date.setText(dateFormatter.formatShort(note.getUpdatedAt()));
            itemView.setOnClickListener(v -> listener.onNoteClick(note));
        }
    }
}
