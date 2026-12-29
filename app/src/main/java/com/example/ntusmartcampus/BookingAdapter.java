package com.example.ntusmartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.VH> {

    public interface OnCancelBookingClick {
        void onCancelBooking(BookingItem item);
    }

    private final ArrayList<BookingItem> list;
    private final OnCancelBookingClick listener;

    public BookingAdapter(ArrayList<BookingItem> list, OnCancelBookingClick listener) {
        this.list = list;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView space, status, time;
        Button btnCancel;

        VH(View v) {
            super(v);
            space = v.findViewById(R.id.txtBookingSpace);
            status = v.findViewById(R.id.txtBookingStatus);
            time = v.findViewById(R.id.txtBookingTime);
            btnCancel = v.findViewById(R.id.btnCancelBooking);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        BookingItem b = list.get(position);

        h.space.setText(b.spaceName != null ? b.spaceName : "Unknown Space");

        String details =
                "Status: " + (b.status != null ? b.status : "Unknown") +
                        "\nDate: " + (b.selectedDate != null ? b.selectedDate : "Not set") +
                        "\nAttendees: " + b.attendeesCount +
                        "\nLocation: " + (b.location != null ? b.location : "Unknown") +
                        "\nCapacity: " + b.capacity +
                        "\nBooked By: " + (b.userEmail != null ? b.userEmail : "Unknown") +
                        "\nUser Role: " + (b.userRole != null ? b.userRole : "Unknown") +
                        "\nDescription: " + (b.description != null ? b.description : "No description");

        h.status.setText(details);

        h.time.setText("Booked at: " + (b.bookingDate != null ? b.bookingDate : "Unknown"));

        h.btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelBooking(b);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}