/*
 * Projet : FoodCheck
 * Fichier : RegisterActivity.java
 * Description : Inscription : validation des champs et creation du compte
 * Responsable :
 * - Salma El Angui
 */
package com.example.foodcheck.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.data.DbExecutor;
import com.example.foodcheck.data.UserRepository;
import com.example.foodcheck.ui.common.ScreenHelper;

public class RegisterActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD = 8;

    private EditText etLastName;
    private EditText etFirstName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirm;
    private View btnRegister;
    private UserRepository users;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ScreenHelper.setupScreen(this, R.string.title_register, true);

        etLastName = findViewById(R.id.et_last_name);
        etFirstName = findViewById(R.id.et_first_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm);

        btnRegister = findViewById(R.id.btn_register);
        users = new UserRepository(this);

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tv_go_login).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String lastName = etLastName.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (lastName.isEmpty()) { showError(etLastName, R.string.auth_err_required); return; }
        if (firstName.isEmpty()) { showError(etFirstName, R.string.auth_err_required); return; }
        if (email.isEmpty()) { showError(etEmail, R.string.auth_err_required); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { showError(etEmail, R.string.auth_err_email); return; }
        if (password.length() < MIN_PASSWORD) { showError(etPassword, R.string.auth_err_password); return; }
        if (!password.equals(confirm)) { showError(etConfirm, R.string.auth_err_confirm); return; }

        // Hachage et ecriture dans la base : dans un thread secondaire
        btnRegister.setEnabled(false);
        DbExecutor.execute(() -> users.register(lastName, firstName, email, password), created -> {
            if (isDestroyed()) {
                return;
            }
            btnRegister.setEnabled(true);
            if (created) {
                openLogin(email);
            } else {
                showError(etEmail, R.string.auth_err_email_used);
            }
        });
    }

    private void openLogin(String email) {
        Toast.makeText(this, R.string.auth_register_ok, Toast.LENGTH_LONG).show();

        // Retour a la connexion avec l'email pre-rempli
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_EMAIL, email);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void showError(EditText field, int message) {
        field.setError(getString(message));
        field.requestFocus();
    }
}
