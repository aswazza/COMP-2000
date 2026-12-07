package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SelectRoomActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_room);

        Button btnMeetingRoom = findViewById(R.id.btn_meeting_room);
        Button btnSeminarRoom = findViewById(R.id.btn_seminar_room);
        Button btnHome = findViewById(R.id.btn_home);

        btnMeetingRoom.setOnClickListener(v -> {
            Intent intent = new Intent(SelectRoomActivity.this, RoomRequestActivity.class);
            intent.putExtra("ROOM_TYPE", "Meeting Room");
            startActivity(intent);
        });

        btnSeminarRoom.setOnClickListener(v -> {
            Intent intent = new Intent(SelectRoomActivity.this, RoomRequestActivity.class);
            intent.putExtra("ROOM_TYPE", "Seminar Room");
            startActivity(intent);
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(SelectRoomActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }
}
