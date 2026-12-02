/*
 * Projet : FoodCheck
 * Fichier : User.java
 * Description : Modele de donnees d'un utilisateur
 * Responsable:
 * - Salma El Angui
 */
package com.example.foodcheck.model;

public class User {

    private int id;
    private String lastName;
    private String firstName;
    private String email;
    private String passwordHash;   // jamais le mot de passe en clair

    public User() { }

    public User(String lastName, String firstName, String email, String passwordHash) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** Initiales affichees dans l'avatar, ex. "SB". */
    public String getInitials() {
        String f = (firstName == null || firstName.isEmpty()) ? "" : firstName.substring(0, 1);
        String l = (lastName == null || lastName.isEmpty()) ? "" : lastName.substring(0, 1);
        return (f + l).toUpperCase();
    }
}
