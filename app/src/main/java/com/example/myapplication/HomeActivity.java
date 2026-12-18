package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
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

        TextView tvBooking1 = findViewById(R.id.tv_booking_1);
        TextView tvBooking2 = findViewById(R.id.tv_booking_2);

        String userId = getIntent().getStringExtra("USER_ID");
        if (userId == null) {
            userId = "default_user";
        }

        repository.fetchBookings(userId, new MainRepository.Callback<List<AppBookingEntity>>() {
            @Override
            public void onSuccess(List<AppBookingEntity> bookings) {
                if (bookings != null && !bookings.isEmpty()) {
                    if (bookings.size() >= 1) {
                        AppBookingEntity b1 = bookings.get(0);
                        tvBooking1.setText("• " + b1.getRoomName() + ", " + b1.getDate() + ", " + b1.getTime());
                    }
                    if (bookings.size() >= 2) {
                        AppBookingEntity b2 = bookings.get(1);
                        tvBooking2.setText("• " + b2.getRoomName() + ", " + b2.getDate() + ", " + b2.getTime());
                    }
                }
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
