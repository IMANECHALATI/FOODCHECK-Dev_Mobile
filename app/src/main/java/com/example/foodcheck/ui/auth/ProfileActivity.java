/*
 * Projet : FoodCheck
 * Fichier : ProfileActivity.java
 * Description : Profil : informations, allergenes a eviter, notifications, deconnexion
 * Responsable :
 * - Salma El Angui
 */
package com.example.foodcheck.ui.auth;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.foodcheck.R;
import com.example.foodcheck.data.AllergenPrefs;
import com.example.foodcheck.data.DbExecutor;
import com.example.foodcheck.data.SessionManager;
import com.example.foodcheck.data.UserRepository;
import com.example.foodcheck.model.User;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.history.HistoryActivity;
import com.example.foodcheck.ui.nutrition.AllergenSettingsActivity;
import com.example.foodcheck.ui.nutrition.NotificationHelper;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class ProfileActivity extends AppCompatActivity {

    /** Demande Android de permission pour les notifications. */
    private final ActivityResultLauncher<String> notificationPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), this::onPermissionResult);

    private User user;
    private UserRepository users;
    private ChipGroup chipGroup;
    private Button btnNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ScreenHelper.setupScreen(this, R.string.title_profile, false);
        ScreenHelper.setupBottomNav(this, R.id.nav_profile);

        user = SessionManager.getCurrentUser();
        if (user == null) {
            return;   // personne n'est connecte : FoodCheckApp ferme deja cet ecran
        }
        users = new UserRepository(this);
        chipGroup = findViewById(R.id.chip_group_allergens);
        btnNotifications = findViewById(R.id.btn_notifications);

        findViewById(R.id.tv_edit_profile).setOnClickListener(v -> showEditDialog());
        btnNotifications.setOnClickListener(v -> toggleNotifications());
        findViewById(R.id.row_saved).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.row_settings).setOnClickListener(v -> startActivity(new Intent(this, AllergenSettingsActivity.class)));
        findViewById(R.id.row_share).setOnClickListener(v -> shareApp());
        findViewById(R.id.row_about).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.auth_row_about_title)
                        .setMessage(R.string.auth_about_msg)
                        .setPositiveButton(R.string.auth_ok, null)
                        .show());
        findViewById(R.id.btn_logout).setOnClickListener(v -> confirmLogout());

        showUser();
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildAllergenChips();      // les preferences ont pu changer dans les parametres
        updateNotificationButton();
    }

    private void showUser() {
        ((TextView) findViewById(R.id.tv_avatar)).setText(user.getInitials());
        ((TextView) findViewById(R.id.tv_full_name)).setText(user.getFullName());
        ((TextView) findViewById(R.id.tv_email)).setText(user.getEmail());
    }

    // ----- Allergenes a eviter (Chips) -----
    private void buildAllergenChips() {
        chipGroup.removeAllViews();
        for (String key : AllergenPrefs.KEYS) {
            Chip chip = new Chip(this);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipBackgroundColor(ContextCompat.getColorStateList(this, R.color.chip_bg));
            chip.setTextColor(ContextCompat.getColorStateList(this, R.color.chip_text));
            chip.setChipStrokeColor(ContextCompat.getColorStateList(this, R.color.chip_stroke));
            chip.setChipStrokeWidth(getResources().getDisplayMetrics().density * 1.5f);
            chip.setChecked(AllergenPrefs.isSelected(key));
            setChipText(chip, key);
            chip.setOnCheckedChangeListener((button, checked) -> {
                AllergenPrefs.setSelected(key, checked);
                setChipText(chip, key);
            });
            chipGroup.addView(chip);
        }
    }

    private void setChipText(Chip chip, String key) {
        String label = AllergenPrefs.label(this, key);
        chip.setText(chip.isChecked() ? getString(R.string.auth_chip_checked, label) : label);
    }

    // ----- Notifications (permission demandee a partir d'Android 13) -----
    private void toggleNotifications() {
        boolean enabled = !AllergenPrefs.isNotificationsEnabled();
        if (enabled && NotificationHelper.needsPermission(this)) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            setNotifications(enabled);
        }
    }

    private void onPermissionResult(boolean granted) {
        if (granted) {
            setNotifications(true);
        } else {
            Toast.makeText(this, R.string.nut_notif_denied, Toast.LENGTH_LONG).show();
        }
    }

    private void setNotifications(boolean enabled) {
        AllergenPrefs.setNotificationsEnabled(enabled);
        updateNotificationButton();
        Toast.makeText(this, enabled ? R.string.auth_notif_on_toast : R.string.auth_notif_off_toast,
                Toast.LENGTH_SHORT).show();
    }

    private void updateNotificationButton() {
        btnNotifications.setText(AllergenPrefs.isNotificationsEnabled()
                ? R.string.auth_btn_notif_off : R.string.auth_btn_notif_on);
    }

    // ----- Modifier le profil (AlertDialog avec un layout personnalise) -----
    private void showEditDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        EditText etLast = form.findViewById(R.id.et_edit_last_name);
        EditText etFirst = form.findViewById(R.id.et_edit_first_name);
        EditText etEmail = form.findViewById(R.id.et_edit_email);
        etLast.setText(user.getLastName());
        etFirst.setText(user.getFirstName());
        etEmail.setText(user.getEmail());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.auth_edit_title)
                .setView(form)
                .setPositiveButton(R.string.auth_save, null)
                .setNegativeButton(R.string.auth_cancel, null)
                .create();

        // On remplace le clic du bouton pour garder la boite ouverte si un champ est invalide
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String last = etLast.getText().toString().trim();
            String first = etFirst.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            if (last.isEmpty()) { etLast.setError(getString(R.string.auth_err_required)); return; }
            if (first.isEmpty()) { etFirst.setError(getString(R.string.auth_err_required)); return; }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError(getString(R.string.auth_err_email)); return; }

            // Copie : l'utilisateur affiche ne change que si la base accepte la modification
            User edited = new User(last, first, email, user.getPasswordHash());
            edited.setId(user.getId());
            DbExecutor.execute(() -> users.update(edited), updated -> {
                if (isDestroyed()) {
                    return;
                }
                if (!updated) {
                    etEmail.setError(getString(R.string.auth_err_email_used));
                    return;
                }
                user = edited;
                SessionManager.setCurrentUser(edited);
                showUser();   // actualisation de l'affichage
                Toast.makeText(this, R.string.auth_profile_saved, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }));
        dialog.show();
    }

    private void shareApp() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.auth_share_text));
        startActivity(Intent.createChooser(send, getString(R.string.auth_row_share)));
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.auth_logout_title)
                .setMessage(R.string.auth_logout_msg)
                .setPositiveButton(R.string.auth_btn_logout, (d, w) -> {
                    SessionManager.close(this);
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.putExtra(LoginActivity.EXTRA_EMAIL, user.getEmail());
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.auth_cancel, null)
                .show();
    }
}
