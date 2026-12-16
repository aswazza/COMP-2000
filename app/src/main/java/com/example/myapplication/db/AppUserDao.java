package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AppUserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(AppUserEntity user);

    @Query("SELECT * FROM users LIMIT 1")
    AppUserEntity getCurrentUser();

    @Query("SELECT * FROM users")
    List<AppUserEntity> getAllUsers();

    @Query("DELETE FROM users")
    void clearUser();
}
