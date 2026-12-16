package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BookingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBookings(List<BookingEntity> bookings);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBooking(BookingEntity booking);

    @Query("SELECT * FROM bookings")
    List<BookingEntity> getAllBookings();

    @Query("DELETE FROM bookings WHERE id = :bookingId")
    void deleteBookingById(String bookingId);

    @Query("DELETE FROM bookings")
    void clearBookings();
}
