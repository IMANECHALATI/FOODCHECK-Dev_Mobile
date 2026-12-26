/*
 * Projet : FoodCheck
 * Fichier : NutritionActivity.java
 * Description : Analyse d'un produit : allergenes a eviter, valeurs nutritionnelles, Nutri-Score
 * Responsable(s) :
 * - Hiba DAHROUJ
 */
package com.example.foodcheck.ui.nutrition;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.IdRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.api.ApiService;
import com.example.foodcheck.data.AllergenAnalyzer;
import com.example.foodcheck.data.AllergenPrefs;
import com.example.foodcheck.data.DbExecutor;
import com.example.foodcheck.data.NutritionAnalyzer;
import com.example.foodcheck.data.ProductDAO;
import com.example.foodcheck.model.Product;
import com.example.foodcheck.ui.common.NutriScore;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.product.ProductActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NutritionActivity extends AppCompatActivity {

    private ProductDAO productDAO;
    private String barcode;
    private Product product;              // null tant que le produit n'est pas charge
    private List<String> matches = new ArrayList<>();
    private boolean dialogShown;          // une seule boite de dialogue, meme apres une rotation

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nutrition);
        ScreenHelper.setupScreen(this, R.string.title_nutrition, true);

        productDAO = new ProductDAO(this);
        barcode = getIntent().getStringExtra(ProductActivity.EXTRA_BARCODE);
        dialogShown = savedInstanceState != null;

        findViewById(R.id.btn_alert_me).setOnClickListener(v -> saveAlert());
        findViewById(R.id.btn_edit_allergens).setOnClickListener(v -> open(AllergenSettingsActivity.class));
        loadProduct();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (product != null) {
            showAllergens();   // les preferences ont pu changer
        }
    }

    // =================== Chargement ===================

    /** Comme la fiche produit : SQLite d'abord, puis Open Food Facts. */
    private void loadProduct() {
        findViewById(R.id.layout_loading).setVisibility(View.VISIBLE);
        if (TextUtils.isEmpty(barcode)) {
            showError(R.string.nut_product_missing);
            return;
        }
        DbExecutor.execute(() -> productDAO.findByBarcode(barcode), saved -> {
            if (isDestroyed()) {
                return;
            }
            if (saved != null) {
                showProduct(saved);
            } else {
                searchOnline();
            }
        });
    }

    private void searchOnline() {
        ApiService.findProduct(barcode, new ApiService.ProductCallback() {
            @Override
            public void onSuccess(Product result) {
                if (isDestroyed()) {
                    return;
                }
                if (result == null) {
                    showError(R.string.nut_product_missing);
                } else {
                    showProduct(result);
                }
            }

            @Override
            public void onError(ApiService.Error error) {
                if (isDestroyed()) {
                    return;
                }
                switch (error) {
                    case NO_CONNECTION: showError(R.string.prod_error_connection); break;
                    case TIMEOUT: showError(R.string.prod_error_timeout); break;
                    default: showError(R.string.prod_error_server); break;
                }
            }
        });
    }

    private void showError(@StringRes int message) {
        findViewById(R.id.layout_loading).setVisibility(View.GONE);
        new AlertDialog.Builder(this)
                .setTitle(R.string.nut_error_title)
                .setMessage(message)
                .setPositiveButton(R.string.nut_retry, (d, w) -> loadProduct())
                .setNegativeButton(R.string.nut_close, (d, w) -> finish())
                .setCancelable(false)
                .show();
    }

    // =================== Affichage ===================

    private void showProduct(Product p) {
        product = p;
        findViewById(R.id.layout_loading).setVisibility(View.GONE);
        findViewById(R.id.scroll_nutrition).setVisibility(View.VISIBLE);
        invalidateOptionsMenu();

        ((TextView) findViewById(R.id.tv_nut_product)).setText(
                getString(R.string.nut_product_title, p.getName(), p.getBrand()));
        showAllergens();
        showNutrition();
    }

    /** Compare les allergenes declares du produit aux preferences de l'utilisateur. */
    private void showAllergens() {
        matches = AllergenAnalyzer.findMatches(product, AllergenPrefs.getSelected());
        boolean found = !matches.isEmpty();
        findViewById(R.id.banner_alert).setVisibility(found ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_alert_me).setVisibility(found ? View.VISIBLE : View.GONE);

        TextView tvInfo = findViewById(R.id.tv_allergen_info);
        tvInfo.setVisibility(found ? View.GONE : View.VISIBLE);
        if (found) {
            String names = AllergenPrefs.labels(this, matches);
            ((TextView) findViewById(R.id.tv_banner_text)).setText(getString(R.string.nut_alert_contains, names));
            if (AllergenPrefs.isShowDialog() && !dialogShown) {
                dialogShown = true;
                new AlertDialog.Builder(this)
                        .setTitle(R.string.nut_alert_title)
                        .setMessage(getString(R.string.nut_alert_dialog, product.getName(), names))
                        .setPositiveButton(R.string.nut_ok, null)
                        .show();
            }
        } else if (AllergenAnalyzer.hasNoAllergenData(product)) {
            tvInfo.setText(R.string.nut_no_allergen_data);   // absence d'info, pas absence d'allergene
        } else if (AllergenPrefs.getSelected().isEmpty()) {
            tvInfo.setText(R.string.nut_no_prefs);
        } else {
            tvInfo.setText(R.string.nut_no_match);
        }
    }

    private void showNutrition() {
        setTile(R.id.tile_energy, R.string.nut_icon_energy, R.string.nut_energy,
                NutritionAnalyzer.formatEnergy(this, product.getEnergyKj(), product.getEnergyKcal()));
        setTile(R.id.tile_fat, R.string.nut_icon_fat, R.string.nut_fat, grams(product.getFat()));
        setTile(R.id.tile_saturated, R.string.nut_icon_saturated, R.string.nut_saturated,
                grams(product.getSaturatedFat()));
        setTile(R.id.tile_sugars, R.string.nut_icon_sugars, R.string.nut_sugars, grams(product.getSugars()));
        setTile(R.id.tile_salt, R.string.nut_icon_salt, R.string.nut_salt, grams(product.getSalt()));
        setTile(R.id.tile_proteins, R.string.nut_icon_proteins, R.string.nut_proteins, grams(product.getProteins()));

        // Nutri-Score : affiche seulement s'il est fourni
        String score = product.getNutriScore();
        TextView tvLetter = findViewById(R.id.tv_nut_letter);
        tvLetter.setText(NutriScore.letter(score));
        ScreenHelper.tintBackground(tvLetter, NutriScore.color(score));
        ((TextView) findViewById(R.id.tv_nut_source)).setText(
                score == null ? R.string.nut_score_missing : R.string.nut_score_source);

        // Donnees absentes
        StringBuilder text = new StringBuilder();
        for (String item : NutritionAnalyzer.missingData(this, product)) {
            text.append(text.length() == 0 ? "" : "\n").append(getString(R.string.nut_missing_item, item));
        }
        ((TextView) findViewById(R.id.tv_missing_data)).setText(
                text.length() == 0 ? getString(R.string.nut_all_data) : text);
    }

    private String grams(Double value) {
        return NutritionAnalyzer.format(this, value, "g");
    }

    private void setTile(@IdRes int tileId, @StringRes int icon, @StringRes int label, String value) {
        View tile = findViewById(tileId);
        ((TextView) tile.findViewById(R.id.tv_tile_icon)).setText(icon);
        ((TextView) tile.findViewById(R.id.tv_tile_label)).setText(label);
        ((TextView) tile.findViewById(R.id.tv_tile_value)).setText(value);
    }

    // =================== Actions ===================

    private void saveAlert() {
        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(new Date());
        AllergenPrefs.addAlert(getString(R.string.nut_alert_entry, product.getName(),
                AllergenPrefs.labels(this, matches), date));
        new AlertDialog.Builder(this)
                .setTitle(R.string.nut_alert_saved_title)
                .setMessage(R.string.nut_alert_saved_msg)
                .setPositiveButton(R.string.nut_see_alerts, (d, w) -> open(AlertsActivity.class))
                .setNegativeButton(R.string.nut_ok, null)
                .show();
    }

    private void share() {
        // Intent implicite : Android propose les applications capables de partager du texte
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.nut_share_text, product.getName(),
                NutriScore.letter(product.getNutriScore()),
                NutritionAnalyzer.formatEnergy(this, product.getEnergyKj(), product.getEnergyKcal())));
        startActivity(Intent.createChooser(send, getString(R.string.nut_menu_share)));
    }

    private void open(Class<?> target) {
        startActivity(new Intent(this, target));
    }

    // ----- Menu d'options -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_nutrition, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        menu.findItem(R.id.action_nut_share).setVisible(product != null);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_nut_share) {
            share();
            return true;
        } else if (id == R.id.action_nut_alerts) {
            open(AlertsActivity.class);
            return true;
        } else if (id == R.id.action_nut_settings) {
            open(AllergenSettingsActivity.class);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
