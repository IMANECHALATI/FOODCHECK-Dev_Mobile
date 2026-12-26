/*
 * Projet : FoodCheck
 * Fichier : ReminderReceiver.java
 * Description : BroadcastReceiver : rappel quotidien, remis en place apres un redemarrage
 * Responsable(s) :
 * - Hiba DAHROUJ
 */
package com.example.foodcheck.ui.nutrition;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String ACTION_REMIND = "com.example.foodcheck.REMIND";
    private static final String PREFS = "foodcheck_reminder";   // un seul rappel par telephone
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_HOUR = "hour";
    private static final String KEY_MINUTE = "minute";

    /** Appele par Android, meme si l'application est fermee. */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            schedule(context);   // les alarmes sont effacees quand le telephone s'eteint
        } else if (ACTION_REMIND.equals(intent.getAction()) && prefs(context).getBoolean(KEY_ENABLED, false)) {
            NotificationHelper.notifyReminder(context);
        }
    }

    public static int getHour(Context context) {
        return prefs(context).getInt(KEY_HOUR, 9);
    }

    public static int getMinute(Context context) {
        return prefs(context).getInt(KEY_MINUTE, 0);
    }

    public static void setTime(Context context, int hour, int minute) {
        prefs(context).edit().putInt(KEY_HOUR, hour).putInt(KEY_MINUTE, minute).apply();
        schedule(context);
    }

    public static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
        schedule(context);
    }

    /** Programme l'alarme quotidienne, ou l'annule si le rappel est desactive. */
    private static void schedule(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class).setAction(ACTION_REMIND);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        if (!prefs(context).getBoolean(KEY_ENABLED, false)) {
            alarms.cancel(pendingIntent);
            return;
        }
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, getHour(context));
        next.set(Calendar.MINUTE, getMinute(context));
        next.set(Calendar.SECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) {
            next.add(Calendar.DAY_OF_YEAR, 1);   // heure deja passee : demain
        }
        // Inexact : Android peut decaler le rappel pour economiser la batterie
        alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pendingIntent);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
