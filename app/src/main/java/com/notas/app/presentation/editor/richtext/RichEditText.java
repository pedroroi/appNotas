package com.notas.app.presentation.editor.richtext;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatEditText;

/**
 * EditText que avisa quando o cursor/seleção muda e cola sempre como texto puro
 * (a formatação ativa é aplicada depois pelo {@link TypingStyleWatcher}).
 */
public class RichEditText extends AppCompatEditText {

    public interface OnSelectionChangedListener {
        void onSelectionChanged(int start, int end);
    }

    private OnSelectionChangedListener selectionListener;

    // Notificação adiada: roda depois que todos os TextWatchers terminaram de processar a digitação.
    private final Runnable notifySelection = () -> {
        if (selectionListener != null) {
            selectionListener.onSelectionChanged(getSelectionStart(), getSelectionEnd());
        }
    };

    public RichEditText(Context context) {
        super(context);
    }

    public RichEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public RichEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setOnSelectionChangedListener(OnSelectionChangedListener listener) {
        this.selectionListener = listener;
    }

    @Override
    protected void onSelectionChanged(int selStart, int selEnd) {
        super.onSelectionChanged(selStart, selEnd);
        // Pode ser chamado pelo construtor da superclasse, antes da inicialização dos campos.
        if (notifySelection != null) {
            removeCallbacks(notifySelection);
            post(notifySelection);
        }
    }

    @Override
    public boolean onTextContextMenuItem(int id) {
        int actionId = id == android.R.id.paste ? android.R.id.pasteAsPlainText : id;
        return super.onTextContextMenuItem(actionId);
    }
}
