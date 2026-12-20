package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.db.AppBookingEntity;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnBookingClickListener {
        void onBookingClick(AppBookingEntity booking);
    }

    private final List<AppBookingEntity> bookingList;
    private final OnBookingClickListener listener;

    public BookingAdapter(List<AppBookingEntity> bookingList, OnBookingClickListener listener) {
        this.bookingList = bookingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        AppBookingEntity booking = bookingList.get(position);

        holder.tvBookingTitle.setText(booking.getRoomName());
        holder.tvBookingType.setText("Type: " + booking.getRoomType());
        holder.tvBookingDateTime.setText("Date: " + booking.getDate() + " | Time: " + booking.getTime());
        holder.tvBookingStatus.setText(booking.getStatus() != null ? booking.getStatus() : "CONFIRMED");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookingClick(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingTitle, tvBookingType, tvBookingDateTime, tvBookingStatus;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingTitle = itemView.findViewById(R.id.tv_booking_title);
            tvBookingType = itemView.findViewById(R.id.tv_booking_type);
            tvBookingDateTime = itemView.findViewById(R.id.tv_booking_date_time);
            tvBookingStatus = itemView.findViewById(R.id.tv_booking_status);
        }
    }
}
