/*
 * Projet : FoodCheck
 * Fichier : FakeUsers.java
 * Description : Comptes fictifs en memoire (remplaces par la table Utilisateur SQLite)
 * Responsable(s) :
 * - Salma [NOM]
 */
package com.example.foodcheck.data;

import com.example.foodcheck.model.User;

import java.util.ArrayList;
import java.util.List;

public final class FakeUsers {

    private static final List<User> USERS = new ArrayList<>();
    private static User currentUser;

    static {
        // Compte de test : salma@example.com / salma2026
        USERS.add(new User("Benali", "Salma", "salma@example.com", PasswordUtils.hash("salma2026")));
        USERS.add(new User("el Hanbali", "Douha", "douha@gmail.com", PasswordUtils.hash("douha2026")));
    }

    private FakeUsers() { }

    public static User authenticate(String email, String password) {
        User user = findByEmail(email);
        if (user != null && user.getPasswordHash().equals(PasswordUtils.hash(password))) {
            return user;
        }
        return null;
    }

    public static User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : USERS) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    public static boolean emailExists(String email) {
        return findByEmail(email) != null;
    }

    public static void register(User user) {
        user.setId(USERS.size() + 1);
        USERS.add(user);
    }

    public static User getCurrentUser() {
        // Ecran ouvert sans connexion (tests) : on utilise le compte de demonstration
        return currentUser != null ? currentUser : USERS.get(0);
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }
}
