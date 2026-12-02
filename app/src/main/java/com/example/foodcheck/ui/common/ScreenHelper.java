/*
 * Projet : FoodCheck
 * Fichier : ScreenHelper.java
 * Description : Mise en place commune des ecrans : marges systeme, Toolbar et barre de navigation
 * Responsable(s) :
 * - Imane CHALATI
 */
package com.example.foodcheck.ui.common;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import androidx.annotation.ColorRes;
import androidx.annotation.IdRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.foodcheck.R;
import com.example.foodcheck.ui.auth.ProfileActivity;
import com.example.foodcheck.ui.history.HistoryActivity;
import com.example.foodcheck.ui.home.HomeActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class ScreenHelper {

    private ScreenHelper() { }

    /** Evite que le contenu passe sous la barre d'etat et la barre de navigation Android. */
    public static void applySystemBarsPadding(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /**
     * A appeler apres setContentView() : la vue racine doit avoir l'id "root"
     * et le layout doit inclure @layout/toolbar_main.
     */
    public static void setupScreen(AppCompatActivity activity, @StringRes int title, boolean showBack) {
        applySystemBarsPadding(activity.findViewById(R.id.root));

        Toolbar toolbar = activity.findViewById(R.id.toolbar);
        activity.setSupportActionBar(toolbar);
        ActionBar actionBar = activity.getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(title);
            actionBar.setDisplayHomeAsUpEnabled(showBack);
        }
        if (showBack) {
            // Bouton "<" de la Toolbar = bouton retour Android
            toolbar.setNavigationOnClickListener(v -> activity.getOnBackPressedDispatcher().onBackPressed());
        }
    }

    /** Barre du bas : Scan (accueil) / Historique / Profil. */
    public static void setupBottomNav(AppCompatActivity activity, @IdRes int selectedItemId) {
        BottomNavigationView nav = activity.findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(selectedItemId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItemId) {
                return true;
            }
            Class<?> target;
            if (id == R.id.nav_history) {
                target = HistoryActivity.class;
            } else if (id == R.id.nav_profile) {
                target = ProfileActivity.class;
            } else {
                target = HomeActivity.class;
            }
            Intent intent = new Intent(activity, target);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            return false;   // l'onglet de cet ecran reste selectionne
        });
    }

    /** Change la couleur d'une forme (bg_circle, bg_tile...) utilisee comme fond. */
    public static void tintBackground(View view, @ColorRes int color) {
        GradientDrawable bg = (GradientDrawable) view.getBackground().mutate();
        bg.setColor(ContextCompat.getColor(view.getContext(), color));
    }
}
