package com.example.myapplication.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class AppUserEntity {

    @PrimaryKey
    @NonNull
    private String userId;

    private String name;
    private String surname;
    private String role;

    public AppUserEntity(@NonNull String userId, String name, String surname, String role) {
        this.userId = userId;
        this.name = name;
        this.surname = surname;
        this.role = role;
    }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
