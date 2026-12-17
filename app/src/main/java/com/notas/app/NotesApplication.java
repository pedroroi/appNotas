package com.notas.app;

import android.app.Application;
import android.content.Context;

import com.notas.app.di.AppContainer;

/** Ponto de entrada do app: cria o container de dependências uma única vez. */
public class NotesApplication extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
    }

    public AppContainer getContainer() {
        return container;
    }

    public static NotesApplication from(Context context) {
        return (NotesApplication) context.getApplicationContext();
    }
}
