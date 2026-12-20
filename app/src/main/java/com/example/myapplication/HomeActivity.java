package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapter.BookingAdapter;
import com.example.myapplication.db.AppBookingEntity;
import com.example.myapplication.repository.MainRepository;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView rvBookings;
    private BookingAdapter bookingAdapter;
    private MainRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        repository = new MainRepository(this);

        rvBookings = findViewById(R.id.rv_bookings);
        rvBookings.setLayoutManager(new LinearLayoutManager(this));

        Button btnBookRoom = findViewById(R.id.btn_book_room);
        Button btnCancelBooking = findViewById(R.id.btn_cancel_booking);
        Button btnHome = findViewById(R.id.btn_home);

        TextView tvUserGreeting = findViewById(R.id.tv_user_greeting);
        String userName = repository.getSessionManager().getUserName();
        String userRole = repository.getSessionManager().getUserRole();
        String userId = repository.getSessionManager().getUserId();
        tvUserGreeting.setText("Welcome, " + userName + " (" + userRole + ")");

        // Fetch dynamic bookings from REST API / Room SQLite Database and bind to RecyclerView
        repository.fetchBookings(userId, new MainRepository.Callback<List<AppBookingEntity>>() {
            @Override
            public void onSuccess(List<AppBookingEntity> bookings) {
                if (bookings == null || bookings.isEmpty()) {
                    // Populate initial brief sample data into database with unique room numbers, room types, dates, times & statuses
                    bookings = new ArrayList<>();
                    bookings.add(new AppBookingEntity("1", "Meeting Room 1 (Room #101)", "15/07/2027", "09:00 AM", "Meeting Room", "CONFIRMED"));
                    bookings.add(new AppBookingEntity("2", "Meeting Room 3 (Room #103)", "22/08/2027", "11:30 AM", "Meeting Room", "APPROVED"));
                    bookings.add(new AppBookingEntity("3", "Meeting Room 5 (Room #105)", "04/09/2027", "01:15 PM", "Meeting Room", "CONFIRMED"));
                    bookings.add(new AppBookingEntity("4", "Seminar Room A (Room #201)", "19/10/2027", "03:00 PM", "Seminar Room", "CONFIRMED"));
                    bookings.add(new AppBookingEntity("5", "Seminar Room B (Room #202)", "02/11/2027", "04:45 PM", "Seminar Room", "PENDING"));
                }
                bookingAdapter = new BookingAdapter(bookings, booking -> {
                    Toast.makeText(HomeActivity.this, "Selected: " + booking.getRoomName(), Toast.LENGTH_SHORT).show();
                });
                rvBookings.setAdapter(bookingAdapter);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(HomeActivity.this, "Error loading bookings: " + error, Toast.LENGTH_SHORT).show();
            }
        });

        btnBookRoom.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SelectRoomActivity.class);
            startActivity(intent);
        });

        btnCancelBooking.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CancelBookingActivity.class);
            startActivity(intent);
        });

        btnHome.setOnClickListener(v -> {
            Toast.makeText(HomeActivity.this, "Already on Home Page", Toast.LENGTH_SHORT).show();
        });
    }
}
