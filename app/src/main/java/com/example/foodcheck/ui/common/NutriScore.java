/*
 * Projet : FoodCheck
 * Fichier : NutriScore.java
 * Description : Couleur et libelle du Nutri-Score (utilise par plusieurs ecrans)
 * Responsable(s) :
 * - Imane CHALATI
 */
package com.example.foodcheck.ui.common;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.example.foodcheck.R;

public final class NutriScore {

    private NutriScore() { }

    @ColorRes
    public static int color(String score) {
        if (score == null) {
            return R.color.nutri_unknown;
        }
        switch (score.toLowerCase()) {
            case "a": return R.color.nutri_a;
            case "b": return R.color.nutri_b;
            case "c": return R.color.nutri_c;
            case "d": return R.color.nutri_d;
            case "e": return R.color.nutri_e;
            default: return R.color.nutri_unknown;
        }
    }

    @StringRes
    public static int label(String score) {
        if (score == null) {
            return R.string.nutri_label_unknown;
        }
        switch (score.toLowerCase()) {
            case "a": return R.string.nutri_label_a;
            case "b": return R.string.nutri_label_b;
            case "c": return R.string.nutri_label_c;
            case "d": return R.string.nutri_label_d;
            case "e": return R.string.nutri_label_e;
            default: return R.string.nutri_label_unknown;
        }
    }

    /** Lettre affichee dans le cercle : "A".."E" ou "?". */
    public static String letter(String score) {
        return score == null ? "?" : score.toUpperCase();
    }
}
