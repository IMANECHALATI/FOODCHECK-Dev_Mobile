/*
 * Projet : FoodCheck
 * Fichier : ScannerActivity.java
 * Description : Scanner : detection simulee du code-barres et cycle de vie de l'activite
 * Responsable(s) :
 * - Douha EL HANBALI
 */
package com.example.foodcheck.ui.scanner;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodcheck.R;
import com.example.foodcheck.data.FakeData;
import com.example.foodcheck.model.Product;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.product.ProductActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ScannerActivity extends AppCompatActivity {

    private static final String TAG = "ScannerActivity";
    private static final String KEY_LAST_BARCODE = "last_barcode";
    /** Code inconnu : permet de tester le cas "produit introuvable". */
    private static final String UNKNOWN_BARCODE = "3000000000000";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private TextView tvStatus;
    private View progress;
    private String lastBarcode;

    // =================== Cycle de vie ===================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate (savedInstanceState = " + (savedInstanceState != null) + ")");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scanner);
        ScreenHelper.setupScreen(this, R.string.title_scanner, true);
        ScreenHelper.setupBottomNav(this, R.id.nav_scan);

        tvStatus = findViewById(R.id.tv_scan_status);
        progress = findViewById(R.id.progress_scan);

        // Rotation de l'ecran : l'activite est recreee, on restaure le dernier code
        if (savedInstanceState != null) {
            lastBarcode = savedInstanceState.getString(KEY_LAST_BARCODE);
        }
        updateStatus();

        findViewById(R.id.camera_box).setOnClickListener(v -> simulateScan());
        findViewById(R.id.btn_manual).setOnClickListener(v -> openManualSearch());
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart : l'ecran devient visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume : demarrage de la camera (TP suivant)");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause : arret de la camera (TP suivant)");
        handler.removeCallbacksAndMessages(null);
        progress.setVisibility(View.GONE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop : l'ecran n'est plus visible");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy (rotation = " + isChangingConfigurations() + ")");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_LAST_BARCODE, lastBarcode);
        Log.d(TAG, "onSaveInstanceState : dernier code = " + lastBarcode);
    }

    // =================== Scan simule ===================

    private void simulateScan() {
        progress.setVisibility(View.VISIBLE);
        tvStatus.setText(R.string.scan_searching);
        handler.postDelayed(() -> {
            progress.setVisibility(View.GONE);
            // 1 fois sur 5 : code illisible (cas "Code-barres detecte ? Non")
            if (random.nextInt(5) == 0) {
                onScanFailed();
            } else {
                onBarcodeDetected(pickDemoBarcode());
            }
        }, 900);
    }

    private String pickDemoBarcode() {
        List<String> codes = new ArrayList<>();
        for (Product p : FakeData.getProducts()) {
            codes.add(p.getBarcode());
        }
        codes.add(UNKNOWN_BARCODE);
        return codes.get(random.nextInt(codes.size()));
    }

    private void onBarcodeDetected(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            onScanFailed();
            return;
        }
        lastBarcode = barcode;
        updateStatus();
        new AlertDialog.Builder(this)
                .setTitle(R.string.scan_detected_title)
                .setMessage(getString(R.string.scan_detected_msg, barcode))
                .setPositiveButton(R.string.scan_btn_search, (d, w) -> openProduct(barcode))
                .setNegativeButton(R.string.scan_btn_rescan, null)
                .show();
    }

    private void onScanFailed() {
        updateStatus();
        new AlertDialog.Builder(this)
                .setTitle(R.string.scan_failed_title)
                .setMessage(R.string.scan_failed_msg)
                .setPositiveButton(R.string.scan_btn_manual, (d, w) -> openManualSearch())
                .setNegativeButton(R.string.scan_btn_retry, (d, w) -> simulateScan())
                .show();
    }

    private void updateStatus() {
        if (lastBarcode == null) {
            tvStatus.setText(R.string.scan_instruction_sub);
        } else {
            tvStatus.setText(getString(R.string.scan_last_code, lastBarcode));
        }
    }

    private void openProduct(String barcode) {
        Intent intent = new Intent(this, ProductActivity.class);
        intent.putExtra("barcode", barcode);
        startActivity(intent);
    }

    private void openManualSearch() {
        startActivity(new Intent(this, ManualSearchActivity.class));
    }
}
