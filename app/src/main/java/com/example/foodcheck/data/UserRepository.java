/*
 * Projet : FoodCheck
 * Fichier : UserRepository.java
 * Description : Acces aux comptes dans la table users (inscription, connexion, modification)
 * Responsable :
 * - Salma El Angui
 */
package com.example.foodcheck.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;

import com.example.foodcheck.model.User;

import static com.example.foodcheck.data.DatabaseHelper.*;

/** Toutes les methodes lisent ou ecrivent dans la base : les appeler avec DbExecutor. */
public class UserRepository {

    private final DatabaseHelper helper;

    public UserRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /**
     * Cree un compte. Le mot de passe est hache ici, il n'est jamais enregistre en clair.
     * @return false si l'adresse e-mail est deja utilisee
     */
    public boolean register(String lastName, String firstName, String email, String password) {
        if (findByEmail(email) != null) {
            return false;
        }
        ContentValues v = new ContentValues();
        v.put(COL_LAST_NAME, lastName);
        v.put(COL_FIRST_NAME, firstName);
        v.put(COL_EMAIL, email.trim());
        v.put(COL_PASSWORD_HASH, PasswordUtils.hash(password));
        helper.getWritableDatabase().insertOrThrow(TABLE_USERS, null, v);
        return true;
    }

    /** Retourne l'utilisateur si l'e-mail et le mot de passe sont corrects, sinon null. */
    public User authenticate(String email, String password) {
        User user = findByEmail(email);
        return user != null && PasswordUtils.verify(password, user.getPasswordHash()) ? user : null;
    }

    public User findByEmail(String email) {
        return email == null ? null : findOne(COL_EMAIL, email.trim());
    }

    public User findById(int id) {
        return findOne(COL_ID, String.valueOf(id));
    }

    /**
     * Enregistre le nom, le prenom et l'e-mail (pas le mot de passe).
     * @return false si l'adresse e-mail est utilisee par un autre compte
     */
    public boolean update(User user) {
        ContentValues v = new ContentValues();
        v.put(COL_LAST_NAME, user.getLastName());
        v.put(COL_FIRST_NAME, user.getFirstName());
        v.put(COL_EMAIL, user.getEmail().trim());
        try {
            return helper.getWritableDatabase().update(TABLE_USERS, v,
                    COL_ID + " = ?", new String[]{String.valueOf(user.getId())}) > 0;
        } catch (SQLiteConstraintException e) {
            return false;   // email UNIQUE : la base refuse le doublon
        }
    }

    private User findOne(String column, String value) {
        try (Cursor c = helper.getReadableDatabase().query(TABLE_USERS, null,
                column + " = ?", new String[]{value}, null, null, null)) {
            if (!c.moveToFirst()) {
                return null;
            }
            User user = new User(
                    c.getString(c.getColumnIndexOrThrow(COL_LAST_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_FIRST_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                    c.getString(c.getColumnIndexOrThrow(COL_PASSWORD_HASH)));
            user.setId(c.getInt(c.getColumnIndexOrThrow(COL_ID)));
            return user;
        }
    }
}

