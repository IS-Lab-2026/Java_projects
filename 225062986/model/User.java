package com.profitline.model;

public class User {

    private final int id;
    private final String fullName;
    private final String username;
    private final UserRole role;

    public User(int id, String fullName,
                String username, UserRole role) {

        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isOwner() {
        return role == UserRole.OWNER;
    }

    public boolean isManager() {
        return role == UserRole.MANAGER;
    }

    public boolean isCashier() {
        return role == UserRole.CASHIER;
    }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}