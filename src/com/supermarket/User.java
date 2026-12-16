package com.supermarket;

import java.sql.Timestamp;

/**
 * Model class representing an authenticated application user.
 */
public class User {
    private int userId;
    private String name;
    private String username;
    private String role;
    private Timestamp createdAt;

    public User() {
    }

    public User(int userId, String name, String username, String role, Timestamp createdAt) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.role = role;
        this.createdAt = createdAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
