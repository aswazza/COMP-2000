package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.db.AppBookingEntity;
import com.example.myapplication.repository.MainRepository;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private Button btnBookRoom, btnCancelBooking, btnHome;
    private MainRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        repository = new MainRepository(this);

        btnBookRoom = findViewById(R.id.btn_book_room);
        btnCancelBooking = findViewById(R.id.btn_cancel_booking);
        btnHome = findViewById(R.id.btn_home);

        String userId = getIntent().getStringExtra("USER_ID");
        if (userId == null) {
            userId = "default_user";
        }

        // Fetch bookings from REST API / Room database cache
        repository.fetchBookings(userId, new MainRepository.Callback<List<AppBookingEntity>>() {
            @Override
            public void onSuccess(List<AppBookingEntity> bookings) {
                // Bookings loaded from local Room DB / Remote API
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
