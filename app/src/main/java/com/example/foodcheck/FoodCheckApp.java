/*
 * Projet : FoodCheck
 * Fichier : FoodCheckApp.java
 * Description : Protege les ecrans reserves aux utilisateurs connectes
 * Responsable :
 * - Salma El Angui
 */
package com.example.foodcheck;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.foodcheck.data.AllergenPrefs;
import com.example.foodcheck.data.SessionManager;
import com.example.foodcheck.ui.auth.LoginActivity;
import com.example.foodcheck.ui.auth.RegisterActivity;
import com.example.foodcheck.ui.auth.SplashActivity;

/** Cree par Android avant tous les ecrans : un seul endroit controle la connexion. */
public class FoodCheckApp extends Application implements Application.ActivityLifecycleCallbacks {

    @Override
    public void onCreate() {
        super.onCreate();
        AllergenPrefs.init(this);
        registerActivityLifecycleCallbacks(this);
    }

    /** Appele a l'ouverture de chaque ecran de l'application. */
    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
        if (!isPublic(activity) && SessionManager.getCurrentUser() == null) {
            // Le Splash reconnecte l'utilisateur memorise, ou ouvre la connexion
            Intent intent = new Intent(activity, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
        }
    }

    /** Ecrans de l'application accessibles sans connexion (et ecrans des bibliotheques). */
    private boolean isPublic(Activity activity) {
        return activity instanceof SplashActivity
                || activity instanceof LoginActivity
                || activity instanceof RegisterActivity
                || !activity.getClass().getName().startsWith("com.example.foodcheck.");
    }

    // Methodes obligatoires de l'interface, inutiles ici
    @Override public void onActivityStarted(@NonNull Activity activity) { }
    @Override public void onActivityResumed(@NonNull Activity activity) { }
    @Override public void onActivityPaused(@NonNull Activity activity) { }
    @Override public void onActivityStopped(@NonNull Activity activity) { }
    @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) { }
    @Override public void onActivityDestroyed(@NonNull Activity activity) { }
}
