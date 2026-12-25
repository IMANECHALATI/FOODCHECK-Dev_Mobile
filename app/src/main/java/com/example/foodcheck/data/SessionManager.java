package com.example.foodcheck.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.foodcheck.model.User;

public final class SessionManager {

    public static final int NO_USER = -1;

    private static final String PREFS = "foodcheck_session";

    private static final String KEY_USER_ID = "user_id";

    private static User currentUser;

    private SessionManager() { }

    // Accès aux préférences de l'application
    private static SharedPreferences prefs(Context context) {

        return context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    // Ouverture de la session
    public static void open(Context context,
                            User user,
                            boolean remember) {

        currentUser = user;

        SharedPreferences.Editor editor =
                prefs(context).edit().clear();

        if (remember) {
            editor.putInt(KEY_USER_ID, user.getId());
        }

        editor.apply();
    }

    // Récupération de l'utilisateur connecté
    public static User getCurrentUser() {
        return currentUser;
    }

    // Actualisation après modification du profil
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    // Récupération de l'identifiant mémorisé
    public static int getSavedUserId(Context context) {

        return prefs(context).getInt(
                KEY_USER_ID,
                NO_USER
        );
    }

    // Déconnexion
    public static void close(Context context) {

        currentUser = null;

        prefs(context).edit().clear().apply();
    }
}