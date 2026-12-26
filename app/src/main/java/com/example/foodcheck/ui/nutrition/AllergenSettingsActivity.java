/*
 * Projet : FoodCheck
 * Fichier : AllergenSettingsActivity.java
 * Description : Preferences : allergenes a eviter, affichage des alertes, notifications
 * Responsable(s) :
 * - Hiba DAHROUJ
 */
package com.example.foodcheck.ui.nutrition;

import android.Manifest;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.data.AllergenPrefs;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class AllergenSettingsActivity extends AppCompatActivity {

    /** Demande Android de permission pour les notifications. */
    private final ActivityResultLauncher<String> notificationPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), this::onPermissionResult);

    /** Une CheckBox par allergene : cle -> case. */
    private final Map<String, CheckBox> boxes = new LinkedHashMap<>();
    private RadioGroup rgMode;
    private SwitchMaterial swNotifications;
    private int hour;      // heure du rappel quotidien
    private int minute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_allergen_settings);
        ScreenHelper.setupScreen(this, R.string.title_allergen_settings, true);

        LinearLayout container = findViewById(R.id.container_allergens);
        for (String key : AllergenPrefs.KEYS) {
            CheckBox box = new CheckBox(this);
            box.setText(AllergenPrefs.label(this, key));
            box.setChecked(AllergenPrefs.isSelected(key));
            box.setId(View.generateViewId());
            container.addView(box);
            boxes.put(key, box);
        }

        rgMode = findViewById(R.id.rg_alert_mode);
        rgMode.check(AllergenPrefs.isShowDialog() ? R.id.rb_mode_dialog : R.id.rb_mode_banner);

        swNotifications = findViewById(R.id.sw_notifications);
        swNotifications.setChecked(AllergenPrefs.isNotificationsEnabled());
        swNotifications.setOnCheckedChangeListener((button, checked) -> {
            if (checked && NotificationHelper.needsPermission(this)) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        });

        hour = ReminderReceiver.getHour(this);
        minute = ReminderReceiver.getMinute(this);
        showReminderTime();
        findViewById(R.id.btn_pick_time).setOnClickListener(v -> pickTime());

        findViewById(R.id.btn_save_prefs).setOnClickListener(v -> save());
    }

    private void pickTime() {
        new TimePickerDialog(this, (view, h, m) -> {
            hour = h;
            minute = m;
            showReminderTime();
        }, hour, minute, true).show();
    }

    private void showReminderTime() {
        String time = String.format(Locale.FRANCE, "%02d:%02d", hour, minute);
        ((TextView) findViewById(R.id.tv_reminder_time)).setText(getString(R.string.nut_reminder_time, time));
    }

    private void onPermissionResult(boolean granted) {
        if (!granted) {
            swNotifications.setChecked(false);
            Toast.makeText(this, R.string.nut_notif_denied, Toast.LENGTH_LONG).show();
        }
    }

    private void save() {
        for (Map.Entry<String, CheckBox> entry : boxes.entrySet()) {
            AllergenPrefs.setSelected(entry.getKey(), entry.getValue().isChecked());
        }
        AllergenPrefs.setShowDialog(rgMode.getCheckedRadioButtonId() == R.id.rb_mode_dialog);
        AllergenPrefs.setNotificationsEnabled(swNotifications.isChecked());
        ReminderReceiver.setTime(this, hour, minute);

        Toast.makeText(this, getString(R.string.nut_prefs_saved, AllergenPrefs.getSelected().size()),
                Toast.LENGTH_SHORT).show();
        finish();
    }
}
