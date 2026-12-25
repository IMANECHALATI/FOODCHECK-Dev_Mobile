/*
 * Projet : FoodCheck
 * Fichier : ProductDAO.java
 * Description : Operations CRUD sur la table products (historique des produits analyses)
 * Responsable(s) :
 * - Youssef OUHAMMOU
 */
package com.example.foodcheck.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.text.TextUtils;

import com.example.foodcheck.model.Product;

import java.util.ArrayList;
import java.util.List;

import static com.example.foodcheck.data.DatabaseHelper.*;

public class ProductDAO {

    private static final String WHERE_BARCODE = COL_BARCODE + " = ?";

    private final DatabaseHelper helper;

    public ProductDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    // =================== CREATE ===================

    /**
     * Enregistre un produit apres son analyse, sans doublon de code-barres.
     * Meme contrat que FakeData.addToHistory() :
     * @return true si le produit a ete ajoute, false s'il existait deja (ses donnees et sa date sont mises a jour).
     */
    public boolean saveOrUpdate(Product p) {
        p.setScanDate(System.currentTimeMillis());
        if (update(p) > 0) {
            return false;   // code-barres deja present
        }
        helper.getWritableDatabase().insertOrThrow(TABLE_PRODUCTS, null, toValues(p));
        return true;
    }

    // =================== READ ===================

    /** Tout l'historique, du plus recent au plus ancien. */
    public List<Product> getAll() {
        List<Product> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query(TABLE_PRODUCTS, null, null, null,
                null, null, COL_SCAN_DATE + " DESC, " + COL_ID + " DESC")) {
            while (c.moveToNext()) {
                result.add(fromCursor(c));
            }
        }
        return result;
    }

    /** Produit enregistre pour ce code-barres, ou null. */
    public Product findByBarcode(String barcode) {
        if (barcode == null) {
            return null;
        }
        try (Cursor c = helper.getReadableDatabase().query(TABLE_PRODUCTS, null,
                WHERE_BARCODE, new String[]{barcode.trim()}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public int count() {
        return (int) DatabaseUtils.queryNumEntries(helper.getReadableDatabase(), TABLE_PRODUCTS);
    }

    // =================== UPDATE ===================

    /** Met a jour le produit identifie par son code-barres ; retourne le nombre de lignes modifiees. */
    public int update(Product p) {
        return helper.getWritableDatabase().update(TABLE_PRODUCTS, toValues(p),
                WHERE_BARCODE, new String[]{p.getBarcode().trim()});
    }

    // =================== DELETE ===================

    /** Supprime le produit ; retourne le nombre de lignes supprimees. */
    public int delete(String barcode) {
        return helper.getWritableDatabase().delete(TABLE_PRODUCTS,
                WHERE_BARCODE, new String[]{barcode.trim()});
    }

    // =================== Conversion Product <-> SQLite ===================

    private static ContentValues toValues(Product p) {
        ContentValues v = new ContentValues();
        v.put(COL_BARCODE, p.getBarcode().trim());
        v.put(COL_NAME, p.getName());
        v.put(COL_BRAND, p.getBrand());
        v.put(COL_CATEGORY, p.getCategory());
        v.put(COL_IMAGE_URL, p.getImageUrl());
        v.put(COL_INGREDIENTS, p.getIngredients());
        v.put(COL_ALLERGENS, p.getAllergens() == null ? "" : TextUtils.join(",", p.getAllergens()));
        v.put(COL_NUTRI_SCORE, p.getNutriScore());
        v.put(COL_ENERGY_KJ, p.getEnergyKj());          // null -> NULL : "donnee absente" est conserve
        v.put(COL_ENERGY_KCAL, p.getEnergyKcal());
        v.put(COL_FAT, p.getFat());
        v.put(COL_SATURATED_FAT, p.getSaturatedFat());
        v.put(COL_SUGARS, p.getSugars());
        v.put(COL_SALT, p.getSalt());
        v.put(COL_PROTEINS, p.getProteins());
        v.put(COL_FIBER, p.getFiber());
        v.put(COL_SCAN_DATE, p.getScanDate());
        return v;
    }

    private static Product fromCursor(Cursor c) {
        Product p = new Product(getString(c, COL_BARCODE), getString(c, COL_NAME), getString(c, COL_BRAND));
        p.setCategory(getString(c, COL_CATEGORY));
        p.setImageUrl(getString(c, COL_IMAGE_URL));
        p.setIngredients(getString(c, COL_INGREDIENTS));

        List<String> allergens = new ArrayList<>();
        String raw = getString(c, COL_ALLERGENS);
        if (!TextUtils.isEmpty(raw)) {
            for (String a : raw.split(",")) {
                if (!a.trim().isEmpty()) {
                    allergens.add(a.trim());
                }
            }
        }
        p.setAllergens(allergens);

        p.setNutriScore(getString(c, COL_NUTRI_SCORE));
        p.setEnergyKj(getDouble(c, COL_ENERGY_KJ));
        p.setEnergyKcal(getDouble(c, COL_ENERGY_KCAL));
        p.setFat(getDouble(c, COL_FAT));
        p.setSaturatedFat(getDouble(c, COL_SATURATED_FAT));
        p.setSugars(getDouble(c, COL_SUGARS));
        p.setSalt(getDouble(c, COL_SALT));
        p.setProteins(getDouble(c, COL_PROTEINS));
        p.setFiber(getDouble(c, COL_FIBER));
        p.setScanDate(c.getLong(c.getColumnIndexOrThrow(COL_SCAN_DATE)));
        return p;
    }

    private static String getString(Cursor c, String column) {
        int i = c.getColumnIndexOrThrow(column);
        return c.isNull(i) ? null : c.getString(i);
    }

    private static Double getDouble(Cursor c, String column) {
        int i = c.getColumnIndexOrThrow(column);
        return c.isNull(i) ? null : c.getDouble(i);
    }
}
