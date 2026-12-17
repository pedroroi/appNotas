package com.notas.app.presentation.notes;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.notas.app.R;

/** Deslizar para a esquerda apaga a nota, mostrando um fundo vermelho com lixeira. */
public final class SwipeToDeleteCallback extends ItemTouchHelper.SimpleCallback {

    public interface OnSwipedListener {
        void onSwiped(int position);
    }

    private final OnSwipedListener listener;
    private final Drawable icon;
    private final Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float cornerRadius;
    private final int iconMargin;

    public SwipeToDeleteCallback(Context context, OnSwipedListener listener) {
        super(0, ItemTouchHelper.LEFT);
        this.listener = listener;
        Drawable drawable = ContextCompat.getDrawable(context, R.drawable.ic_delete);
        this.icon = drawable == null ? null : drawable.mutate();
        if (icon != null) {
            icon.setTint(Color.WHITE);
        }
        background.setColor(ContextCompat.getColor(context, R.color.destructive));
        float density = context.getResources().getDisplayMetrics().density;
        this.cornerRadius = 14 * density;
        this.iconMargin = Math.round(24 * density);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView,
                          @NonNull RecyclerView.ViewHolder viewHolder,
                          @NonNull RecyclerView.ViewHolder target) {
        return false;
    }

    @Override
    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        int position = viewHolder.getBindingAdapterPosition();
        if (position != RecyclerView.NO_POSITION) {
            listener.onSwiped(position);
        }
    }

    @Override
    public void onChildDraw(@NonNull Canvas canvas, @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            float dX, float dY, int actionState, boolean isCurrentlyActive) {
        View item = viewHolder.itemView;
        if (dX < 0) {
            rect.set(item.getRight() + dX, item.getTop(), item.getRight(), item.getBottom());
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, background);
            if (icon != null) {
                int size = icon.getIntrinsicHeight();
                if (rect.width() > size + iconMargin * 2) {
                    int top = item.getTop() + (item.getHeight() - size) / 2;
                    int right = item.getRight() - iconMargin;
                    icon.setBounds(right - size, top, right, top + size);
                    icon.draw(canvas);
                }
            }
        }
        super.onChildDraw(canvas, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
    }
}
