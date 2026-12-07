package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class RoomRequestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_request);

        String intentRoomType = getIntent().getStringExtra("ROOM_TYPE");
        final String roomType = intentRoomType != null ? intentRoomType : "Meeting Room";

        TextView tvRoomTypeTitle = findViewById(R.id.tv_room_type_title);
        TextView tvBookingInfo = findViewById(R.id.tv_booking_info);
        Button btnConfirmBooking = findViewById(R.id.btn_confirm_booking);
        Button btnHome = findViewById(R.id.btn_home);

        tvRoomTypeTitle.setText(roomType + " Requested");
        tvBookingInfo.setText("Booking Info: Room requested = " + roomType.toLowerCase());

        btnConfirmBooking.setOnClickListener(v -> {
            Intent intent = new Intent(RoomRequestActivity.this, BookingConfirmationActivity.class);
            intent.putExtra("ROOM_TYPE", roomType);
            startActivity(intent);
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(RoomRequestActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }
}
