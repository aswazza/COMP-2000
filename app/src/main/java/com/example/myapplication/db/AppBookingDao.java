package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AppBookingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBookings(List<AppBookingEntity> bookings);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBooking(AppBookingEntity booking);

    @Query("SELECT * FROM bookings")
    List<AppBookingEntity> getAllBookings();

    @Query("SELECT COUNT(*) FROM bookings WHERE roomName = :roomName AND date = :date AND time = :time AND status != 'Cancelled'")
    int countOverlappingBookings(String roomName, String date, String time);

    @Query("DELETE FROM bookings WHERE id = :bookingId")
    void deleteBookingById(String bookingId);

    @Query("DELETE FROM bookings")
    void clearBookings();
}
