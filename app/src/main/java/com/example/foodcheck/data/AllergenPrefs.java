package com.example.foodcheck.data;

import android.content.Context;

import com.example.foodcheck.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class AllergenPrefs {

    /** Cles des allergenes : identiques aux valeurs de Product.getAllergens(). */
    public static final String[] KEYS = {
            "lait", "arachides", "gluten", "oeufs", "poisson", "soja", "fruits à coque", "sésame"
    };

    private static final Set<String> SELECTED = new HashSet<>(Arrays.asList("lait", "arachides", "soja"));
    private static final List<String> ALERTS = new ArrayList<>();

    private static boolean notificationsEnabled = false;
    private static boolean showDialog = true;          // true : boite de dialogue + bandeau
    private static int reminderHour = 9;
    private static int reminderMinute = 0;

    static {
        ALERTS.add("Prince goût chocolat — lait, soja (exemple)");
    }

    private AllergenPrefs() { }

    // ----- Allergenes a eviter -----
    public static boolean isSelected(String key) {
        return SELECTED.contains(key);
    }

    public static void setSelected(String key, boolean selected) {
        if (selected) {
            SELECTED.add(key);
        } else {
            SELECTED.remove(key);
        }
    }

    public static Set<String> getSelected() {
        return Collections.unmodifiableSet(SELECTED);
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

    // ----- Alertes -----
    public static List<String> getAlerts() {
        return ALERTS;
    }

    public static void addAlert(String alert) {
        ALERTS.add(0, alert);
    }

    // ----- Reglages -----
    public static boolean isNotificationsEnabled() { return notificationsEnabled; }
    public static void setNotificationsEnabled(boolean enabled) { notificationsEnabled = enabled; }
    public static boolean isShowDialog() { return showDialog; }
    public static void setShowDialog(boolean value) { showDialog = value; }
    public static int getReminderHour() { return reminderHour; }
    public static int getReminderMinute() { return reminderMinute; }

    public static void setReminder(int hour, int minute) {
        reminderHour = hour;
        reminderMinute = minute;
    }
}
