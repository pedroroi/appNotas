package com.notas.app.presentation.editor.richtext;

import android.text.Editable;
import android.text.TextWatcher;

import com.notas.app.presentation.editor.list.EditableEdits;
import com.notas.app.presentation.editor.list.ListContinuationEngine;
import com.notas.app.presentation.editor.list.ListContinuationWatcher;
import com.notas.app.presentation.editor.list.ListMarker;

/**
 * Orquestra o editor de texto rico: conecta o {@link RichEditText} à formatação,
 * às listas automáticas e à serialização. A Activity só conversa com esta classe.
 */
public final class RichTextEditorController {

    public interface OnFormattingStateChangedListener {
        void onFormattingStateChanged(FormattingState state);
    }

    public interface OnContentChangedListener {
        void onContentChanged();
    }

    private final RichEditText editText;
    private final RichTextFormatter formatter;
    private final RichTextSerializer serializer;
    private final ListContinuationEngine listEngine;

    // A ordem importa: o estilo é aplicado antes de a lista inserir o próximo marcador.
    private final TextWatcher typingStyleWatcher;
    private final TextWatcher listWatcher;
    private final TextWatcher contentWatcher;

    private FormattingState state = FormattingState.DEFAULT;
    private OnFormattingStateChangedListener formattingListener;
    private OnContentChangedListener contentListener;

    public RichTextEditorController(RichEditText editText,
                                    RichTextFormatter formatter,
                                    RichTextSerializer serializer,
                                    ListContinuationEngine listEngine) {
        this.editText = editText;
        this.formatter = formatter;
        this.serializer = serializer;
        this.listEngine = listEngine;
        this.typingStyleWatcher = new TypingStyleWatcher(formatter, () -> state);
        this.listWatcher = new ListContinuationWatcher(listEngine);
        this.contentWatcher = new AfterTextChangedWatcher(this::notifyContentChanged);

        editText.setOnSelectionChangedListener((start, end) ->
                updateState(formatter.stateAt(editText.getText(), start, end)));
        attachWatchers();
    }

    public void setOnFormattingStateChangedListener(OnFormattingStateChangedListener listener) {
        this.formattingListener = listener;
        if (listener != null) {
            listener.onFormattingStateChanged(state);
        }
    }

    public void setOnContentChangedListener(OnContentChangedListener listener) {
        this.contentListener = listener;
    }

    /** Carrega o conteúdo salvo sem disparar formatação automática nem autosave. */
    public void setContent(String serialized) {
        detachWatchers();
        editText.setText(serializer.deserialize(serialized));
        editText.setSelection(editText.length());
        attachWatchers();
        updateState(formatter.stateAt(editText.getText(), editText.length(), editText.length()));
    }

    public RichContent exportContent() {
        Editable text = editText.getText();
        if (text == null) {
            return new RichContent("", "");
        }
        return new RichContent(serializer.serialize(text), text.toString());
    }

    public FormattingState getFormattingState() {
        return state;
    }

    /** Negrito/itálico: na seleção, se houver; senão, vale para o que for digitado a seguir. */
    public void toggleStyle(TextStyle style) {
        Editable text = editText.getText();
        int start = selectionStart();
        int end = selectionEnd();
        if (text == null || start == end) {
            updateState(state.toggle(style));
            return;
        }
        formatter.toggleStyle(text, start, end, style);
        updateState(formatter.stateAt(text, start, end));
        notifyContentChanged();
    }

    /**
     * Tamanho: na seleção, se houver; senão, na linha inteira do cursor
     * (como os estilos de parágrafo do Notes da Apple) e no que for digitado a seguir.
     */
    public void applySize(TextSize size) {
        Editable text = editText.getText();
        if (text == null) {
            return;
        }
        int start = selectionStart();
        int end = selectionEnd();
        if (start == end) {
            start = lineStart(text, start);
            end = lineEnd(text, end);
        }
        formatter.applySize(text, start, end, size);
        updateState(state.withSize(size));
        notifyContentChanged();
    }

    /** Liga/desliga lista numerada ou com marcadores na linha atual. */
    public void toggleList(ListMarker.Type type) {
        Editable text = editText.getText();
        if (text == null) {
            return;
        }
        EditableEdits.apply(text, listEngine.toggleMarker(text, selectionStart(), type));
    }

    private void updateState(FormattingState newState) {
        state = newState;
        if (formattingListener != null) {
            formattingListener.onFormattingStateChanged(newState);
        }
    }

    private void notifyContentChanged() {
        if (contentListener != null) {
            contentListener.onContentChanged();
        }
    }

    private void attachWatchers() {
        editText.addTextChangedListener(typingStyleWatcher);
        editText.addTextChangedListener(listWatcher);
        editText.addTextChangedListener(contentWatcher);
    }

    private void detachWatchers() {
        editText.removeTextChangedListener(typingStyleWatcher);
        editText.removeTextChangedListener(listWatcher);
        editText.removeTextChangedListener(contentWatcher);
    }

    private int selectionStart() {
        return Math.max(0, Math.min(editText.getSelectionStart(), editText.getSelectionEnd()));
    }

    private int selectionEnd() {
        return Math.max(0, Math.max(editText.getSelectionStart(), editText.getSelectionEnd()));
    }

    private static int lineStart(CharSequence text, int index) {
        int i = index;
        while (i > 0 && text.charAt(i - 1) != '\n') {
            i--;
        }
        return i;
    }

    private static int lineEnd(CharSequence text, int index) {
        int i = index;
        while (i < text.length() && text.charAt(i) != '\n') {
            i++;
        }
        return i;
    }

    /** TextWatcher que só se interessa pelo fim da alteração. */
    private static final class AfterTextChangedWatcher implements TextWatcher {

        private final Runnable action;

        AfterTextChangedWatcher(Runnable action) {
            this.action = action;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            action.run();
        }
    }
}
