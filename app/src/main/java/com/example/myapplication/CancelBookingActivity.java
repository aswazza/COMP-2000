package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.repository.MainRepository;

public class CancelBookingActivity extends AppCompatActivity {

    private RadioGroup rgBookings;
    private MainRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cancel_booking);

        repository = new MainRepository(this);

        rgBookings = findViewById(R.id.rg_bookings);
        Button btnCancel = findViewById(R.id.btn_cancel);
        Button btnHome = findViewById(R.id.btn_home);

        btnCancel.setOnClickListener(v -> {
            int selectedId = rgBookings.getCheckedRadioButtonId();
            String bookingId = "1"; // Default booking ID
            if (selectedId == R.id.rb_booking_2) {
                bookingId = "2";
            }

            repository.cancelBooking(bookingId, new MainRepository.Callback<Boolean>() {
                @Override
                public void onSuccess(Boolean success) {
                    Intent intent = new Intent(CancelBookingActivity.this, CancellationConfirmedActivity.class);
                    startActivity(intent);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(CancelBookingActivity.this, "Failed to cancel booking: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(CancelBookingActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }
}
