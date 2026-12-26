/*
 * Projet : FoodCheck
 * Fichier : NotificationHelper.java
 * Description : Notifications Android : canal, permission et alerte allergene
 * Responsable(s) :
 * - Hiba DAHROUJ
 */
package com.example.foodcheck.ui.nutrition;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.foodcheck.R;
import com.example.foodcheck.data.AllergenAnalyzer;
import com.example.foodcheck.data.AllergenPrefs;
import com.example.foodcheck.model.Product;
import com.example.foodcheck.ui.auth.SplashActivity;
import com.example.foodcheck.ui.product.ProductActivity;

import java.util.List;

public final class NotificationHelper {

    private static final String CHANNEL_ALERTS = "allergen_alerts";
    private static final String CHANNEL_REMINDER = "daily_reminder";
    private static final int REMINDER_ID = 1;

    private NotificationHelper() { }

    /** true si la permission doit etre demandee : elle existe depuis Android 13. */
    public static boolean needsPermission(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED;
    }

    /** Envoie une notification si le produit contient un allergene choisi par l'utilisateur. */
    public static void notifyAllergens(Context context, Product product) {
        List<String> matches = AllergenAnalyzer.findMatches(product, AllergenPrefs.getSelected());
        if (matches.isEmpty() || !AllergenPrefs.isNotificationsEnabled()) {
            return;
        }
        // Toucher la notification ouvre l'analyse du produit
        Intent intent = new Intent(context, NutritionActivity.class);
        intent.putExtra(ProductActivity.EXTRA_BARCODE, product.getBarcode());
        String text = context.getString(R.string.nut_notif_text, product.getName(),
                AllergenPrefs.labels(context, matches));

        createChannel(context, CHANNEL_ALERTS, R.string.nut_channel_alerts, NotificationManager.IMPORTANCE_HIGH);
        // Un numero par produit : un nouveau scan du meme produit remplace sa notification
        show(context, CHANNEL_ALERTS, product.getBarcode().hashCode(),
                context.getString(R.string.nut_alert_title), text, intent);
    }

    /** Rappel quotidien, envoye par ReminderReceiver. */
    public static void notifyReminder(Context context) {
        createChannel(context, CHANNEL_REMINDER, R.string.nut_channel_reminder,
                NotificationManager.IMPORTANCE_DEFAULT);
        show(context, CHANNEL_REMINDER, REMINDER_ID, context.getString(R.string.nut_reminder_title),
                context.getString(R.string.nut_reminder_text), new Intent(context, SplashActivity.class));
    }

    /** Obligatoire depuis Android 8 ; sans effet si le canal existe deja. */
    private static void createChannel(Context context, String id, int name, int importance) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.getSystemService(NotificationManager.class).createNotificationChannel(
                    new NotificationChannel(id, context.getString(name), importance));
        }
    }

    @SuppressLint("MissingPermission")   // verifiee par needsPermission()
    private static void show(Context context, String channel, int id, String title, String text, Intent intent) {
        if (needsPermission(context)) {
            return;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationManagerCompat.from(context).notify(id, new NotificationCompat.Builder(context, channel)
                .setSmallIcon(R.drawable.ic_nav_scan)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build());
    }
}
