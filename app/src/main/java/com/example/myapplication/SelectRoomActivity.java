package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapter.RoomAdapter;
import com.example.myapplication.model.RoomModel;

import java.util.ArrayList;
import java.util.List;

public class SelectRoomActivity extends AppCompatActivity {

    private RecyclerView rvRooms;
    private RoomAdapter roomAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_room);

        rvRooms = findViewById(R.id.rv_rooms);
        rvRooms.setLayoutManager(new LinearLayoutManager(this));

        Button btnHome = findViewById(R.id.btn_home);

        // Populate the exact shared office spaces from the Assessment Brief with unique room numbers & capacity sizes
        List<RoomModel> roomList = new ArrayList<>();
        roomList.add(new RoomModel("1", "Meeting Room 1 (Room #101)", "Meeting Room", "6 seats", "VACANT"));
        roomList.add(new RoomModel("2", "Meeting Room 2 (Room #102)", "Meeting Room", "8 seats", "VACANT"));
        roomList.add(new RoomModel("3", "Meeting Room 3 (Room #103)", "Meeting Room", "10 seats", "BOOKED"));
        roomList.add(new RoomModel("4", "Meeting Room 4 (Room #104)", "Meeting Room", "12 seats", "VACANT"));
        roomList.add(new RoomModel("5", "Meeting Room 5 (Room #105)", "Meeting Room", "15 seats", "VACANT"));
        roomList.add(new RoomModel("6", "Seminar Room A (Room #201)", "Seminar Room", "30 seats", "VACANT"));
        roomList.add(new RoomModel("7", "Seminar Room B (Room #202)", "Seminar Room", "50 seats", "BOOKED"));

        roomAdapter = new RoomAdapter(roomList, room -> {
            Intent intent = new Intent(SelectRoomActivity.this, RoomRequestActivity.class);
            intent.putExtra("ROOM_TYPE", room.getRoomType());
            intent.putExtra("ROOM_NAME", room.getRoomName());
            intent.putExtra("ROOM_SIZE", room.getRoomSize());
            startActivity(intent);
        });

        rvRooms.setAdapter(roomAdapter);

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(SelectRoomActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }
}
