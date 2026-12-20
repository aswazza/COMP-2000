package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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

public class CancelBookingActivity extends AppCompatActivity {

    private RecyclerView rvCancellableBookings;
    private TextView tvSelectedRoom, tvSelectedDateTime, tvCancelSubtitle;
    private EditText etCancelReason;
    private Button btnCancel, btnHome;

    private MainRepository repository;
    private BookingAdapter bookingAdapter;
    private AppBookingEntity selectedBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cancel_booking);

        repository = new MainRepository(this);

        rvCancellableBookings = findViewById(R.id.rv_cancellable_bookings);
        rvCancellableBookings.setLayoutManager(new LinearLayoutManager(this));

        tvCancelSubtitle = findViewById(R.id.tv_cancel_subtitle);
        tvSelectedRoom = findViewById(R.id.tv_selected_room);
        tvSelectedDateTime = findViewById(R.id.tv_selected_date_time);
        etCancelReason = findViewById(R.id.et_cancel_reason);
        btnCancel = findViewById(R.id.btn_cancel);
        btnHome = findViewById(R.id.btn_home);

        boolean isManager = repository.getSessionManager().isManager();
        String userId = repository.getSessionManager().getUserId();

        if (isManager) {
            tvCancelSubtitle.setText("Manager Mode: Select any booking to cancel:");
        } else {
            tvCancelSubtitle.setText("Select one of your active bookings to cancel:");
        }

        loadActiveBookings(userId);

        btnCancel.setOnClickListener(v -> {
            if (selectedBooking == null) {
                Toast.makeText(CancelBookingActivity.this, "Please select a booking from the list to cancel", Toast.LENGTH_SHORT).show();
                return;
            }

            String reason = etCancelReason.getText().toString().trim();

            repository.cancelBooking(selectedBooking.getId(), new MainRepository.Callback<Boolean>() {
                @Override
                public void onSuccess(Boolean success) {
                    Intent intent = new Intent(CancelBookingActivity.this, CancellationConfirmedActivity.class);
                    intent.putExtra("ROOM_NAME", selectedBooking.getRoomName());
                    intent.putExtra("CANCEL_REASON", reason);
                    startActivity(intent);
                    finish();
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

    private void loadActiveBookings(String userId) {
        repository.fetchBookings(userId, new MainRepository.Callback<List<AppBookingEntity>>() {
            @Override
            public void onSuccess(List<AppBookingEntity> bookings) {
                if (bookings == null || bookings.isEmpty()) {
                    bookings = new ArrayList<>();
                    bookings.add(new AppBookingEntity("1", "Meeting Room 1 (Room #101)", "15/07/2027", "09:00 AM", "Meeting Room", "CONFIRMED"));
                    bookings.add(new AppBookingEntity("2", "Meeting Room 3 (Room #103)", "22/08/2027", "11:30 AM", "Meeting Room", "APPROVED"));
                    bookings.add(new AppBookingEntity("3", "Meeting Room 5 (Room #105)", "04/09/2027", "01:15 PM", "Meeting Room", "CONFIRMED"));
                    bookings.add(new AppBookingEntity("4", "Seminar Room A (Room #201)", "19/10/2027", "03:00 PM", "Seminar Room", "CONFIRMED"));
                    bookings.add(new AppBookingEntity("5", "Seminar Room B (Room #202)", "02/11/2027", "04:45 PM", "Seminar Room", "PENDING"));
                }

                bookingAdapter = new BookingAdapter(bookings, booking -> {
                    selectedBooking = booking;
                    tvSelectedRoom.setText("Room: " + booking.getRoomName());
                    tvSelectedDateTime.setText("Date & Time: " + booking.getDate() + " at " + booking.getTime());
                });

                rvCancellableBookings.setAdapter(bookingAdapter);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(CancelBookingActivity.this, "Error loading bookings: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
