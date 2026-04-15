package com.example.medicinereminder.models;

// AuthResponse.java — The JSON response returned by /signup and /login
// Gson automatically maps JSON fields to these Java fields by name
public class AuthResponse {
    private String message;
    private String token; // JWT token
    private User user; // Nested user object

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }
}
