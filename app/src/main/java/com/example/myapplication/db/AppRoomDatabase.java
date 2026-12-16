package com.example.myapplication.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {AppUserEntity.class, AppBookingEntity.class}, version = 1, exportSchema = false)
public abstract class AppRoomDatabase extends RoomDatabase {

    private static final String DB_NAME = "app_database";
    private static volatile AppRoomDatabase instance;

    public abstract AppUserDao userDao();
    public abstract AppBookingDao bookingDao();

    public static synchronized AppRoomDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppRoomDatabase.class,
                            DB_NAME)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
