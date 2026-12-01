/*
 * Projet : FoodCheck
 * Fichier : SplashActivity.java
 * Description : Ecran de demarrage : verification de la session
 * Responsable :
 * - Salma El Angui
 */
package com.example.foodchek.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodchek.R;
import com.example.foodchek.data.FakeUsers;
import com.example.foodchek.data.SessionManager;
import com.example.foodchek.model.User;
import com.example.foodchek.ui.common.ScreenHelper;
import com.example.foodchek.ui.home.HomeActivity;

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
        User user = FakeUsers.findByEmail(SessionManager.getEmail(this));
        Intent intent;
        if (user != null) {
            FakeUsers.setCurrentUser(user);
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
