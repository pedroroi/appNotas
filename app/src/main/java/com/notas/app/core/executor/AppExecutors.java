package com.notas.app.core.executor;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Executores do app. O executor de I/O tem uma única thread, garantindo que as
 * escritas no banco aconteçam na ordem em que foram pedidas.
 */
public final class AppExecutors {

    private final Executor io;
    private final Executor main;

    public AppExecutors(Executor io, Executor main) {
        this.io = io;
        this.main = main;
    }

    public static AppExecutors create() {
        Handler mainHandler = new Handler(Looper.getMainLooper());
        return new AppExecutors(Executors.newSingleThreadExecutor(), mainHandler::post);
    }

    public Executor io() {
        return io;
    }

    public Executor main() {
        return main;
    }
}
