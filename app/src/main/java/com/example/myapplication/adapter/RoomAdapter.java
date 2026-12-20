package com.example.myapplication.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.RoomModel;

import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnRoomClickListener {
        void onRoomClick(RoomModel room);
    }

    private final List<RoomModel> roomList;
    private final OnRoomClickListener listener;

    public RoomAdapter(List<RoomModel> roomList, OnRoomClickListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        RoomModel room = roomList.get(position);

        holder.tvRoomName.setText(room.getRoomName());
        holder.tvRoomType.setText("Type: " + room.getRoomType());
        holder.tvRoomSize.setText("Size: " + room.getRoomSize());
        holder.tvRoomStatus.setText(room.getStatus());

        if ("VACANT".equalsIgnoreCase(room.getStatus())) {
            holder.tvRoomStatus.setBackgroundColor(Color.parseColor("#2A9D8F")); // Green
        } else {
            holder.tvRoomStatus.setBackgroundColor(Color.parseColor("#E76F51")); // Red/Orange for Booked
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRoomClick(room);
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvRoomType, tvRoomSize, tvRoomStatus;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tv_room_name);
            tvRoomType = itemView.findViewById(R.id.tv_room_type);
            tvRoomSize = itemView.findViewById(R.id.tv_room_size);
            tvRoomStatus = itemView.findViewById(R.id.tv_room_status);
        }
    }
}
