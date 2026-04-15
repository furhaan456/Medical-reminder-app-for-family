package com.example.medicinereminder.models;

// User.java (API model) — Represents the user object returned from the backend
// NOTE: This is different from Medicine.java — this is for authentication
public class User {
    private String id;
    private String name;
    private String email;
    private String role;

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
}
