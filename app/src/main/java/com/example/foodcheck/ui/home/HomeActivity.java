/*
 * Projet : FoodCheck
 * Fichier : HomeActivity.java
 * Description : Accueil : choix de la methode de recherche et dernier produit
 * Responsable(s) :
 * - Youssef OUHAMMOU
 */
package com.example.foodcheck.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


import com.example.foodcheck.R;
import com.example.foodcheck.data.DbExecutor;
import com.example.foodcheck.data.ProductDAO;
import com.example.foodcheck.data.SessionManager;
import com.example.foodcheck.model.Product;
import com.example.foodcheck.model.User;
import com.example.foodcheck.ui.common.NutriScore;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.nutrition.AlertsActivity;
import com.example.foodcheck.ui.nutrition.AllergenSettingsActivity;
import com.example.foodcheck.ui.product.ProductActivity;
import com.example.foodcheck.ui.scanner.ManualSearchActivity;
import com.example.foodcheck.ui.scanner.ScannerActivity;


import java.util.List;

public class HomeActivity extends AppCompatActivity {

    /** Cle de l'Intent envoyee par l'ecran de connexion ou le Splash. */
    public static final String EXTRA_USERNAME = "username";

    private ProductDAO productDAO;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ScreenHelper.setupScreen(this, R.string.title_home, false);
        ScreenHelper.setupBottomNav(this, R.id.nav_scan);

        productDAO = new ProductDAO(this);

        // Donnee recue avec getStringExtra()
        username = getIntent().getStringExtra(EXTRA_USERNAME);
        showWelcome();

        findViewById(R.id.card_scan).setOnClickListener(v -> open(ScannerActivity.class));
        findViewById(R.id.card_manual).setOnClickListener(v -> open(ManualSearchActivity.class));
        findViewById(R.id.btn_alerts).setOnClickListener(v -> open(AlertsActivity.class));

        // Retour depuis l'accueil : confirmation avant de quitter
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new AlertDialog.Builder(HomeActivity.this)
                        .setTitle(R.string.home_quit_title)
                        .setMessage(R.string.home_quit_msg)
                        .setPositiveButton(R.string.home_yes, (d, w) -> finish())
                        .setNegativeButton(R.string.home_no, null)
                        .show();
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // Ecran deja ouvert puis ramene au premier plan (barre de navigation)
        if (intent.getStringExtra(EXTRA_USERNAME) != null) {
            username = intent.getStringExtra(EXTRA_USERNAME);
            showWelcome();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        User user = SessionManager.getCurrentUser();
        if (user != null) {   // le prenom a pu changer dans le profil
            username = user.getFirstName();
            showWelcome();
        }
        loadLastProduct();   // l'historique a pu changer
    }

    private void showWelcome() {
        String name = (username == null || username.isEmpty()) ? getString(R.string.home_guest) : username;
        ((TextView) findViewById(R.id.tv_welcome)).setText(getString(R.string.home_welcome, name));
    }

    /** Lit l'historique dans un thread secondaire, puis affiche le dernier produit. */
    private void loadLastProduct() {
        View progress = findViewById(R.id.progress_last);
        progress.setVisibility(View.VISIBLE);
        DbExecutor.execute(() -> productDAO.getAll(), history -> {
            if (isDestroyed()) {
                return;   // ecran ferme pendant le chargement
            }
            progress.setVisibility(View.GONE);
            showLastProduct(history);
        });
    }

    private void showLastProduct(List<Product> history) {
        View card = findViewById(R.id.card_last);
        View empty = findViewById(R.id.tv_no_history);

        if (history.isEmpty()) {
            card.setVisibility(View.GONE);
            empty.setVisibility(View.VISIBLE);
            return;
        }
        card.setVisibility(View.VISIBLE);
        empty.setVisibility(View.GONE);

        Product last = history.get(0);
        TextView tvLetter = findViewById(R.id.tv_last_letter);
        tvLetter.setText(NutriScore.letter(last.getNutriScore()));
        ScreenHelper.tintBackground(tvLetter, NutriScore.color(last.getNutriScore()));
        ((TextView) findViewById(R.id.tv_last_name)).setText(last.getName());
        ((TextView) findViewById(R.id.tv_last_brand)).setText(last.getBrand());

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProductActivity.class);
            intent.putExtra("barcode", last.getBarcode());
            startActivity(intent);
        });
    }

    private void open(Class<?> target) {
        startActivity(new Intent(this, target));
    }

    // ----- Menu d'options -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_home_alerts) {
            open(AlertsActivity.class);
            return true;
        } else if (id == R.id.action_home_settings) {
            open(AllergenSettingsActivity.class);
            return true;
        } else if (id == R.id.action_home_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.app_name)
                    .setMessage(R.string.home_about_msg)
                    .setPositiveButton(R.string.home_ok, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
