package com.example.foodcheck.data;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordUtilsTest {

    @Test
    public void bonEtMauvaisMotDePasse() {

        String stored = PasswordUtils.hash("salma2026");

        assertTrue(PasswordUtils.verify("salma2026", stored));

        assertFalse(PasswordUtils.verify("salma2027", stored));

        assertFalse(PasswordUtils.verify("salma2026", null));
    }

    @Test
    public void memeMotDePasseHachagesDifferents() {

        assertNotEquals(
                PasswordUtils.hash("salma2026"),
                PasswordUtils.hash("salma2026")
        );
    }

    @Test
    public void motDePasseAbsentDuHachage() {

        assertFalse(
                PasswordUtils.hash("salma2026").contains("salma2026")
        );
    }
}