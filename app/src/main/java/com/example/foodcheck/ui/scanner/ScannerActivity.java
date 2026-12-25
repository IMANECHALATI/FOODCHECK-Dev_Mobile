/*
 * Projet : FoodCheck
 * Fichier : ScannerActivity.java
 * Description : Scanner : permission, apercu de la camera et lecture du code-barres
 * Responsable(s) :
 * - Douha EL HANBALI
 */
package com.example.foodcheck.ui.scanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Lifecycle;

import com.example.foodcheck.R;
import com.example.foodcheck.ui.common.ScreenHelper;
import com.example.foodcheck.ui.product.ProductActivity;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class ScannerActivity extends AppCompatActivity {

    private static final String TAG = "ScannerActivity";
    private static final String KEY_LAST_BARCODE = "last_barcode";
    /** Sans code lu apres ce delai, on propose de reessayer ou de saisir le code. */
    private static final long SCAN_TIMEOUT_MS = 20_000;

    /** Affiche la demande Android de permission, puis recoit la reponse de l'utilisateur. */
    private final ActivityResultLauncher<String> cameraPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    onCameraAllowed();
                } else {
                    showPermissionDenied();
                }
            });

    /** Thread secondaire : l'analyse des images ne bloque pas l'interface. */
    private final ExecutorService analysisExecutor = Executors.newSingleThreadExecutor();
    private BarcodeAnalyzer analyzer;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean scanning;       // false : les codes lus sont ignores
    private AlertDialog scanDialog;

    private PreviewView previewView;
    private boolean cameraStarted;
    private TextView tvHint;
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

        analyzer = new BarcodeAnalyzer(this::onBarcodeRead);
        previewView = findViewById(R.id.preview_view);
        findViewById(R.id.camera_box).setClipToOutline(true);   // coins arrondis de bg_camera
        tvHint = findViewById(R.id.tv_camera_hint);
        tvStatus = findViewById(R.id.tv_scan_status);
        progress = findViewById(R.id.progress_scan);

        // Rotation de l'ecran : l'activite est recreee, on restaure le dernier code
        if (savedInstanceState != null) {
            lastBarcode = savedInstanceState.getString(KEY_LAST_BARCODE);
        }
        updateStatus();

        findViewById(R.id.camera_box).setOnClickListener(v -> onCameraBoxClicked());
        findViewById(R.id.btn_manual).setOnClickListener(v -> openManualSearch());

        // Demande automatique a la premiere ouverture, pas apres une rotation
        if (savedInstanceState == null && !hasCameraPermission()) {
            cameraPermission.launch(Manifest.permission.CAMERA);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart : l'ecran devient visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume : permission camera = " + hasCameraPermission());
        // La permission a pu changer dans les parametres du telephone
        if (hasCameraPermission()) {
            onCameraAllowed();
        } else {
            tvHint.setText(R.string.scan_hint_allow);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause : CameraX ferme la camera a l'arret de l'ecran");
        stopScanning();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop : l'ecran n'est plus visible");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (scanDialog != null) {
            scanDialog.dismiss();
        }
        analyzer.close();
        analysisExecutor.shutdown();
        Log.d(TAG, "onDestroy (rotation = " + isChangingConfigurations() + ")");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_LAST_BARCODE, lastBarcode);
        Log.d(TAG, "onSaveInstanceState : dernier code = " + lastBarcode);
    }

    // =================== Permission camera ===================

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void onCameraBoxClicked() {
        if (hasCameraPermission()) {
            onCameraAllowed();   // relance la camera si elle etait indisponible
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA);
        }
    }

    private void onCameraAllowed() {
        if (!cameraStarted) {
            startCamera();
        } else if (previewView.getVisibility() == View.VISIBLE) {
            startScanning();
        }
    }

    /** Refus : on propose de reessayer (ou d'ouvrir les parametres) et la saisie manuelle. */
    private void showPermissionDenied() {
        tvHint.setText(R.string.scan_hint_allow);
        // false apres un refus definitif : Android n'affiche plus la demande
        boolean canAskAgain = shouldShowRequestPermissionRationale(Manifest.permission.CAMERA);
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(R.string.scan_denied_title)
                .setNegativeButton(R.string.scan_btn_manual, (d, w) -> openManualSearch());
        if (canAskAgain) {
            builder.setMessage(R.string.scan_denied_msg)
                    .setPositiveButton(R.string.scan_btn_retry,
                            (d, w) -> cameraPermission.launch(Manifest.permission.CAMERA));
        } else {
            builder.setMessage(R.string.scan_denied_settings_msg)
                    .setPositiveButton(R.string.scan_btn_settings, (d, w) -> openAppSettings());
        }
        builder.show();
    }

    private void openAppSettings() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null)));
    }

    // =================== Camera (CameraX) ===================

    /** L'ouverture se fait en arriere-plan ; le resultat arrive dans le thread principal. */
    private void startCamera() {
        cameraStarted = true;
        progress.setVisibility(View.VISIBLE);
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            if (isDestroyed()) {
                return;
            }
            progress.setVisibility(View.GONE);
            try {
                bindCamera(future.get());
                previewView.setVisibility(View.VISIBLE);
                findViewById(R.id.iv_barcode_demo).setVisibility(View.GONE);
                tvHint.setText(R.string.scan_tap_hint);
                startScanning();
            } catch (Exception e) {
                // Pas de camera, ou camera utilisee par une autre application
                Log.e(TAG, "Camera indisponible", e);
                cameraStarted = false;
                tvHint.setText(R.string.scan_camera_error);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /** CameraX suit le cycle de vie de l'activite : elle ouvre et ferme la camera toute seule. */
    private void bindCamera(ProcessCameraProvider provider) {
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        ImageAnalysis analysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)   // ignore les images en retard
                .build();
        analysis.setAnalyzer(analysisExecutor, analyzer);

        provider.unbindAll();
        provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis);
    }

    // =================== Resultat du scan ===================

    private void startScanning() {
        boolean dialogOpen = scanDialog != null && scanDialog.isShowing();
        if (dialogOpen || !getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED)) {
            return;
        }
        scanning = true;
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(this::onScanFailed, SCAN_TIMEOUT_MS);
    }

    private void stopScanning() {
        scanning = false;
        handler.removeCallbacksAndMessages(null);
    }

    /** Le meme code est lu plusieurs fois par seconde : seul le premier est traite. */
    private void onBarcodeRead(String barcode) {
        if (!scanning) {
            return;
        }
        stopScanning();
        lastBarcode = barcode;
        updateStatus();
        scanDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.scan_detected_title)
                .setMessage(getString(R.string.scan_detected_msg, barcode))
                .setPositiveButton(R.string.scan_btn_search, (d, w) -> openProduct(barcode))
                .setNegativeButton(R.string.scan_btn_rescan, (d, w) -> d.cancel())
                .setOnCancelListener(d -> resumeScanning())
                .show();
    }

    private void onScanFailed() {
        stopScanning();
        scanDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.scan_failed_title)
                .setMessage(R.string.scan_failed_msg)
                .setPositiveButton(R.string.scan_btn_manual, (d, w) -> openManualSearch())
                .setNegativeButton(R.string.scan_btn_retry, (d, w) -> d.cancel())
                .setOnCancelListener(d -> resumeScanning())
                .show();
    }

    private void resumeScanning() {
        scanDialog = null;
        startScanning();
    }

    private void updateStatus() {
        if (lastBarcode == null) {
            tvStatus.setText(R.string.scan_instruction_sub);
        } else {
            tvStatus.setText(getString(R.string.scan_last_code, lastBarcode));
        }
    }

    /** Transmet le code-barres (chiffres seulement, cle "barcode") a la fiche produit. */
    private void openProduct(String barcode) {
        Intent intent = new Intent(this, ProductActivity.class);
        intent.putExtra(ProductActivity.EXTRA_BARCODE, barcode);
        startActivity(intent);
    }

    private void openManualSearch() {
        startActivity(new Intent(this, ManualSearchActivity.class));
    }
}
