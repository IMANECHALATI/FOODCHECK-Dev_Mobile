/*
 * Projet : FoodCheck
 * Fichier : DbExecutor.java
 * Description : Execute les acces SQLite dans un thread secondaire, puis rend le resultat a l'interface
 * Responsable(s) :
 * - Youssef OUHAMMOU
 */
package com.example.foodcheck.data;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DbExecutor {

    /** Traitement long : execute dans le thread secondaire, ne doit pas toucher aux vues. */
    public interface Task<T> {
        T run();
    }

    /** Resultat : recu dans le thread principal, peut modifier les vues. */
    public interface Callback<T> {
        void onResult(T result);
    }

    // Un seul thread : les operations sur la base s'executent dans l'ordre des demandes
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private DbExecutor() { }

    public static <T> void execute(Task<T> task, Callback<T> callback) {
        EXECUTOR.execute(() -> {
            T result = task.run();
            MAIN.post(() -> callback.onResult(result));
        });
    }
}
