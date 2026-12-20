package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class BookingConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

        TextView tvConfirmedRoom = findViewById(R.id.tv_confirmed_room);
        TextView tvConfirmedTypeSize = findViewById(R.id.tv_confirmed_type_size);
        TextView tvConfirmedDateTime = findViewById(R.id.tv_confirmed_date_time);
        TextView tvConfirmedOnBehalf = findViewById(R.id.tv_confirmed_on_behalf);
        Button btnHome = findViewById(R.id.btn_home);

        String roomName = getIntent().getStringExtra("ROOM_NAME");
        if (roomName == null) roomName = "Meeting Room 1 (Room #101)";

        String roomType = getIntent().getStringExtra("ROOM_TYPE");
        if (roomType == null) roomType = "Meeting Room";

        String roomSize = getIntent().getStringExtra("ROOM_SIZE");
        if (roomSize == null) roomSize = "6 seats";

        String date = getIntent().getStringExtra("BOOKING_DATE");
        if (date == null) date = "20/07/2027";

        String time = getIntent().getStringExtra("BOOKING_TIME");
        if (time == null) time = "2:00 PM";

        String onBehalf = getIntent().getStringExtra("ON_BEHALF");

        tvConfirmedRoom.setText(roomName);
        tvConfirmedTypeSize.setText("Type: " + roomType + " | Capacity: " + roomSize);
        tvConfirmedDateTime.setText("Date: " + date + " | Time: " + time);

        if (onBehalf != null && !onBehalf.isEmpty()) {
            tvConfirmedOnBehalf.setText("Booked on behalf of: " + onBehalf);
        } else {
            tvConfirmedOnBehalf.setText("Booked for: Personal Reservation");
        }

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(BookingConfirmationActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }
}
