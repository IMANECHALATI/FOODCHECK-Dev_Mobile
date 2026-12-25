/*
 * Projet : FoodCheck
 * Fichier : LoginActivity.java
 * Description : Connexion : validation des champs et ouverture de l'accueil
 * Responsable :
 * - Salma El Angui
 */
package com.example.foodcheck.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.data.DbExecutor;
import com.example.foodcheck.data.SessionManager;
import com.example.foodcheck.data.UserRepository;
import com.example.foodcheck.model.User;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.home.HomeActivity;

public class LoginActivity extends AppCompatActivity {

    /** Email pre-rempli apres une inscription ou une deconnexion. */
    public static final String EXTRA_EMAIL = "email";

    private EditText etEmail;
    private EditText etPassword;
    private CheckBox cbRemember;
    private View btnLogin;
    private UserRepository users;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ScreenHelper.applySystemBarsPadding(findViewById(R.id.root));

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        cbRemember = findViewById(R.id.cb_remember);
        btnLogin = findViewById(R.id.btn_login);
        users = new UserRepository(this);

        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (email != null) {
            etEmail.setText(email);
        }

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tv_go_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.tv_forgot).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.auth_forgot)
                        .setMessage(R.string.auth_forgot_msg)
                        .setPositiveButton(R.string.auth_ok, null)
                        .show());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // Retour depuis l'inscription : l'ecran existe deja, on pre-remplit l'email
        String email = intent.getStringExtra(EXTRA_EMAIL);
        if (email != null) {
            etEmail.setText(email);
            etPassword.setText("");
            etPassword.requestFocus();
        }
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.auth_err_required));
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.auth_err_email));
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.auth_err_required));
            etPassword.requestFocus();
            return;
        }

        // Lecture de la base et hachage : dans un thread secondaire
        btnLogin.setEnabled(false);
        DbExecutor.execute(() -> users.authenticate(email, password), user -> {
            if (isDestroyed()) {
                return;
            }
            btnLogin.setEnabled(true);
            if (user == null) {
                Toast.makeText(this, R.string.auth_err_login, Toast.LENGTH_LONG).show();
            } else {
                openHome(user);
            }
        });
    }

    private void openHome(User user) {
        SessionManager.open(this, user, cbRemember.isChecked());

        // Transmission d'une donnee a l'accueil avec putExtra()
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("username", user.getFirstName());
        startActivity(intent);
        finish();
    }
}
