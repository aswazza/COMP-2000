package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private Button btnBookRoom, btnCancelBooking, btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnBookRoom = findViewById(R.id.btn_book_room);
        btnCancelBooking = findViewById(R.id.btn_cancel_booking);
        btnHome = findViewById(R.id.btn_home);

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
