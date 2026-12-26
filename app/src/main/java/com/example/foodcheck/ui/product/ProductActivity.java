/*
 * Projet : FoodCheck
 * Fichier : ProductActivity.java
 * Description : Fiche produit : informations, Nutri-Score, ingredients, enregistrement
 * Responsable(s) :
 * - Imane CHALATI
 */
package com.example.foodcheck.ui.product;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.foodcheck.R;
import com.example.foodcheck.api.ApiService;
import com.example.foodcheck.data.DbExecutor;
import com.example.foodcheck.data.ProductDAO;
import com.example.foodcheck.model.Product;
import com.example.foodcheck.ui.common.NutriScore;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.nutrition.NotificationHelper;
import com.example.foodcheck.ui.nutrition.NutritionActivity;
import com.example.foodcheck.ui.scanner.ManualSearchActivity;

public class ProductActivity extends AppCompatActivity {

    /** Cle de l'Intent utilisee par tous les ecrans qui ouvrent un produit. */
    public static final String EXTRA_BARCODE = "barcode";
    private static final String KEY_FAVORITE = "favorite";

    private View layoutLoading;
    private View scrollContent;
    private View layoutNotFound;
    private ProductDAO productDAO;
    private Product product;
    private String barcode;
    private boolean favorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product);
        ScreenHelper.setupScreen(this, R.string.title_product, true);

        productDAO = new ProductDAO(this);
        layoutLoading = findViewById(R.id.layout_loading);
        scrollContent = findViewById(R.id.scroll_content);
        layoutNotFound = findViewById(R.id.layout_not_found);

        if (savedInstanceState != null) {
            favorite = savedInstanceState.getBoolean(KEY_FAVORITE);
        }

        // Donnee recue depuis le scanner, la saisie manuelle, l'accueil ou l'historique
        barcode = getIntent().getStringExtra(EXTRA_BARCODE);

        findViewById(R.id.btn_nutrition).setOnClickListener(v -> openNutrition());
        findViewById(R.id.btn_save_history).setOnClickListener(v -> saveToHistory());
        findViewById(R.id.btn_try_again).setOnClickListener(v -> loadProduct());
        findViewById(R.id.btn_retry).setOnClickListener(v -> {
            startActivity(new Intent(this, ManualSearchActivity.class));
            finish();
        });

        loadProduct();
    }

    /** Cherche d'abord dans l'historique SQLite (marche sans Internet), puis dans Open Food Facts. */
    private void loadProduct() {
        scrollContent.setVisibility(View.INVISIBLE);
        layoutNotFound.setVisibility(View.GONE);
        layoutLoading.setVisibility(View.VISIBLE);   // ProgressBar pendant la recherche
        if (TextUtils.isEmpty(barcode)) {
            showResult(null);
            return;
        }
        DbExecutor.execute(() -> productDAO.findByBarcode(barcode), saved -> {
            if (isDestroyed()) {
                return;   // ecran ferme pendant le chargement
            }
            if (saved != null) {
                showResult(saved);
            } else {
                searchOnline();
            }
        });
    }

    private void searchOnline() {
        ApiService.findProduct(barcode, new ApiService.ProductCallback() {
            @Override
            public void onSuccess(Product result) {
                if (!isDestroyed()) {
                    showResult(result);
                    NotificationHelper.notifyAllergens(ProductActivity.this, result);   // Hiba
                }
            }

            @Override
            public void onError(ApiService.Error error) {
                if (!isDestroyed()) {
                    showError(error);
                }
            }
        });
    }

    private void showError(ApiService.Error error) {
        int message;
        switch (error) {
            case NO_CONNECTION: message = R.string.prod_error_connection; break;
            case TIMEOUT: message = R.string.prod_error_timeout; break;
            default: message = R.string.prod_error_server; break;
        }
        layoutLoading.setVisibility(View.GONE);
        layoutNotFound.setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.tv_not_found)).setText(message);
        findViewById(R.id.btn_try_again).setVisibility(View.VISIBLE);
    }

    private void showResult(Product result) {
        layoutLoading.setVisibility(View.GONE);
        product = result;

        if (product == null) {
            layoutNotFound.setVisibility(View.VISIBLE);
            findViewById(R.id.btn_try_again).setVisibility(View.GONE);   // reessayer ne changerait rien
            TextView tvNotFound = findViewById(R.id.tv_not_found);
            tvNotFound.setText(getString(R.string.prod_not_found, barcode == null ? "-" : barcode));
            invalidateOptionsMenu();
            return;
        }
        scrollContent.setVisibility(View.VISIBLE);
        displayProduct(product);
        invalidateOptionsMenu();
    }

    private void displayProduct(Product p) {
        ((TextView) findViewById(R.id.tv_product_name)).setText(p.getName());
        ((TextView) findViewById(R.id.tv_product_brand)).setText(p.getBrand());
        ((TextView) findViewById(R.id.tv_product_barcode)).setText(getString(R.string.prod_barcode, p.getBarcode()));

        if (!TextUtils.isEmpty(p.getImageUrl())) {
            ApiService.loadImage(p.getImageUrl(), image -> {
                if (!isDestroyed()) {
                    ImageView view = findViewById(R.id.img_product);
                    view.setScaleType(ImageView.ScaleType.FIT_CENTER);   // garde les proportions
                    view.setImageBitmap(image);
                }
            });
        }

        TextView tvCategory = findViewById(R.id.tv_product_category);
        if (TextUtils.isEmpty(p.getCategory())) {
            tvCategory.setVisibility(View.GONE);
        } else {
            tvCategory.setText(p.getCategory());
        }

        // Nutri-Score
        String score = p.getNutriScore();
        TextView tvLetter = findViewById(R.id.tv_nutri_letter);
        tvLetter.setText(NutriScore.letter(score));
        ScreenHelper.tintBackground(tvLetter, NutriScore.color(score));

        TextView tvTitle = findViewById(R.id.tv_nutri_title);
        tvTitle.setText(score == null ? getString(R.string.prod_nutriscore_unknown)
                : getString(R.string.prod_nutriscore, NutriScore.letter(score)));

        TextView tvLabel = findViewById(R.id.tv_nutri_label);
        tvLabel.setText(NutriScore.label(score));
        tvLabel.setTextColor(ContextCompat.getColor(this, NutriScore.color(score)));

        // Ingredients et allergenes declares
        String ingredients = p.getIngredients();
        ((TextView) findViewById(R.id.tv_ingredients)).setText(
                TextUtils.isEmpty(ingredients) ? getString(R.string.prod_no_data) : ingredients);

        String allergens = (p.getAllergens() == null || p.getAllergens().isEmpty())
                ? getString(R.string.prod_allergens_none)
                : TextUtils.join(", ", p.getAllergens());
        ((TextView) findViewById(R.id.tv_allergens)).setText(getString(R.string.prod_allergens_declared, allergens));
    }

    private void openNutrition() {
        Intent intent = new Intent(this, NutritionActivity.class);
        intent.putExtra(EXTRA_BARCODE, barcode);
        startActivity(intent);
    }

    /** Diagramme d'activite : "Produit a enregistrer ? -> Enregistrer dans SQLite". */
    private void saveToHistory() {
        if (product == null) {
            return;
        }
        DbExecutor.execute(() -> productDAO.saveOrUpdate(product), added -> {
            if (!isDestroyed()) {
                Toast.makeText(this, added ? R.string.prod_saved : R.string.prod_already_saved,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void shareProduct() {
        if (product == null) {
            return;
        }
        // Intent implicite : Android propose les applications capables de partager du texte
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.prod_share_text,
                product.getName(), product.getBrand(), NutriScore.letter(product.getNutriScore())));
        startActivity(Intent.createChooser(send, getString(R.string.prod_menu_share)));
    }

    // ----- Menu d'options -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_product, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean loaded = product != null;
        MenuItem fav = menu.findItem(R.id.action_favorite);
        fav.setVisible(loaded);
        fav.setIcon(favorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        menu.findItem(R.id.action_share_product).setVisible(loaded);
        menu.findItem(R.id.action_save_product).setVisible(loaded);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_favorite) {
            favorite = !favorite;
            invalidateOptionsMenu();
            Toast.makeText(this, favorite ? R.string.prod_favorite_on : R.string.prod_favorite_off,
                    Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_share_product) {
            shareProduct();
            return true;
        } else if (id == R.id.action_save_product) {
            saveToHistory();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_FAVORITE, favorite);
    }

}
