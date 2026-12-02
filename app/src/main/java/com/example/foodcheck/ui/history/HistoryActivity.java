/*
 * Projet : FoodCheck
 * Fichier : HistoryActivity.java
 * Description : Historique : liste, recherche, PopupMenu, suppression et filtre par date
 * Responsable(s) :
 * - Youssef [NOM]
 */
package com.example.foodcheck.ui.history;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.adapter.ProductAdapter;
import com.example.foodcheck.data.FakeData;
import com.example.foodcheck.model.Product;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.product.ProductActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    /** Elements affiches (resultat de la recherche et du filtre). */
    private final List<Product> displayed = new ArrayList<>();
    private ProductAdapter adapter;

    private EditText etSearch;
    private TextView tvCount;
    private TextView tvFilterInfo;
    private Calendar filterDay;   // null = pas de filtre par date

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ScreenHelper.setupScreen(this, R.string.title_history, false);
        ScreenHelper.setupBottomNav(this, R.id.nav_history);

        etSearch = findViewById(R.id.et_search);
        tvCount = findViewById(R.id.tv_history_count);
        tvFilterInfo = findViewById(R.id.tv_filter_info);
        ListView listView = findViewById(R.id.list_history);
        listView.setEmptyView(findViewById(R.id.tv_history_empty));

        adapter = new ProductAdapter(this, displayed, this::confirmDelete);
        listView.setAdapter(adapter);

        // Selection d'un element : ouverture de sa fiche
        listView.setOnItemClickListener((parent, view, position, id) -> openProduct(displayed.get(position)));

        // Appui long : PopupMenu (Voir / Partager / Supprimer)
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            showPopup(view, displayed.get(position));
            return true;
        });

        // Recherche en direct
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });

        tvFilterInfo.setOnClickListener(v -> {
            filterDay = null;
            applyFilter();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilter();   // un produit a pu etre enregistre depuis la fiche produit
    }

    /** Recalcule la liste affichee puis actualise la ListView. */
    private void applyFilter() {
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.FRANCE);
        displayed.clear();
        for (Product p : FakeData.getHistory()) {
            boolean matchText = query.isEmpty()
                    || p.getName().toLowerCase(Locale.FRANCE).contains(query)
                    || p.getBarcode().contains(query);
            if (matchText && matchDay(p.getScanDate())) {
                displayed.add(p);
            }
        }
        adapter.notifyDataSetChanged();

        tvCount.setText(getString(R.string.hist_count, displayed.size(), FakeData.getHistory().size()));
        if (filterDay == null) {
            tvFilterInfo.setVisibility(View.GONE);
        } else {
            String day = new SimpleDateFormat("d MMMM yyyy", Locale.FRANCE).format(filterDay.getTime());
            tvFilterInfo.setText(getString(R.string.hist_filter_info, day));
            tvFilterInfo.setVisibility(View.VISIBLE);
        }
    }

    private boolean matchDay(long millis) {
        if (filterDay == null) {
            return true;
        }
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return c.get(Calendar.YEAR) == filterDay.get(Calendar.YEAR)
                && c.get(Calendar.DAY_OF_YEAR) == filterDay.get(Calendar.DAY_OF_YEAR);
    }

    private void openProduct(Product p) {
        Intent intent = new Intent(this, ProductActivity.class);
        intent.putExtra("barcode", p.getBarcode());
        startActivity(intent);
    }

    private void showPopup(View anchor, Product p) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_history_item, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_hist_view) {
                openProduct(p);
                return true;
            } else if (id == R.id.action_hist_share) {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT, getString(R.string.hist_share_text, p.getName(), p.getBarcode()));
                startActivity(Intent.createChooser(send, getString(R.string.hist_action_share)));
                return true;
            } else if (id == R.id.action_hist_delete) {
                confirmDelete(p);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void confirmDelete(Product p) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.hist_delete_title)
                .setMessage(getString(R.string.hist_delete_msg, p.getName()))
                .setPositiveButton(R.string.hist_confirm, (dialog, which) -> {
                    FakeData.removeFromHistory(p);
                    applyFilter();   // actualisation de l'affichage
                    Toast.makeText(this, R.string.hist_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.hist_cancel, null)
                .show();
    }

    private void pickFilterDate() {
        Calendar now = filterDay != null ? filterDay : Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            filterDay = Calendar.getInstance();
            filterDay.set(year, month, day);
            applyFilter();
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    // ----- Menu d'options -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter_date) {
            pickFilterDate();
            return true;
        } else if (id == R.id.action_show_all) {
            filterDay = null;
            etSearch.setText("");
            applyFilter();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
