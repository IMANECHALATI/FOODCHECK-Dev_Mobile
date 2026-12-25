/*
 * Projet : FoodCheck
 * Fichier : BarcodeAnalyzer.java
 * Description : Lit les codes-barres dans les images de la camera avec ML Kit
 * Responsable(s) :
 * - Douha EL HANBALI
 */
package com.example.foodcheck.ui.scanner;

import android.media.Image;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;

import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.List;

public class BarcodeAnalyzer implements ImageAnalysis.Analyzer {

    /** Appele dans le thread principal quand un code valide est lu. */
    public interface OnBarcodeListener {
        void onBarcode(String barcode);
    }

    private static final String TAG = "BarcodeAnalyzer";

    private final BarcodeScanner scanner;
    private final OnBarcodeListener listener;

    public BarcodeAnalyzer(OnBarcodeListener listener) {
        this.listener = listener;
        // Seulement les formats des produits alimentaires : plus rapide, et ignore les QR codes
        scanner = BarcodeScanning.getClient(new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A)
                .build());
    }

    /** Appele par CameraX, dans un thread secondaire, pour chaque image. */
    @Override
    @OptIn(markerClass = ExperimentalGetImage.class)
    public void analyze(@NonNull ImageProxy imageProxy) {
        Image image = imageProxy.getImage();
        if (image == null) {
            imageProxy.close();
            return;
        }
        InputImage input = InputImage.fromMediaImage(image, imageProxy.getImageInfo().getRotationDegrees());
        scanner.process(input)
                .addOnSuccessListener(this::handleResult)
                .addOnFailureListener(e -> Log.w(TAG, "Image non analysee", e))
                // Obligatoire : sans close(), CameraX n'envoie pas l'image suivante
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void handleResult(List<Barcode> barcodes) {
        for (Barcode b : barcodes) {
            String code = b.getRawValue();
            if (isValid(code)) {
                listener.onBarcode(code);
                return;
            }
        }
    }

    /** Code non vide, compose de 8, 12 ou 13 chiffres (EAN-8, UPC-A, EAN-13). */
    static boolean isValid(String code) {
        return code != null && code.matches("\\d{8}|\\d{12,13}");
    }

    /** A appeler quand l'ecran est detruit. */
    public void close() {
        scanner.close();
    }
}
