/*
 * Projet : FoodCheck
 * Fichier : ProductParser.java
 * Description : Transforme la reponse JSON d'Open Food Facts en objet Product
 * Responsable(s) :
 * - Imane CHALATI
 */
package com.example.foodcheck.api;

import com.example.foodcheck.model.Product;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ProductParser {

    /** Allergenes de l'API -> cles utilisees par AllergenPrefs (Hiba). */
    private static final Map<String, String> ALLERGENS = new HashMap<>();

    static {
        ALLERGENS.put("en:milk", "lait");
        ALLERGENS.put("en:peanuts", "arachides");
        ALLERGENS.put("en:gluten", "gluten");
        ALLERGENS.put("en:eggs", "oeufs");
        ALLERGENS.put("en:fish", "poisson");
        ALLERGENS.put("en:soybeans", "soja");
        ALLERGENS.put("en:nuts", "fruits à coque");
        ALLERGENS.put("en:sesame-seeds", "sésame");
        // Pas encore dans les preferences, mais affiches sur la fiche
        ALLERGENS.put("en:celery", "céleri");
        ALLERGENS.put("en:mustard", "moutarde");
        ALLERGENS.put("en:lupin", "lupin");
        ALLERGENS.put("en:crustaceans", "crustacés");
        ALLERGENS.put("en:molluscs", "mollusques");
        ALLERGENS.put("en:sulphur-dioxide-and-sulphites", "sulfites");
    }

    private ProductParser() { }

    /**
     * @param barcode code demande : il identifie le produit dans SQLite
     * @return le produit, ou null si la reponse n'en contient pas
     * @throws JSONException si la reponse n'est pas du JSON valide
     */
    public static Product parse(String json, String barcode) throws JSONException {
        JSONObject data = new JSONObject(json).optJSONObject("product");
        if (data == null || data.length() == 0) {
            return null;
        }

        String name = firstText(data, "product_name_fr", "product_name");
        String brand = firstText(data, "brands");
        Product p = new Product(barcode,
                name == null ? "Produit sans nom" : name,
                brand == null ? "Marque inconnue" : brand);

        p.setCategory(lastCategory(data.optJSONArray("categories_tags_fr")));
        p.setImageUrl(firstText(data, "image_front_url"));
        String ingredients = firstText(data, "ingredients_text_fr", "ingredients_text");
        // L'API entoure les allergenes de "_" : _lait_
        p.setIngredients(ingredients == null ? null : ingredients.replace("_", ""));
        p.setAllergens(allergens(data.optJSONArray("allergens_tags")));
        p.setNutriScore(nutriScore(data));

        JSONObject n = data.optJSONObject("nutriments");
        if (n != null) {
            p.setEnergyKj(number(n, "energy-kj_100g"));
            p.setEnergyKcal(number(n, "energy-kcal_100g"));
            p.setFat(number(n, "fat_100g"));
            p.setSaturatedFat(number(n, "saturated-fat_100g"));
            p.setSugars(number(n, "sugars_100g"));
            p.setSalt(number(n, "salt_100g"));
            p.setProteins(number(n, "proteins_100g"));
            p.setFiber(number(n, "fiber_100g"));
        }
        return p;
    }

    /** Premier champ non vide, ou null. */
    private static String firstText(JSONObject data, String... keys) {
        for (String key : keys) {
            String value = data.isNull(key) ? "" : data.optString(key).trim();
            if (!value.isEmpty()) {
                return value;
            }
        }
        return null;
    }

    /** Valeur pour 100 g ; null si absente, pour ne pas la confondre avec 0. */
    private static Double number(JSONObject nutriments, String key) {
        double value = nutriments.optDouble(key);
        return Double.isNaN(value) ? null : value;
    }

    /** "a".."e" ; null pour "unknown", "not-applicable" ou un champ absent. */
    private static String nutriScore(JSONObject data) {
        String grade = data.optString("nutriscore_grade").toLowerCase(Locale.ROOT);
        return grade.matches("[a-e]") ? grade : null;
    }

    /** Les categories vont de la plus generale a la plus precise : on garde la derniere en francais. */
    private static String lastCategory(JSONArray categories) {
        if (categories != null) {
            for (int i = categories.length() - 1; i >= 0; i--) {
                String category = categories.optString(i).trim();
                if (!category.isEmpty() && !category.contains(":")) {   // "en:..." = non traduite
                    return category;
                }
            }
        }
        return null;
    }

    private static List<String> allergens(JSONArray tags) {
        List<String> result = new ArrayList<>();
        if (tags != null) {
            for (int i = 0; i < tags.length(); i++) {
                String tag = tags.optString(i);
                String known = ALLERGENS.get(tag);
                // Allergene inconnu : affiche quand meme, sans le prefixe de langue
                String allergen = known != null ? known : tag.substring(tag.indexOf(':') + 1).replace(',', ' ');
                if (!allergen.isEmpty() && !result.contains(allergen)) {
                    result.add(allergen);
                }
            }
        }
        return result;
    }
}
