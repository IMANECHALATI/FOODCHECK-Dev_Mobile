/*
 * Projet : FoodCheck
 * Fichier : SessionManager.java
 * Description : Gestion simple de la session (SharedPreferences)
 * Responsable(s) :
 * - Salma [NOM]
 */
package com.example.foodcheck.data;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionManager {

    private static final String PREFS = "foodcheck_session";
    private static final String KEY_EMAIL = "email";

    private SessionManager() { }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Appele a la connexion quand "Se souvenir de moi" est coche. */
    public static void save(Context context, String email) {
        prefs(context).edit().putString(KEY_EMAIL, email).apply();
    }

    /** Email de l'utilisateur connecte, ou null. */
    public static String getEmail(Context context) {
        return prefs(context).getString(KEY_EMAIL, null);
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY_EMAIL).apply();
    }
}
