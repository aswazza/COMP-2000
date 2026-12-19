package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AppBookingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBookings(List<AppBookingEntity> bookings);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBooking(AppBookingEntity booking);

    @Query("SELECT * FROM bookings")
    List<AppBookingEntity> getAllBookings();

    @Query("SELECT * FROM bookings WHERE id = :bookingId LIMIT 1")
    AppBookingEntity getBookingById(String bookingId);

    @Query("SELECT COUNT(*) FROM bookings WHERE roomName = :roomName AND date = :date AND time = :time AND status != 'Cancelled'")
    int countOverlappingBookings(String roomName, String date, String time);

    @Update
    void updateBooking(AppBookingEntity booking);

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    void updateBookingStatus(String bookingId, String status);

    @Query("DELETE FROM bookings WHERE id = :bookingId")
    void deleteBookingById(String bookingId);

    @Query("DELETE FROM bookings")
    void clearBookings();
}
