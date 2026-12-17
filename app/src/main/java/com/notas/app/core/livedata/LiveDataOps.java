package com.notas.app.core.livedata;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Observer;

import java.util.function.Function;

/**
 * Operadores {@code map} e {@code switchMap} para LiveData escritos em Java puro,
 * evitando ambiguidades de sobrecarga das versões Kotlin de {@code Transformations}.
 */
public final class LiveDataOps {

    private LiveDataOps() {
    }

    public static <X, Y> LiveData<Y> map(LiveData<X> source, Function<X, Y> mapper) {
        MediatorLiveData<Y> result = new MediatorLiveData<>();
        result.addSource(source, value -> result.setValue(mapper.apply(value)));
        return result;
    }

    public static <X, Y> LiveData<Y> switchMap(LiveData<X> source, Function<X, LiveData<Y>> mapper) {
        MediatorLiveData<Y> result = new MediatorLiveData<>();
        result.addSource(source, new Observer<X>() {
            private LiveData<Y> current;

            @Override
            public void onChanged(X value) {
                LiveData<Y> next = mapper.apply(value);
                if (current == next) {
                    return;
                }
                if (current != null) {
                    result.removeSource(current);
                }
                current = next;
                if (current != null) {
                    result.addSource(current, result::setValue);
                }
            }
        });
        return result;
    }
}
