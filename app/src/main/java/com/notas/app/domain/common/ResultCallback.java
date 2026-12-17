package com.notas.app.domain.common;

/** Callback para operações assíncronas. É sempre chamado na thread principal. */
public interface ResultCallback<T> {
    void onResult(T result);
}
