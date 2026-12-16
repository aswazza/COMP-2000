package com.example.myapplication.api;

import com.example.myapplication.model.AuthResponse;
import com.example.myapplication.model.BookingItem;
import com.example.myapplication.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/login")
    Call<AuthResponse> login(@Body User user);

    @GET("api/bookings")
    Call<List<BookingItem>> getBookings(@Query("userId") String userId);

    @POST("api/bookings")
    Call<BookingItem> createBooking(@Body BookingItem booking);

    @DELETE("api/bookings/{id}")
    Call<Void> cancelBooking(@Path("id") String bookingId);
}
