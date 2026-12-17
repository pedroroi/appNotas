package com.notas.app.di;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.function.Supplier;

/** Fábrica genérica de ViewModel: recebe a classe e como criá-la (aberta para extensão). */
public final class ViewModelFactory<VM extends ViewModel> implements ViewModelProvider.Factory {

    private final Class<VM> viewModelClass;
    private final Supplier<VM> creator;

    public ViewModelFactory(Class<VM> viewModelClass, Supplier<VM> creator) {
        this.viewModelClass = viewModelClass;
        this.creator = creator;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(viewModelClass)) {
            return modelClass.cast(creator.get());
        }
        throw new IllegalArgumentException("ViewModel desconhecido: " + modelClass.getName());
    }
}
