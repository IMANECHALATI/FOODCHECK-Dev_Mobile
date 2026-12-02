package com.example.foodcheck.data;

import android.content.Context;

import com.example.foodcheck.R;
import com.example.foodcheck.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class NutritionAnalyzer {

    private NutritionAnalyzer() { }

    /** "2,1 g" ou "Non disponible". */
    public static String format(Context context, Double value, String unit) {
        if (value == null) {
            return context.getString(R.string.nut_not_available);
        }
        return String.format(Locale.FRANCE, "%.1f %s", value, unit).replace(",0 ", " ");
    }

    /** "212 kJ / 51 kcal". */
    public static String formatEnergy(Context context, Double kj, Double kcal) {
        if (kj == null && kcal == null) {
            return context.getString(R.string.nut_not_available);
        }
        if (kj == null) {
            return String.format(Locale.FRANCE, "%.0f kcal", kcal);
        }
        if (kcal == null) {
            return String.format(Locale.FRANCE, "%.0f kJ", kj);
        }
        return String.format(Locale.FRANCE, "%.0f kJ / %.0f kcal", kj, kcal);
    }

    /** Liste des donnees absentes (affichee sous l'analyse). */
    public static List<String> missingData(Context context, Product p) {
        List<String> missing = new ArrayList<>();
        if (p.getEnergyKcal() == null && p.getEnergyKj() == null) missing.add(context.getString(R.string.nut_energy));
        if (p.getFat() == null) missing.add(context.getString(R.string.nut_fat));
        if (p.getSaturatedFat() == null) missing.add(context.getString(R.string.nut_saturated));
        if (p.getSugars() == null) missing.add(context.getString(R.string.nut_sugars));
        if (p.getSalt() == null) missing.add(context.getString(R.string.nut_salt));
        if (p.getProteins() == null) missing.add(context.getString(R.string.nut_proteins));
        if (p.getFiber() == null) missing.add(context.getString(R.string.nut_fiber));
        if (p.getNutriScore() == null) missing.add(context.getString(R.string.nut_nutriscore));
        return missing;
    }
}
