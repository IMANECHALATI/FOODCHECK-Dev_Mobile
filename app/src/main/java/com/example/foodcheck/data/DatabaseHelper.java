/*
 * Projet : FoodCheck
 * Fichier : DatabaseHelper.java
 * Description : Base SQLite de l'application et table des produits analyses
 * Responsable(s) :
 * - Youssef OUHAMMOU
 */
package com.example.foodcheck.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "foodcheck.db";
    private static final int DB_VERSION = 1;

    // ----- Table des produits analyses (historique) -----
    public static final String TABLE_PRODUCTS = "products";
    public static final String COL_ID = "id";
    public static final String COL_BARCODE = "barcode";
    public static final String COL_NAME = "name";
    public static final String COL_BRAND = "brand";
    public static final String COL_CATEGORY = "category";
    public static final String COL_IMAGE_URL = "image_url";
    public static final String COL_INGREDIENTS = "ingredients";
    public static final String COL_ALLERGENS = "allergens";        // "lait,soja" (virgules)
    public static final String COL_NUTRI_SCORE = "nutri_score";    // "a".."e" ou NULL
    public static final String COL_ENERGY_KJ = "energy_kj";
    public static final String COL_ENERGY_KCAL = "energy_kcal";
    public static final String COL_FAT = "fat";
    public static final String COL_SATURATED_FAT = "saturated_fat";
    public static final String COL_SUGARS = "sugars";
    public static final String COL_SALT = "salt";
    public static final String COL_PROTEINS = "proteins";
    public static final String COL_FIBER = "fiber";
    public static final String COL_SCAN_DATE = "scan_date";        // millisecondes

    // barcode UNIQUE : la base refuse elle-meme les doublons
    private static final String SQL_CREATE_PRODUCTS =
            "CREATE TABLE " + TABLE_PRODUCTS + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_BARCODE + " TEXT NOT NULL UNIQUE, "
                    + COL_NAME + " TEXT, "
                    + COL_BRAND + " TEXT, "
                    + COL_CATEGORY + " TEXT, "
                    + COL_IMAGE_URL + " TEXT, "
                    + COL_INGREDIENTS + " TEXT, "
                    + COL_ALLERGENS + " TEXT, "
                    + COL_NUTRI_SCORE + " TEXT, "
                    + COL_ENERGY_KJ + " REAL, "
                    + COL_ENERGY_KCAL + " REAL, "
                    + COL_FAT + " REAL, "
                    + COL_SATURATED_FAT + " REAL, "
                    + COL_SUGARS + " REAL, "
                    + COL_SALT + " REAL, "
                    + COL_PROTEINS + " REAL, "
                    + COL_FIBER + " REAL, "
                    + COL_SCAN_DATE + " INTEGER NOT NULL)";

    private static DatabaseHelper instance;

    /** Une seule instance pour toute l'application (evite les connexions multiples). */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_PRODUCTS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 : rien a migrer. Si DB_VERSION augmente (ex. table users de Salma),
        // ajouter ici les CREATE / ALTER TABLE, sans supprimer products pour garder l'historique.
    }
}
