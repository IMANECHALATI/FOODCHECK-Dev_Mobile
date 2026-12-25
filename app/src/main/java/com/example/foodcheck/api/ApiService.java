/*
 * Projet : FoodCheck
 * Fichier : ApiService.java
 * Description : Requetes HTTP vers Open Food Facts, dans un thread secondaire
 * Responsable(s) :
 * - Imane CHALATI
 */
package com.example.foodcheck.api;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.foodcheck.model.Product;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ApiService {

    /** Resultat, recu dans le thread principal. */
    public interface ProductCallback {
        /** product vaut null si le produit n'existe pas dans Open Food Facts. */
        void onSuccess(Product product);
        void onError(Error error);
    }

    public interface ImageCallback {
        void onImage(Bitmap image);
    }

    public enum Error { NO_CONNECTION, TIMEOUT, SERVER }

    private static final String TAG = "ApiService";
    private static final String BASE_URL = "https://world.openfoodfacts.org/api/v3/product/";
    /** Seulement les champs utiles : la reponse complete est tres longue. */
    private static final String FIELDS = "product_name,product_name_fr,brands,categories_tags_fr,"
            + "image_front_url,ingredients_text,ingredients_text_fr,allergens_tags,nutriscore_grade,nutriments";
    /** Open Food Facts demande : NomApp/Version (e-mail de contact). Remplacer "contact" par l'e-mail choisi. */
    private static final String USER_AGENT = "FoodCheck/1.0 (contact)";
    private static final int TIMEOUT_MS = 10_000;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ApiService() { }

    /** Lance la requete dans un thread secondaire, puis rend le resultat au thread principal. */
    public static void findProduct(String barcode, ProductCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                String json = getJson(barcode);
                Product product = json == null ? null : ProductParser.parse(json, barcode);
                MAIN.post(() -> callback.onSuccess(product));
            } catch (IOException | JSONException e) {
                Log.w(TAG, "Recherche impossible : " + barcode, e);
                Error error = toError(e);
                MAIN.post(() -> callback.onError(error));
            }
        });
    }

    /** Telecharge l'image du produit. En cas d'erreur, rien n'est appele : l'image par defaut reste affichee. */
    public static void loadImage(String url, ImageCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                byte[] data = download(url);
                Bitmap image = data == null ? null : BitmapFactory.decodeByteArray(data, 0, data.length);
                if (image != null) {
                    MAIN.post(() -> callback.onImage(image));
                }
            } catch (IOException e) {
                Log.w(TAG, "Image non chargee", e);
            }
        });
    }

    private static Error toError(Exception e) {
        if (e instanceof SocketTimeoutException) {
            return Error.TIMEOUT;
        } else if (e instanceof UnknownHostException || e instanceof SocketException) {
            return Error.NO_CONNECTION;   // pas de reseau, ou connexion coupee
        }
        return Error.SERVER;   // code HTTP inattendu (429, 500...) ou JSON invalide
    }

    private static String getJson(String barcode) throws IOException {
        byte[] data = download(BASE_URL + Uri.encode(barcode) + "?lc=fr&fields=" + FIELDS);
        return data == null ? null : new String(data, StandardCharsets.UTF_8);
    }

    /** Requete HTTP GET. Bloquante : ne jamais l'appeler dans le thread principal. */
    private static byte[] download(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("User-Agent", USER_AGENT);

            int code = connection.getResponseCode();
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return null;   // produit ou image inconnus
            }
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("Reponse HTTP " + code);
            }
            return readAll(connection.getInputStream());
        } finally {
            connection.disconnect();
        }
    }

    private static byte[] readAll(InputStream stream) throws IOException {
        try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        }
    }
}
