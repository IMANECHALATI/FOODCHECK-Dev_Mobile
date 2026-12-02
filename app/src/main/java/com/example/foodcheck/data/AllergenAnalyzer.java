package com.example.foodcheck.data;

import com.example.foodcheck.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class AllergenAnalyzer {

    private AllergenAnalyzer() { }

    /** Retourne les allergenes du produit que l'utilisateur souhaite eviter. */
    public static List<String> findMatches(Product product, Set<String> preferences) {
        List<String> matches = new ArrayList<>();
        if (product == null || product.getAllergens() == null) {
            return matches;
        }
        for (String allergen : product.getAllergens()) {
            String key = allergen.trim().toLowerCase(Locale.FRANCE);
            if (preferences.contains(key)) {
                matches.add(key);
            }
        }
        return matches;
    }

    /** Aucune donnee d'allergene : cela ne signifie PAS que le produit est sans allergene. */
    public static boolean hasNoAllergenData(Product product) {
        return product.getAllergens() == null || product.getAllergens().isEmpty();
    }
}

