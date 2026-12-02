/*
 * Projet : FoodCheck
 * Fichier : Product.java
 * Description : Modele de donnees commun d'un produit alimentaire
 * Responsable(s) :
 * - Imane CHALATI
 */
package com.example.foodcheck.model;

import java.util.ArrayList;
import java.util.List;

public class Product {

    private String barcode;
    private String name;
    private String brand;
    private String category;
    private String imageUrl;
    private String ingredients;
    private List<String> allergens = new ArrayList<>();
    private String nutriScore;      // "a" a "e", null si absent

    // Valeurs pour 100 g : null = donnee absente
    private Double energyKj;
    private Double energyKcal;
    private Double fat;
    private Double saturatedFat;
    private Double sugars;
    private Double salt;
    private Double proteins;
    private Double fiber;

    private long scanDate;

    public Product() { }

    public Product(String barcode, String name, String brand) {
        this.barcode = barcode;
        this.name = name;
        this.brand = brand;
    }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }
    public List<String> getAllergens() { return allergens; }
    public void setAllergens(List<String> allergens) { this.allergens = allergens; }
    public String getNutriScore() { return nutriScore; }
    public void setNutriScore(String nutriScore) { this.nutriScore = nutriScore; }
    public Double getEnergyKj() { return energyKj; }
    public void setEnergyKj(Double energyKj) { this.energyKj = energyKj; }
    public Double getEnergyKcal() { return energyKcal; }
    public void setEnergyKcal(Double energyKcal) { this.energyKcal = energyKcal; }
    public Double getFat() { return fat; }
    public void setFat(Double fat) { this.fat = fat; }
    public Double getSaturatedFat() { return saturatedFat; }
    public void setSaturatedFat(Double saturatedFat) { this.saturatedFat = saturatedFat; }
    public Double getSugars() { return sugars; }
    public void setSugars(Double sugars) { this.sugars = sugars; }
    public Double getSalt() { return salt; }
    public void setSalt(Double salt) { this.salt = salt; }
    public Double getProteins() { return proteins; }
    public void setProteins(Double proteins) { this.proteins = proteins; }
    public Double getFiber() { return fiber; }
    public void setFiber(Double fiber) { this.fiber = fiber; }
    public long getScanDate() { return scanDate; }
    public void setScanDate(long scanDate) { this.scanDate = scanDate; }

    @Override
    public String toString() {
        return name + " - " + brand;
    }
}
