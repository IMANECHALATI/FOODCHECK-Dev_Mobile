/*
 * Projet : FoodCheck
 * Fichier : AllergenPrefs.java
 * Description : Preferences d'allergenes et alertes de l'utilisateur connecte (SharedPreferences)
 * Responsable(s) :
 * - Hiba DAHROUJ
 */
package com.example.foodcheck.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.foodcheck.R;
import com.example.foodcheck.model.User;
import com.example.foodcheck.ui.nutrition.ReminderReceiver;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class AllergenPrefs {

    /** Cles des allergenes : identiques aux valeurs de Product.getAllergens(). */
    public static final String[] KEYS = {
            "lait", "arachides", "gluten", "oeufs", "poisson", "soja", "fruits à coque", "sésame"
    };

    private static final String KEY_SELECTED = "selected";
    private static final String KEY_ALERTS = "alerts";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_SHOW_DIALOG = "show_dialog";

    private static Context app;

    private AllergenPrefs() { }

    /** Appele une seule fois, au demarrage de l'application (FoodCheckApp). */
    public static void init(Context context) {
        app = context.getApplicationContext();
    }

    /** Un fichier par utilisateur : chacun garde ses propres allergenes. */
    private static SharedPreferences prefs() {
        User user = SessionManager.getCurrentUser();
        int id = user == null ? SessionManager.NO_USER : user.getId();
        return app.getSharedPreferences("foodcheck_allergens_" + id, Context.MODE_PRIVATE);
    }

    // ----- Allergenes a eviter -----
    public static boolean isSelected(String key) {
        return getSelected().contains(key);
    }

    public static void setSelected(String key, boolean selected) {
        Set<String> copy = new HashSet<>(getSelected());   // ne jamais modifier l'ensemble lu
        if (selected) {
            copy.add(key);
        } else {
            copy.remove(key);
        }
        prefs().edit().putStringSet(KEY_SELECTED, copy).apply();
    }

    public static Set<String> getSelected() {
        return Collections.unmodifiableSet(prefs().getStringSet(KEY_SELECTED, Collections.emptySet()));
    }

    /** Libelle affiche ("Œufs") a partir de la cle ("oeufs"). */
    public static String label(Context context, String key) {
        String[] labels = context.getResources().getStringArray(R.array.nut_allergen_labels);
        for (int i = 0; i < KEYS.length && i < labels.length; i++) {
            if (KEYS[i].equals(key)) {
                return labels[i];
            }
        }
        return key;
    }

    /** "Lait, Soja". */
    public static String labels(Context context, List<String> keys) {
        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            sb.append(sb.length() == 0 ? "" : ", ").append(label(context, key));
        }
        return sb.toString();
    }

    // ----- Alertes (la plus recente en premier) -----
    public static List<String> getAlerts() {
        List<String> alerts = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs().getString(KEY_ALERTS, "[]"));
            for (int i = 0; i < array.length(); i++) {
                alerts.add(array.getString(i));
            }
        } catch (JSONException e) {
            alerts.clear();   // donnees illisibles : liste vide
        }
        return alerts;
    }

    /** Ajoute l'alerte en tete ; si elle existe deja, elle est seulement remontee. */
    public static void addAlert(String alert) {
        List<String> alerts = getAlerts();
        alerts.remove(alert);
        alerts.add(0, alert);
        saveAlerts(alerts);
    }

    public static void removeAlert(String alert) {
        List<String> alerts = getAlerts();
        alerts.remove(alert);
        saveAlerts(alerts);
    }

    public static void clearAlerts() {
        prefs().edit().remove(KEY_ALERTS).apply();
    }

    private static void saveAlerts(List<String> alerts) {
        prefs().edit().putString(KEY_ALERTS, new JSONArray(alerts).toString()).apply();
    }

    // ----- Reglages -----
    public static boolean isNotificationsEnabled() {
        return prefs().getBoolean(KEY_NOTIFICATIONS, false);
    }

    public static void setNotificationsEnabled(boolean enabled) {
        prefs().edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
        ReminderReceiver.setEnabled(app, enabled);   // le rappel suit ce reglage
    }

    /** true : boite de dialogue + bandeau ; false : bandeau seulement. */
    public static boolean isShowDialog() {
        return prefs().getBoolean(KEY_SHOW_DIALOG, true);
    }

    public static void setShowDialog(boolean value) {
        prefs().edit().putBoolean(KEY_SHOW_DIALOG, value).apply();
    }
}
