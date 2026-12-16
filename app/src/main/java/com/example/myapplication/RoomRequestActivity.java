package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.db.AppBookingEntity;
import com.example.myapplication.repository.MainRepository;

public class RoomRequestActivity extends AppCompatActivity {

    private MainRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_request);

        repository = new MainRepository(this);

        String intentRoomType = getIntent().getStringExtra("ROOM_TYPE");
        final String roomType = intentRoomType != null ? intentRoomType : "Meeting Room";

        TextView tvRoomTypeTitle = findViewById(R.id.tv_room_type_title);
        TextView tvBookingInfo = findViewById(R.id.tv_booking_info);
        Button btnConfirmBooking = findViewById(R.id.btn_confirm_booking);
        Button btnHome = findViewById(R.id.btn_home);

        tvRoomTypeTitle.setText(roomType + " Requested");
        tvBookingInfo.setText("Booking Info: Room requested = " + roomType.toLowerCase());

        btnConfirmBooking.setOnClickListener(v -> {
            repository.createBooking("Room A", "20/07/27", "2pm", roomType, new MainRepository.Callback<AppBookingEntity>() {
                @Override
                public void onSuccess(AppBookingEntity booking) {
                    Intent intent = new Intent(RoomRequestActivity.this, BookingConfirmationActivity.class);
                    intent.putExtra("ROOM_TYPE", roomType);
                    startActivity(intent);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(RoomRequestActivity.this, "Booking error: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(RoomRequestActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }
}
