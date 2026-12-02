/*
 * Projet : FoodCheck
 * Fichier : FakeData.java
 * Description : Donnees fictives : produits et historique (avant l'API et SQLite)
 * Responsable(s) :
 * - Imane CHALATI
 */
package com.example.foodcheck.data;

import com.example.foodcheck.model.Product;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public final class FakeData {

    private static final List<Product> PRODUCTS = new ArrayList<>();
    private static final List<Product> HISTORY = new ArrayList<>();

    // Valeurs indicatives, utilisees seulement pour tester les interfaces du TP1.
    static {
        Product sauce = create("3038350013205", "Sauce tomate basilic", "Panzani", "Produit transformé",
                "Tomates (78 %), basilic (4 %), oignons, huile d'olive (2 %), sucre, sel, ail, acidifiant : acide citrique.",
                new String[]{}, "a", 212.0, 51.0, 2.1, 0.3, 4.8, 0.62, 1.2, null);

        Product lait = create("3245412047112", "Lait demi-écrémé", "Laiterie Atlas", "Produit laitier",
                "Lait demi-écrémé, vitamine D.",
                new String[]{"lait"}, "b", 195.0, 46.0, 1.6, 1.0, 4.8, 0.1, 3.2, 0.0);

        Product chocolat = create("3017620422003", "Chocolat noir 70 %", "Chocolaterie du Nord", "Confiserie",
                "Pâte de cacao, sucre, beurre de cacao, émulsifiant : lécithine de soja, arôme naturel de vanille.",
                new String[]{"soja"}, "e", 2400.0, 580.0, 42.0, 25.0, 28.0, 0.02, 8.0, 11.0);

        Product coca = create("5449000000996", "Coca-Cola Original", "Coca-Cola", "Boisson",
                "Eau gazéifiée, sucre, colorant : caramel E150d, acidifiant : acide phosphorique, arômes naturels, caféine.",
                new String[]{}, "e", 180.0, 42.0, 0.0, 0.0, 10.6, 0.0, 0.0, null);

        Product prince = create("7622210449283", "Prince goût chocolat", "LU", "Biscuit",
                "Farine de blé, sucre, huiles végétales, cacao maigre en poudre, amidon de blé, lait écrémé en poudre, œufs, émulsifiant : lécithine de soja.",
                new String[]{"gluten", "lait", "oeufs", "soja"}, "d", 1960.0, 468.0, 17.0, 5.6, 32.0, 0.53, 6.3, null);

        // Produit volontairement incomplet : teste l'affichage des donnees absentes
        Product pain = create("6111000000017", "Pain de mie complet", "Boulangerie Atlas", "Boulangerie",
                "Farine de blé complète, eau, levure, sel, graines de sésame.",
                new String[]{"gluten", "sésame"}, null, null, 250.0, null, null, null, 1.1, null, null);

        PRODUCTS.addAll(Arrays.asList(sauce, lait, chocolat, coca, prince, pain));

        // Historique initial (comme dans la maquette)
        sauce.setScanDate(timeAgo(0, 12, 4));
        lait.setScanDate(timeAgo(1, 18, 30));
        chocolat.setScanDate(timeAgo(4, 9, 15));
        HISTORY.add(sauce);
        HISTORY.add(lait);
        HISTORY.add(chocolat);
    }

    private FakeData() { }

    private static Product create(String barcode, String name, String brand, String category,
                                  String ingredients, String[] allergens, String nutriScore,
                                  Double kj, Double kcal, Double fat, Double saturated,
                                  Double sugars, Double salt, Double proteins, Double fiber) {
        Product p = new Product(barcode, name, brand);
        p.setCategory(category);
        p.setIngredients(ingredients);
        p.setAllergens(new ArrayList<>(Arrays.asList(allergens)));
        p.setNutriScore(nutriScore);
        p.setEnergyKj(kj);
        p.setEnergyKcal(kcal);
        p.setFat(fat);
        p.setSaturatedFat(saturated);
        p.setSugars(sugars);
        p.setSalt(salt);
        p.setProteins(proteins);
        p.setFiber(fiber);
        return p;
    }

    private static long timeAgo(int days, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -days);
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        return c.getTimeInMillis();
    }

    // ----- Produits -----

    public static List<Product> getProducts() {
        return PRODUCTS;
    }

    /** Recherche un produit par code-barres ; retourne null s'il est introuvable. */
    public static Product findByBarcode(String barcode) {
        if (barcode == null) {
            return null;
        }
        String code = barcode.trim();
        for (Product p : PRODUCTS) {
            if (p.getBarcode().equals(code)) {
                return p;
            }
        }
        return null;
    }

    // ----- Historique (remplace par SQLite au TP suivant) -----

    public static List<Product> getHistory() {
        return HISTORY;
    }

    /**
     * Ajoute le produit en tete de l'historique.
     * @return true si le produit a ete ajoute, false s'il y etait deja (sa date est alors mise a jour).
     */
    public static boolean addToHistory(Product product) {
        boolean alreadyThere = HISTORY.remove(product);
        product.setScanDate(System.currentTimeMillis());
        HISTORY.add(0, product);
        return !alreadyThere;
    }

    public static void removeFromHistory(Product product) {
        HISTORY.remove(product);
    }
}
