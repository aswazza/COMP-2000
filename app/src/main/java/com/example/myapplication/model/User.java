package com.example.myapplication.model;

public class User {
    private String name;
    private String surname;
    private String userId;
    private String role;

    public User() {}

    public User(String name, String surname, String userId, String role) {
        this.name = name;
        this.surname = surname;
        this.userId = userId;
        this.role = role;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
