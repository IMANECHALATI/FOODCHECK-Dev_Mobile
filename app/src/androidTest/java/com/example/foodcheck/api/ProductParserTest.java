// * Projet : FoodCheck
// * Fichier : ProductParserTest.java
// * Description : Tests de ProductParser (clic droit > Run, telephone ou emulateur necessaire)
// * Responsable(s) :
// * - Imane CHALATI
package com.example.foodcheck.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.foodcheck.model.Product;

import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;

@RunWith(AndroidJUnit4.class)
public class ProductParserTest {

    @Test
    public void produitComplet() throws Exception {
        Product p = ProductParser.parse("{\"product\":{\"product_name\":\"Biscuit\",\"brands\":\"LU\","
                + "\"ingredients_text_fr\":\"Farine, _lait_\",\"allergens_tags\":[\"en:milk\",\"en:gluten\"],"
                + "\"nutriscore_grade\":\"d\",\"nutriments\":{\"sugars_100g\":32,\"salt_100g\":0}}}", "123");
        assertEquals("123", p.getBarcode());
        assertEquals("Biscuit", p.getName());
        assertEquals("Farine, lait", p.getIngredients());
        assertEquals(Arrays.asList("lait", "gluten"), p.getAllergens());
        assertEquals("d", p.getNutriScore());
        assertEquals(32.0, p.getSugars(), 0.001);
        assertEquals(0.0, p.getSalt(), 0.001);
        assertNull(p.getFat());   // absent : null, pas 0
    }

    @Test
    public void donneesAbsentes() throws Exception {
        Product p = ProductParser.parse("{\"product\":{\"nutriscore_grade\":\"unknown\"}}", "123");
        assertEquals("Produit sans nom", p.getName());
        assertNull(p.getNutriScore());
        assertNull(p.getIngredients());
    }

    @Test
    public void produitIntrouvable() throws Exception {
        assertNull(ProductParser.parse("{\"status\":\"failure\"}", "123"));
    }

    @Test
    public void jsonInvalide() {
        assertThrows(JSONException.class, () -> ProductParser.parse("<html>", "123"));
    }
}
