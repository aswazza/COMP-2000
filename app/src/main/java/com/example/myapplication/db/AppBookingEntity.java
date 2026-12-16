package com.example.myapplication.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bookings")
public class AppBookingEntity {

    @PrimaryKey
    @NonNull
    private String id;

    private String roomName;
    private String date;
    private String time;
    private String roomType;
    private String status;

    public AppBookingEntity(@NonNull String id, String roomName, String date, String time, String roomType, String status) {
        this.id = id;
        this.roomName = roomName;
        this.date = date;
        this.time = time;
        this.roomType = roomType;
        this.status = status;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
