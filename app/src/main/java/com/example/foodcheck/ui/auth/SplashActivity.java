/*
 * Projet : FoodCheck
 * Fichier : SplashActivity.java
 * Description : Ecran de demarrage : verification de la session
 * Responsable :
 * - Salma El Angui
 */
package com.example.foodcheck.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.data.DbExecutor;
import com.example.foodcheck.data.SessionManager;
import com.example.foodcheck.data.UserRepository;
import com.example.foodcheck.model.User;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.home.HomeActivity;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);
        ScreenHelper.applySystemBarsPadding(findViewById(R.id.root));

        handler.postDelayed(this::goNext, 1200);
    }

    /** Diagramme d'activite : "Utilisateur connecte ?" Oui -> accueil, Non -> connexion. */
    private void goNext() {
        int savedId = SessionManager.getSavedUserId(this);
        if (savedId == SessionManager.NO_USER) {
            openNext(null);
            return;
        }
        UserRepository users = new UserRepository(this);
        DbExecutor.execute(() -> users.findById(savedId), user -> {
            if (!isDestroyed()) {
                openNext(user);
            }
        });
    }

    private void openNext(User user) {
        Intent intent;
        if (user != null) {
            SessionManager.open(this, user, true);
            intent = new Intent(this, HomeActivity.class);
            intent.putExtra("username", user.getFirstName());
        } else {
            intent = new Intent(this, LoginActivity.class);
        }
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
