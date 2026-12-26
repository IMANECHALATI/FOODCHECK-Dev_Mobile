/*
 * Projet : FoodCheck
 * Fichier : AlertsActivity.java
 * Description : Liste des alertes enregistrees : lecture et suppression
 * Responsable(s) :
 * - Hiba DAHROUJ
 */
package com.example.foodcheck.ui.nutrition;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.data.AllergenPrefs;
import com.example.foodcheck.ui.common.ScreenHelper;

import java.util.ArrayList;

public class AlertsActivity extends AppCompatActivity {

    private ArrayAdapter<String> adapter;
    private View btnClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_alerts);
        ScreenHelper.setupScreen(this, R.string.title_alerts, true);

        adapter = new ArrayAdapter<>(this, R.layout.item_alert, R.id.tv_alert_text, new ArrayList<>());
        ListView list = findViewById(R.id.list_alerts);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.tv_alerts_empty));

        // Clic : lire l'alerte en entier ; appui long : la supprimer
        list.setOnItemClickListener((parent, view, position, id) -> new AlertDialog.Builder(this)
                .setTitle(R.string.nut_alert_title)
                .setMessage(adapter.getItem(position))
                .setPositiveButton(R.string.nut_ok, null)
                .show());
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            String alert = adapter.getItem(position);
            confirm(R.string.nut_delete_alert, () -> AllergenPrefs.removeAlert(alert));
            return true;
        });

        btnClear = findViewById(R.id.btn_clear_alerts);
        btnClear.setOnClickListener(v -> confirm(R.string.nut_clear_confirm, AllergenPrefs::clearAlerts));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        adapter.clear();
        adapter.addAll(AllergenPrefs.getAlerts());
        btnClear.setEnabled(!adapter.isEmpty());
    }

    private void confirm(int message, Runnable action) {
        new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton(R.string.nut_delete, (d, w) -> {
                    action.run();
                    refresh();
                })
                .setNegativeButton(R.string.nut_cancel, null)
                .show();
    }
}
