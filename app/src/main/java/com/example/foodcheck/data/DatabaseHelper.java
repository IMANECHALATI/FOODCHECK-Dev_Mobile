/*
 * Projet : FoodCheck
 * Fichier : DatabaseHelper.java
 * Description : Gestion de la base SQLite des produits et utilisateurs
 * Responsables :
 * - Youssef OUHAMMOU : Gestion des produits
 * - Salma EL ANGUI : Gestion des utilisateurs
 */

package com.example.foodcheck.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "foodcheck.db";
    private static final int DB_VERSION = 2;

    // ==========================================
    // PARTIE YOUSSEF : TABLE DES PRODUITS
    // ==========================================

    public static final String TABLE_PRODUCTS = "products";
    public static final String COL_ID = "id";
    public static final String COL_BARCODE = "barcode";
    public static final String COL_NAME = "name";
    public static final String COL_BRAND = "brand";
    public static final String COL_CATEGORY = "category";
    public static final String COL_IMAGE_URL = "image_url";
    public static final String COL_INGREDIENTS = "ingredients";
    public static final String COL_ALLERGENS = "allergens";
    public static final String COL_NUTRI_SCORE = "nutri_score";
    public static final String COL_ENERGY_KJ = "energy_kj";
    public static final String COL_ENERGY_KCAL = "energy_kcal";
    public static final String COL_FAT = "fat";
    public static final String COL_SATURATED_FAT = "saturated_fat";
    public static final String COL_SUGARS = "sugars";
    public static final String COL_SALT = "salt";
    public static final String COL_PROTEINS = "proteins";
    public static final String COL_FIBER = "fiber";
    public static final String COL_SCAN_DATE = "scan_date";

    // Requête de création de la table products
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

    // ==========================================
    // PARTIE SALMA : TABLE DES UTILISATEURS
    // ==========================================

    public static final String TABLE_USERS = "users";
    public static final String COL_LAST_NAME = "last_name";
    public static final String COL_FIRST_NAME = "first_name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD_HASH = "password_hash";

    // Requête de création de la table users
    private static final String SQL_CREATE_USERS =
            "CREATE TABLE " + TABLE_USERS + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_LAST_NAME + " TEXT NOT NULL, "
                    + COL_FIRST_NAME + " TEXT NOT NULL, "
                    + COL_EMAIL + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + COL_PASSWORD_HASH + " TEXT NOT NULL)";

    // ==========================================
    // GESTION COMMUNE DE LA BASE DE DONNEES
    // ==========================================

    private static DatabaseHelper instance;

    // Singleton : une seule instance pour toute l'application
    public static synchronized DatabaseHelper getInstance(Context context) {

        if (instance == null) {
            instance = new DatabaseHelper(
                    context.getApplicationContext()
            );
        }

        return instance;
    }

    // Constructeur privé
    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Création de la base lors de la première installation
    @Override
    public void onCreate(SQLiteDatabase db) {

        // Création de la table des produits
        db.execSQL(SQL_CREATE_PRODUCTS);

        // Création de la table des utilisateurs
        db.execSQL(SQL_CREATE_USERS);
    }

    // Mise à jour de la structure de la base
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // Passage de la version 1 à la version 2
        // Ajout de la table users sans supprimer les produits
        if (oldVersion < 2) {
            db.execSQL(SQL_CREATE_USERS);
        }
    }
}