package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.db.AppBookingEntity;
import com.example.myapplication.repository.MainRepository;

public class RoomRequestActivity extends AppCompatActivity {

    private TextView tvRoomTypeTitle, tvBookingInfo;
    private EditText etBookingDate, etBookingTime, etOnBehalfOf;
    private Button btnConfirmBooking, btnHome;
    private MainRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_request);

        repository = new MainRepository(this);

        tvRoomTypeTitle = findViewById(R.id.tv_room_type_title);
        tvBookingInfo = findViewById(R.id.tv_booking_info);
        etBookingDate = findViewById(R.id.et_booking_date);
        etBookingTime = findViewById(R.id.et_booking_time);
        etOnBehalfOf = findViewById(R.id.et_on_behalf_of);
        btnConfirmBooking = findViewById(R.id.btn_confirm_booking);
        btnHome = findViewById(R.id.btn_home);

        String roomName = getIntent().getStringExtra("ROOM_NAME");
        if (roomName == null) roomName = "Meeting Room 1 (Room #101)";

        String roomType = getIntent().getStringExtra("ROOM_TYPE");
        if (roomType == null) roomType = "Meeting Room";

        String roomSize = getIntent().getStringExtra("ROOM_SIZE");
        if (roomSize == null) roomSize = "6 seats";

        tvRoomTypeTitle.setText(roomName + " Requested");
        tvBookingInfo.setText("Room: " + roomName + "\nType: " + roomType + " | Capacity: " + roomSize);

        boolean isManager = repository.getSessionManager().isManager();
        if (isManager) {
            etOnBehalfOf.setVisibility(View.VISIBLE);
        } else {
            etOnBehalfOf.setVisibility(View.GONE);
        }

        final String finalRoomName = roomName;
        final String finalRoomType = roomType;
        final String finalRoomSize = roomSize;

        btnConfirmBooking.setOnClickListener(v -> {
            String date = etBookingDate.getText().toString().trim();
            String time = etBookingTime.getText().toString().trim();
            String onBehalf = etOnBehalfOf.getText().toString().trim();

            if (date.isEmpty() || time.isEmpty()) {
                Toast.makeText(RoomRequestActivity.this, "Please enter date and time for booking", Toast.LENGTH_SHORT).show();
                return;
            }

            // Execute booking creation with overlap validation via MainRepository (API + Room DB)
            repository.createBooking(finalRoomName, date, time, finalRoomType, new MainRepository.Callback<AppBookingEntity>() {
                @Override
                public void onSuccess(AppBookingEntity booking) {
                    Intent intent = new Intent(RoomRequestActivity.this, BookingConfirmationActivity.class);
                    intent.putExtra("ROOM_TYPE", finalRoomType);
                    intent.putExtra("ROOM_NAME", finalRoomName);
                    intent.putExtra("ROOM_SIZE", finalRoomSize);
                    intent.putExtra("BOOKING_DATE", date);
                    intent.putExtra("BOOKING_TIME", time);
                    intent.putExtra("ON_BEHALF", onBehalf);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(RoomRequestActivity.this, "Booking Validation Failed: " + error, Toast.LENGTH_LONG).show();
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
