package com.group9.mealwise.models;

import java.time.LocalDateTime;

/**
 * Model class for one student account.
 * This matches the users table in MySQL.
 *
 * The city field is important for Group 9 because weather
 * will later be fetched for the student's selected city.
 */
public class User {

    private int userId;
    private String fullName;
    private String email;
    private String passwordHash; // Never store the plain password
    private String city;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(String fullName, String email,
                String passwordHash, String city) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.city = city;
    }

    public User(int userId, String fullName, String email,
                String passwordHash, String city,
                LocalDateTime createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.city = city;
        this.createdAt = createdAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
