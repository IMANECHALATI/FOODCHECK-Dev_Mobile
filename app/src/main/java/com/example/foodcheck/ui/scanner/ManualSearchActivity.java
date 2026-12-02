/*
 * Projet : FoodCheck
 * Fichier : ManualSearchActivity.java
 * Description : Saisie manuelle du code-barres avec choix du format (Spinner)
 * Responsable(s) :
 * - Douha EL HANBALI
 */
package com.example.foodcheck.ui.scanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.product.ProductActivity;

public class ManualSearchActivity extends AppCompatActivity {

    /** Nombre de chiffres attendu pour EAN-13, EAN-8 et UPC-A (meme ordre que le Spinner). */
    private static final int[] LENGTHS = {13, 8, 12};

    private EditText etBarcode;
    private TextView tvLengthHint;
    private int expectedLength = LENGTHS[0];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manual_search);
        ScreenHelper.setupScreen(this, R.string.title_manual_search, true);

        etBarcode = findViewById(R.id.et_barcode);
        tvLengthHint = findViewById(R.id.tv_length_hint);

        // Spinner alimente par un ArrayAdapter (donnees : string-array)
        Spinner spType = findViewById(R.id.sp_barcode_type);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.scan_barcode_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);
        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                expectedLength = LENGTHS[position];
                tvLengthHint.setText(getString(R.string.scan_length_hint, expectedLength));
                etBarcode.setError(null);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Exemples cliquables : remplissent le champ
        findViewById(R.id.tv_example_1).setOnClickListener(v -> fillExample(spType, "3038350013205"));
        findViewById(R.id.tv_example_2).setOnClickListener(v -> fillExample(spType, "3245412047112"));
        findViewById(R.id.tv_example_3).setOnClickListener(v -> fillExample(spType, "7622210449283"));

        findViewById(R.id.btn_search).setOnClickListener(v -> search());
        findViewById(R.id.btn_back_scanner).setOnClickListener(v -> finish());
    }

    private void fillExample(Spinner spType, String code) {
        spType.setSelection(0);   // les exemples sont des EAN-13
        etBarcode.setText(code);
        etBarcode.setSelection(code.length());
    }

    private void search() {
        String code = etBarcode.getText().toString().trim();

        if (code.isEmpty()) {
            etBarcode.setError(getString(R.string.scan_err_empty));
            return;
        }
        if (!code.matches("\\d+")) {
            etBarcode.setError(getString(R.string.scan_err_digits));
            return;
        }
        if (code.length() != expectedLength) {
            etBarcode.setError(getString(R.string.scan_err_length, expectedLength));
            return;
        }

        // Transmission du code-barres a la fiche produit
        Intent intent = new Intent(this, ProductActivity.class);
        intent.putExtra("barcode", code);
        startActivity(intent);
    }
}
