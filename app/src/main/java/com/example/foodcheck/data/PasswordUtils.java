/*
 * Projet : FoodCheck
 * Fichier : PasswordUtils.java
 * Description : Hachage des mots de passe avec PBKDF2
 * Responsable : Salma El Angui
 */

package com.example.foodcheck.data;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtils {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final int ITERATIONS = 120_000;
    private static final int HASH_BITS = 160;
    private static final int SALT_BYTES = 16;

    private PasswordUtils() { }

    // Hachage du mot de passe lors de l'inscription
    public static String hash(String password) {

        byte[] salt = new byte[SALT_BYTES];

        new SecureRandom().nextBytes(salt);

        return toHex(salt) + ":" + toHex(pbkdf2(password, salt));
    }

    // Vérification du mot de passe lors de la connexion
    public static boolean verify(String password, String stored) {

        String[] parts = stored == null
                ? new String[0]
                : stored.split(":");

        if (parts.length != 2) {
            return false;
        }

        byte[] hash = pbkdf2(password, fromHex(parts[0]));

        return MessageDigest.isEqual(hash, fromHex(parts[1]));
    }

    // Application de l'algorithme PBKDF2
    private static byte[] pbkdf2(String password, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                HASH_BITS
        );

        try {
            return SecretKeyFactory.getInstance(ALGORITHM)
                    .generateSecret(spec)
                    .getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    ALGORITHM + " indisponible", e
            );

        } finally {
            spec.clearPassword();
        }
    }

    // Conversion des octets en hexadécimal
    private static String toHex(byte[] bytes) {

        StringBuilder sb = new StringBuilder();

        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16))
              .append(Character.forDigit(b & 0xF, 16));
        }

        return sb.toString();
    }

    // Conversion de l'hexadécimal en octets
    private static byte[] fromHex(String hex) {

        byte[] bytes = new byte[hex.length() / 2];

        for (int i = 0; i < bytes.length; i++) {

            bytes[i] = (byte) Integer.parseInt(
                    hex.substring(2 * i, 2 * i + 2), 16
            );
        }

        return bytes;
    }
}