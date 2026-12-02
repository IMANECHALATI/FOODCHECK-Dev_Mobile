/*
 * Projet : FoodCheck
 * Fichier : PasswordUtils.java
 * Description : Hachage SHA-256 des mots de passe
 * Responsable(s) :
 * - Salma [NOM]
 */
package com.example.foodcheck.data;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtils {

    // Sel fixe pour la demonstration locale. Avec SQLite, on utilisera un sel aleatoire par utilisateur.
    private static final String SALT = "FoodCheck#2026";

    private PasswordUtils() { }

    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((SALT + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
